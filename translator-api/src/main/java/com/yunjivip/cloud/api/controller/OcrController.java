package com.yunjivip.cloud.api.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.business.ApiPrivilegeChecker;
import com.yunjivip.cloud.api.dto.OcrDTO;
import com.yunjivip.cloud.api.message.ApiUsageCollectionMq;
import com.yunjivip.cloud.api.message.model.TranslatorUsageCollectionMessage;
import com.yunjivip.cloud.api.property.YouDaoOcrProperty;
import com.yunjivip.cloud.api.util.TesseractUtils;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.OcrEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import com.yunjivip.cloud.dubbo.service.trans.TransMonitorLogDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangYunJiVO;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.provider.youdao.YouDaoOcrUtil;
import com.yunjivip.cloud.starter.provider.youdao.model.OcrLineVo;
import com.yunjivip.cloud.starter.provider.youdao.model.RegionsBean;
import com.yunjivip.cloud.starter.provider.youdao.model.ResultBean;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.List;

/**
 * OCR图片识别控制器
 *
 * @author: X-TAN
 * @date: 2021-06-08 11:05
 */
@Slf4j
@RestController
@RequestMapping("ocr")
public class OcrController {

    @Autowired
    private YouDaoOcrProperty property;

    private static final String OCR_FILE_DIR = "ocrFile";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @DubboReference
    private TransMonitorLogDubboService transMonitorLogDubboService;
    @Autowired
    private ApiUsageCollectionMq apiUsageCollectionMq;
    @Autowired
    private ApiPrivilegeChecker apiPrivilegeChecker;

    /**
     * 最低配 只有文字
     *
     * @param mono
     * @param dto
     * @return
     */
    @SneakyThrows
    @PostMapping("v1")
    public Mono<Response<List<OcrLineVo>>> ocrV1(@RequestPart("file") Mono<FilePart> mono, @Validated OcrDTO dto, @ApiAuth ApiAuthEntity auth) {
        TransLangYunJiVO vo = filterOcr(dto.getLangId());
        if (vo != null && vo.isEnabled()) {
            return mono.map(it -> Response.ok(ocr(it, auth.getTag(), vo.getOcr(), OcrEnum.NONE)));
        }
        String langCode = null;
        if (dto.getLangId() != 119 && dto.getLangId() != 122) {
            Object o = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.YOUDAO), dto.getLangId().toString());
            langCode = o == null ? null : ((TransLangSupportVO) o).getLanguageCode();
        }
        String finalLangCode = langCode;
        return mono.map(it -> Response.ok(youdaoOcr(it, finalLangCode, auth.getTag(), 1)));
    }

    /**
     * 普通版本，有文字和整句文字的坐标
     *
     * @param mono
     * @param dto
     * @return
     */
    @PostMapping("v2")
    public Mono<Response<List<OcrLineVo>>> ocrV2(@RequestPart("file") Mono<FilePart> mono, @Validated OcrDTO dto, @ApiAuth ApiAuthEntity auth) {
        TransLangYunJiVO vo = filterOcr(dto.getLangId());
        if (vo != null && vo.isEnabled()) {
            return mono.map(it -> Response.ok(ocr(it, auth.getTag(), vo.getOcr(), OcrEnum.TEXT_LINE)));
        }
        String langCode = null;
        if (dto.getLangId() != null
                && dto.getLangId() != 119
                && dto.getLangId() != 122) {
            Object o = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.YOUDAO), dto.getLangId().toString());
            langCode = o == null ? null : ((TransLangSupportVO) o).getLanguageCode();
        }
        String finalLangCode = langCode;
        return mono.map(it ->
                Response.ok(youdaoOcr(it, finalLangCode, auth.getTag(), 2))
        );
    }

    /**
     * 高级版本，有所有文字和所有文字的坐标
     */
    @PostMapping("v3")
    public Mono<Response<List<RegionsBean>>> ocrV3(@RequestPart("file") Mono<FilePart> mono, @Validated OcrDTO dto, @ApiAuth ApiAuthEntity auth) {
        log.info("ocr高级版,auth:{},dto:{}", auth, dto);
        String langCode = null;
//        if(dto.getLangId() !=null
//                && dto.getLangId()!=119
//                && dto.getLangId()!=122){
//            Object o = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.YOUDAO), dto.getLangId().toString());
//            langCode=o==null?null:((TransLangSupportVO) o).getLanguageCode();
//        }
//        String finalLangCode = langCode;
        return mono.map(it -> Response.ok(youdaoOcr(it, langCode, auth.getTag())));
    }

    /**
     * 高级版本，有所有文字和所有文字的坐标
     */
    @PostMapping("v33")
    public Mono<Response<ResultBean>> ocrV33(@RequestPart("file") Mono<FilePart> mono, @Validated OcrDTO dto, @ApiAuth ApiAuthEntity auth) {
        String langCode = null;
        log.info("ocr高级版v33,auth:{},langCode:{},dto:{}", auth, langCode, dto);
        return mono.map(it -> {
            // 检测功能是否可用
            if (!apiPrivilegeChecker.checkApi(auth.getTag(), TranslatorUsageCollectionMessage.BusinessType.OCR.name())) {
                return Response.fail(ResponseStatus.PRIVILEGES_UNAVAILABLE);
            }
            return Response.ok(youdaoOcrV33(it, langCode, auth));
        });
    }

    private String getBase64Img(FilePart filePart) {
        String fileUrl = String.format("%s/%s.img", OCR_FILE_DIR, SnowFlake.nextStrId());
        File file = new File(fileUrl);
        //如果目录不存在，则创建一个父目录
        if (!file.getParentFile().exists() && !file.mkdirs()) {
            throw new InnerException("创建文件夹失败, filepath: " + file.getAbsolutePath());
        }
        try {
            // 判断文件是否存在，不存在则创建
            if (!file.exists() && !file.createNewFile()) {
                throw new InnerException("创建文件失败, filepath: " + file.getAbsolutePath());
            }
            //文件流写入
            filePart.transferTo(file);
            log.info("========" + fileUrl);
            String base64Img = Base64.getEncoder().encodeToString(FileUtil.file2byte(fileUrl));
            file.delete();
            return base64Img;
        } catch(IOException e) {
            log.error("处理文件异常:", e);
        }
        throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * @Author junk
     * @Description 有道OCR
     * @Date 2024/4/16  09:39
     **/
    private List<OcrLineVo> youdaoOcr(FilePart file, String langCode, String tag, int version) {
        List<OcrLineVo> ocrLineVos = null;
        long start = System.currentTimeMillis();
        switch (version) {
            case 1:
                ocrLineVos = YouDaoOcrUtil.ocrTexts(property.getUrl(), property.getAppKey(), property.getAppSecretkey(), getBase64Img(file), langCode);
                break;
            case 2:
                ocrLineVos = YouDaoOcrUtil.ocrLines(property.getUrl(), property.getAppKey(), property.getAppSecretkey(), getBase64Img(file), langCode);
                break;
            default:
                throw new BusinessException(ResponseStatus.OCR_FAIL_MODEL);
        }
        long end = System.currentTimeMillis();

        TransMonitorRecordVO record = new TransMonitorRecordVO();
        record.setSeq(String.valueOf(System.currentTimeMillis()));
        record.setTag(tag);
        record.setAction(version == 1 ? "OCR_V1" : "OCR_V2");
        JSONObject channels = new JSONObject();
        channels.put("OCR", "YOUDAO");
        record.setChannels(channels.toJSONString());
        if (ocrLineVos != null) {
            record.setTtResponse(JSONObject.toJSONString(ocrLineVos));
            record.setStatus(1);
        } else {
            record.setMessage(ResponseStatus.OCR_FAIL_MODEL.reasonZh());
            record.setStatus(-1);
        }
        record.setTtConsumeTime((end - start));
        if (StringUtils.isBlank(langCode)) {
            record.setFromId(-1);
        } else {
            record.setFromId(0);
        }
        transMonitorLogDubboService.saveMonitorRecord(record);
        return ocrLineVos;
    }

    private List<RegionsBean> youdaoOcr(FilePart file, String langCode, String tag) {
        try {
            log.info("有道OCR,tag:{},langCode:{}", tag, langCode);
            long start = System.currentTimeMillis();
            ResultBean resultBean = YouDaoOcrUtil.ocrAll(property.getUrl(), property.getAppKey(), property.getAppSecretkey(), getBase64Img(file), langCode);
            log.info("有道OCR,tag:{},langCode:{},regionsBeans:{}", tag, langCode, resultBean);
            long end = System.currentTimeMillis();

            TransMonitorRecordVO record = new TransMonitorRecordVO();
            record.setSeq(String.valueOf(System.currentTimeMillis()));
            record.setTag(tag);
            record.setAction("OCR_V3");
            JSONObject channels = new JSONObject();
            channels.put("OCR", "YOUDAO");
            channels.put("langCode", "auto");
            record.setChannels(channels.toJSONString());
            if (resultBean != null) {
                record.setTtResponse(JSONObject.toJSONString(resultBean));
                record.setStatus(1);
            } else {
                record.setMessage(ResponseStatus.OCR_FAIL_MODEL.reasonZh());
                record.setStatus(-1);
            }
            record.setTtConsumeTime((end - start));
            if (StringUtils.isBlank(langCode)) {
                record.setFromId(-1);
            } else {
                record.setFromId(0);
            }
            transMonitorLogDubboService.saveMonitorRecord(record);
            return resultBean.getRegions();
        } catch(Exception e) {
            log.error("有道OCR异常,tag:{},langCode:{}", tag, langCode, e);
            return null;
        }
    }


    private ResultBean youdaoOcrV33(FilePart file, String langCode,ApiAuthEntity auth) {
        String tag = auth.getTag();
        try {
            String sid = SnowFlake.nextStrId();
            long start = System.currentTimeMillis();
            ResultBean resultBean = YouDaoOcrUtil.ocrAll(property.getUrl(), property.getAppKey(), property.getAppSecretkey(), getBase64Img(file), langCode);
            log.info("有道OCR,tag:{},langCode:{},regionsBeans:{}", tag, langCode, resultBean);
            long end = System.currentTimeMillis();

            TransMonitorRecordVO record = new TransMonitorRecordVO();
            record.setSeq(String.valueOf(System.currentTimeMillis()));
            record.setTag(tag);
            record.setAction("OCR_V3");
            JSONObject channels = new JSONObject();
            channels.put("OCR", "YOUDAO");
            channels.put("langCode", "auto");
            record.setChannels(channels.toJSONString());
            if (resultBean != null) {
                record.setTtResponse(JSONObject.toJSONString(resultBean));
                record.setStatus(1);
            } else {
                record.setMessage(ResponseStatus.OCR_FAIL_MODEL.reasonZh());
                record.setStatus(-1);
            }
            record.setTtConsumeTime((end - start));
            if (StringUtils.isBlank(langCode)) {
                record.setFromId(-1);
            } else {
                record.setFromId(0);
            }
            transMonitorLogDubboService.saveMonitorRecord(record);
            // api用例采集
            apiUsageCollectionMq.send(TranslatorUsageCollectionMessage.builder()
                    .type(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.OCR)
                    .businessType(TranslatorUsageCollectionMessage.BusinessType.OCR.name())
                    .sid(sid)
                    .channel(TranslatorNameEnum.YOUDAO.name())
                    .appId(auth.getAppId())
                    .deviceTag(auth.getTag())
                    .value(resultBean != null ? resultBean.getLength() : 0L)
                    .build());
            return resultBean;
        } catch(Exception e) {
            log.error("有道OCR异常,tag:{},langCode:{}", tag, langCode, e);
            return null;
        }
    }

    /**
     * ocr V1
     *
     * @param languageCode
     * @return
     */
    @SneakyThrows
    private List<OcrLineVo> ocr(FilePart file, String tag, String languageCode, OcrEnum ocr) {
        log.info("云集OCR开始识别, tag：{}, langCode：{}, OcrEnum：{}", tag, languageCode, ocr);
        TransMonitorRecordVO record = new TransMonitorRecordVO();
        long start = System.currentTimeMillis();
        record.setSeq(String.valueOf(start));
        record.setTag(tag);
        record.setAction("YJ_OCR");
        JSONObject channels = new JSONObject();
        channels.put("OCR", "YUNJI");
        channels.put("langCode", languageCode);
        record.setChannels(channels.toJSONString());
        String filename = String.format("%s/%s", OCR_FILE_DIR, file.filename());
        File newFile = new File(filename);

        if (!newFile.getParentFile().exists() && !newFile.mkdirs()) {
            record.setStatus(-1);
            record.setMessage(String.format("%s%s", "创建文件夹失败, filepath: ", newFile.getAbsolutePath()));
            transMonitorLogDubboService.saveMonitorRecord(record);
            throw new InnerException("创建文件夹失败, filepath: " + newFile.getAbsolutePath());
        }
        // 判断文件是否存在，不存在则创建
        if (!newFile.exists() && !newFile.createNewFile()) {
            record.setStatus(-1);
            record.setMessage(String.format("%s%s","创建文件失败, filepath: ",newFile.getAbsolutePath()));
            transMonitorLogDubboService.saveMonitorRecord(record);
            throw new InnerException("创建文件失败, filepath: " + newFile.getAbsolutePath());
        }
        file.transferTo(newFile);
        List<OcrLineVo> vos = TesseractUtils.ocr(newFile, languageCode, ocr);
        long consumeTime = System.currentTimeMillis() - start;
        log.info("云集OCR识别消耗时间：{}/ms", consumeTime);
        newFile.delete();
        record.setStatus(1);
        record.setFromId(0);
        record.setTtResponse(JSON.toJSONString(vos));
        record.setTtConsumeTime(consumeTime);
        transMonitorLogDubboService.saveMonitorRecord(record);
        return vos;
    }

    private TransLangYunJiVO filterOcr(Integer langId){
        if(langId==null){
            return null;
        }
        Object o = redisTemplate.opsForHash().get(RedisPrefixKey.TRANS_OCR_INFO, langId.toString());
        if(o==null){
            return null;
        }
        return (TransLangYunJiVO) o;
    }
}

