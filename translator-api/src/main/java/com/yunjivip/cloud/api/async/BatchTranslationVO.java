package com.yunjivip.cloud.api.async;

import lombok.Data;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/21
 */
@Data
public class BatchTranslationVO {

    /**
     * sid
     */
    private String sid;

    /**
     * seq 请求唯一标识
     */
    private String seq;

    /**
     * 开始翻译时间戳
     */
    private long startTime;

    /**
     * 结束翻译时间戳
     */
    private long endTime;

    /**
     * 原文
     */
    private String source;

    /**
     * 翻译结果
     */
    private String result;

    /**
     * 错误消息
     */
    private String msg;

    /**
     * 是否成功
     */
    private boolean success;

    public static BatchTranslationVO builder(String sid,String seq,long startTime,long endTime,boolean isSuccess,String source,String result){
        BatchTranslationVO vo = new BatchTranslationVO();
        vo.setSeq(seq);
        vo.setSid(sid);
        vo.setStartTime(startTime);
        vo.setEndTime(endTime);
        vo.setSource(source);
        vo.setSuccess(isSuccess);
        if(isSuccess){
            vo.setResult(result);
        }else{
            vo.setMsg(result);
        }
        return vo;
    }
}
