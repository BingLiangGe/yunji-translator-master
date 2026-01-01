package com.yunjivip.cloud.api.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.outreach.async.tt.NewTranxTtServiceImpl;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.outreach.model.TtRequest;
import com.yunjivip.cloud.api.record.TtComponent;
import com.yunjivip.cloud.api.vo.TranslationVO;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppInfoDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.baidu.utils.MD5;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.net.SocketTimeoutException;
import java.time.LocalDateTime;

/**
 * @author Bright
 * @description: 在线翻译
 * @date 2022/9/13
 */
@Slf4j
@RestController
@RequestMapping("/online")
public class LimitTextTranslationController {

    @Autowired
    private TtComponent ttComponent;

    @Autowired
    private NewTranxTtServiceImpl newTranxTtService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    @DubboReference
    private CloudAppInfoDubboService cloudAppInfoDubboService;

    //@GetMapping("/text/translation")
    public Mono<Response<Object>> translation(@RequestParam("appId") Long appId, @RequestParam("sign") String sign, @RequestParam("ts") Long ts, @RequestParam("text") String text) throws SocketTimeoutException {
        log.info("在线中英互译,接口请求, appId：{}, sign：{}, ts：{}, text：{}", appId, sign, ts, text);
        CloudAppInfoPO appInfoPO = cloudAppInfoDubboService.loadAppInfoById(appId);
        if (appInfoPO == null) {
            return Mono.just(Response.fail(ResponseStatus.ILLEGAL_REQUEST));
        }
        if (appInfoPO.getExpireTime().isBefore(LocalDateTime.now())) {
            return Mono.just(Response.fail(ResponseStatus.APPLICATION_AUTHORIZATION_EXPIRE));
        }
        if (!validationSign(sign, ts, appInfoPO)) {
            return Mono.just(Response.fail(ResponseStatus.UNAUTHORIZED));
        }

        String lang = detectLang(text);
        if (StringUtils.isBlank(lang)) {
            log.error("在线中英互译,语言检测结果：{}", lang);
            return Mono.just(Response.fail(ResponseStatus.CHANNEL_NOT_FOUND));
        }
        Integer from = null;
        Integer to = null;
        if (!"zh".equals(lang) && !"en".equals(lang)) {
            log.error("在线中英互译,语言检测失败：{}", lang);
            return Mono.just(Response.fail(ResponseStatus.CHANNEL_NOT_FOUND, "语言检测失败, 请传入正确的中/英文"));
        }
        if ("zh".equals(lang)) {
            from = 122;
            to = 26;
        }
        if ("en".equals(lang)) {
            from = 26;
            to = 122;
        }
        ApiAuthEntity auth = ApiAuthEntity.builder().appId(String.valueOf(appId)).build();
        log.info("在线中英互译,开始翻译, from：{}, to：{}, text：{}", from, to, text);
        return Mono.just(translation(from, to, text, auth));
    }

    //@GetMapping("/text/translation/v2")
    public Mono<Response<Object>> translation(@RequestParam("appId") Long appId, @RequestParam("sign") String sign, @RequestParam("text") String text, @RequestParam("ts") Long ts, @RequestParam("from") Integer from, @RequestParam("to") Integer to) throws SocketTimeoutException {
        log.info("在线中英互译v2, appId：{}, sign：{}, text：{}, ts：{}, from：{}, to：{}", appId, sign, text, ts, from, to);
        CloudAppInfoPO appInfoPO = cloudAppInfoDubboService.loadAppInfoById(appId);
        if (appInfoPO == null) {
            return Mono.just(Response.fail(ResponseStatus.ILLEGAL_REQUEST));
        }
        if (appInfoPO.getExpireTime().isBefore(LocalDateTime.now())) {
            return Mono.just(Response.fail(ResponseStatus.APPLICATION_AUTHORIZATION_EXPIRE));
        }
        if (!validationSign(sign, ts, appInfoPO)) {
            return Mono.just(Response.fail(ResponseStatus.UNAUTHORIZED));
        }
        ApiAuthEntity auth = ApiAuthEntity.builder().appId(String.valueOf(appId)).build();
        log.info("在线中英互译v2,开始翻译, from：{}, to：{}, text：{}", from, to, text);
        return Mono.just(translation(from, to, text, auth));
    }


    /**
     * 验证签名
     *
     * @param sign
     * @param ts
     * @param po
     * @return
     */
    public boolean validationSign(String sign, long ts, CloudAppInfoPO po) {
        StringBuilder sb = new StringBuilder("");
        //拼接规则：apikey + appId + ts + translation
        sb.append(po.getApiKey()).append(po.getId()).append(ts).append("translation");
        String s = MD5.MD5Encode(sb.toString());
        if (StringUtils.equals(sign, s)) {
            return true;
        }
        return false;
    }

    public String detectLang(String text) {
        String response = OkUtil.instance("https://fanyi.baidu.com/langdetect").method(HttpMethod.POST).params("query", text).execute();
        JSONObject responseJson = JSON.parseObject(response);
        Integer error = responseJson.getInteger("error");
        if (error == 0) {
            return responseJson.getString("lan");
        }
        return null;
    }

    public Response<Object> translation(Integer from, Integer to, String text, ApiAuthEntity auth) throws SocketTimeoutException {
        String sid = SnowFlake.nextStrId();
        TtDictionaryDubboPO dict = ttDictionaryDubboService.findById(from, to, text);
        if (ObjectUtils.isNotEmpty(dict)) {
            return Response.ok(TranslationVO.builder(sid, dict.getResult()));
        }
        TransLangSupportVO toTrans = this.getNewTranxLang(to);
        TransLangSupportVO fromTrans = this.getNewTranxLang(from);
        TtChannelSelectorVO selectorVO = new TtChannelSelectorVO();
        selectorVO.setFrom(fromTrans);
        selectorVO.setTo(toTrans);
        selectorVO.setTranslator(TranslatorNameEnum.NEWTRANX);
        String result = newTranxTtService.translation(WsApiCodeEnum.TT, sid, text, selectorVO, auth);
        log.info("在线中英互译,开始使用新译翻译:{},{}", text, result);
        return Response.ok(TranslationVO.builder(sid, result));
    }

    public static void main(String[] args) {
        String apiKey = "MIV2vdI49n8evJPwpTQcfl4zn9rr8vuX";
        Integer appId = 15624;
        long ts = System.currentTimeMillis();
        StringBuilder sb = new StringBuilder(apiKey).append(appId).append(ts).append("translation");
        String sign = MD5.MD5Encode(sb.toString());
        String execute = OkUtil.instance("http://hk.translation.yunjivip.cn/api/online/text/translation/v2").method(HttpMethod.GET).params("sign", sign).params("appId", 15624).params("from", 122).params("to", 26).params("ts", ts).params("text", "不知天上宫阙，今夕是何年").execute();
        System.out.println(execute);
    }

    /**
     * 获取新译语言支持
     *
     * @param langId
     * @return
     */
    private TransLangSupportVO getNewTranxLang(Integer langId) {
        Object object = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.NEWTRANX), langId.toString());
        return null != object ? (TransLangSupportVO) object : null;
    }
}
