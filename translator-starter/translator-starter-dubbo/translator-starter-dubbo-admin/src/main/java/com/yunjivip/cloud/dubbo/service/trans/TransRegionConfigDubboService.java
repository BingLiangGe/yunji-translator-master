package com.yunjivip.cloud.dubbo.service.trans;

import com.yunjivip.cloud.dubbo.vo.trans.TransRegionConfigVO;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/9
 */
public interface TransRegionConfigDubboService {

    /**
     * 根据设备唯一标识获取设备渠道配置信息
     *
     * @param tag
     * @return
     */
    List<TransRegionConfigVO> selectConfigByTag(String tag);

    TransRegionConfigVO selectConfigByLang(Integer from, Integer to,String mode);

}
