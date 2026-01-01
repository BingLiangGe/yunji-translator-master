package com.yunjivip.cloud.api.controller;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.api.config.RedisConstant;
import com.yunjivip.cloud.dubbo.dto.DialogueShareDTO;
import com.yunjivip.cloud.api.dto.ShareDTO;
import com.yunjivip.cloud.api.property.ShareUrlProperty;
import com.yunjivip.cloud.api.util.RedisUtils;
import com.yunjivip.cloud.api.util.ShareUtil;
import com.yunjivip.cloud.api.util.WordUtils;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.AsrRecordDTO;
import com.yunjivip.cloud.dubbo.dto.DialogueDTO;
import com.yunjivip.cloud.dubbo.dto.ShareTranAsyncDTO;
import com.yunjivip.cloud.dubbo.service.TransAsyncDubboService;
import com.yunjivip.cloud.dubbo.service.record.AsrRecordDubboService;
import com.yunjivip.cloud.dubbo.vo.TransAsyncVO;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author John
 * @since 2021/9/26 16:28
 */
@RestController
@RequestMapping("share")
public class ShareController {

    @DubboReference
    private TransAsyncDubboService transAsyncDubboService;

    @DubboReference
    private AsrRecordDubboService asrRecordDubboService;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private ShareUrlProperty shareUrlProperty;
    /**
     * 录音转写分享
     *
     * @param
     * @return
     */
    @SneakyThrows
    @PostMapping("shareTransAsync")
    public Response shareTransAsync(@RequestBody @Validated ShareTranAsyncDTO shareTranAsyncDTO){
        String key =String.valueOf(redisUtils.get(RedisConstant.shareKey(shareTranAsyncDTO.getKey())));
        if(StringUtils.isBlank(key)){
            return Response.fail(509,"分享链接失效");
        }
        return Response.ok(transAsyncDubboService.shareTransAsync(key));
    }

    /**
     * 下载录音转写
     *
     * @param shareTranAsyncDTO
     * @return
     */
    @SneakyThrows
    @PostMapping("downTransAsyncWord")
    public Response downTransAsyncTxt(@RequestBody @Validated ShareTranAsyncDTO shareTranAsyncDTO, ServerHttpResponse response) {
        String key =String.valueOf(redisUtils.get(RedisConstant.shareKey(shareTranAsyncDTO.getKey())));
        if(StringUtils.isBlank(key)){
            return Response.fail(509,"分享链接失效");
        }
        TransAsyncVO transAsyncVO = transAsyncDubboService.shareTransAsync(key);
        List<Map<String, Object>> mapList = transAsyncVO.getMapList();
        for (Map<String, Object> map : mapList) {
            String fromText = map.get("fromText").toString();
            String toText = map.get("toText").toString();
            WordUtils.writeDataDocx(response, Arrays.asList(fromText,toText));
        }
        return Response.ok();
    }

    /**
     * 语音速记 分享
     *
     * @param asrRecordDTO
     * @return
     */
    @PostMapping("shareAsrRecord")
    public Response shareAsrRecord(@RequestBody @Validated AsrRecordDTO asrRecordDTO) {
        String value =String.valueOf(redisUtils.get(RedisConstant.shareKey(asrRecordDTO.getKey())));
        if(StringUtils.isBlank(value)){
            return Response.fail(509,"分享链接失效");
        }
        List<String> asList = Arrays.asList(value.split(","));
        return Response.ok(asrRecordDubboService.shareAsrRecord(asList));
    }

    /**
     * 下载 语音速记
     * @param asrRecordDTO
     * @param response
     * @return
     */
    @PostMapping("downAsrRecordWord")
    public Response downAsrRecordWord(@RequestBody @Validated AsrRecordDTO asrRecordDTO, ServerHttpResponse response) {
        String value =String.valueOf(redisUtils.get(RedisConstant.shareKey(asrRecordDTO.getKey())));
        if(StringUtils.isBlank(value)){
            return Response.fail(509,"分享链接失效");
        }
        List<String> asList = Arrays.asList(value.split(","));
        TransAsyncVO transAsyncVO = asrRecordDubboService.shareAsrRecord(asList);
        List<Map<String, Object>> mapList = transAsyncVO.getMapList();
        for (Map<String, Object> map : mapList) {
            String fromText = map.get("result").toString();
            WordUtils.writeDataDocx(response, Arrays.asList(fromText));
        }
        return Response.ok();
    }

    /**
     * 对话翻译 分享
     *
     * @param dialogueDTO
     * @return
     */
    @PostMapping("shareDialogue")
    public Response shareDialogue(@RequestBody @Validated DialogueDTO dialogueDTO) {
        String value =String.valueOf(redisUtils.get(RedisConstant.shareKey(dialogueDTO.getKey())));
        if(StringUtils.isBlank(value)){
            return Response.fail(509,"分享链接失效");
        }
        List<DialogueShareDTO> dtoList = JSON.parseArray(value, DialogueShareDTO.class);
        return Response.ok(asrRecordDubboService.shareDialogue(dtoList));
    }

    /**
     * 下载对话翻译
     * @param dialogueDTO
     * @param response
     * @return
     */
    @PostMapping("downDialogue")
    public Response downDialogue(@RequestBody @Validated DialogueDTO dialogueDTO, ServerHttpResponse response) {
        String value =String.valueOf(redisUtils.get(RedisConstant.shareKey(dialogueDTO.getKey())));
        if(StringUtils.isBlank(value)){
            return Response.fail(509,"分享链接失效");
        }
        List<DialogueShareDTO> dtoList = JSON.parseArray(value, DialogueShareDTO.class);
        List<Map<String, Object>> maps = asrRecordDubboService.shareDialogue(dtoList);
        for (Map<String, Object> map : maps) {
            String content = map.get("content").toString();
            String result = map.get("result").toString();
            WordUtils.writeDataDocx(response, Arrays.asList(content,result));
        }
        return Response.ok();
    }


    /**
     * 安卓分享
     */
    @PostMapping("appShare")
    public Response share(@RequestBody @Validated ShareDTO shareDTO) {
        Integer type = shareDTO.getType();
        String key = ShareUtil.getKey(type);
        if( type == 1  ){
            if(StringUtils.isBlank(shareDTO.getSeq())){
                return Response.fail(ResponseStatus.BAD_REQUEST);
            }
            redisUtils.set(RedisConstant.shareKey(key),shareDTO.getOrderNo(),3*24*60*60);
        }else if(type == 2){
            if(StringUtils.isBlank(shareDTO.getOrderNo())){
                return Response.fail(ResponseStatus.BAD_REQUEST);
            }
            redisUtils.set(RedisConstant.shareKey(key),shareDTO.getSeq(),3*24*60*60);
        }else {
            if(StringUtils.isBlank(shareDTO.getDialogue())){
                return Response.fail(ResponseStatus.BAD_REQUEST);
            }
            redisUtils.set(RedisConstant.shareKey(key),shareDTO.getDialogue(),3*24*60*60);
        }
        String url = shareUrlProperty.getUrl();
        StringBuilder sb = new StringBuilder();
        StringBuilder urlStr = sb.append(url).append("?type=")
                .append(ShareUtil.getType(type))
                .append("&key=").append(key);
        return Response.ok(urlStr.toString());
    }



}
