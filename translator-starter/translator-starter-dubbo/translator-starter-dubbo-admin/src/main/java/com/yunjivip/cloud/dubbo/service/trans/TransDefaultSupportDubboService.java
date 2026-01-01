package com.yunjivip.cloud.dubbo.service.trans;

import com.yunjivip.cloud.dubbo.vo.TransDefaultSupportVO;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
public interface TransDefaultSupportDubboService {

    /**
     * 根据通道、模型以及源语言ID获取语言支持信息
     * @param channel
     * @param model
     * @param fromLangId
     * @return
     */
    List<TransDefaultSupportVO> selectTransSupport(String channel,String model,Integer fromLangId);


    /**
     * 根据通道以及模型获取语言支持列表
     * @param channel
     * @param model
     * @return
     */
    List<String> selectTransFroms(String channel,String model);


    boolean exitsTransSupport(Integer channel,String model,Integer fromLangId,Integer toLangId);

}
