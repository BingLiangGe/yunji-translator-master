package com.yunjivip.cloud.admin.service.trans;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.trans.channel.TransRegionConfig;
import com.yunjivip.cloud.dubbo.vo.trans.TransRegionConfigVO;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/9
 */
public interface TransRegionConfigService extends IService<TransRegionConfig> {

    List<TransRegionConfig> selectTransRegionConfigByTag(String tag);

    /**
     * 根据设备渠道跟设备类型查询对应的配置信息
     * @param regionId
     * @param deviceTypeId
     * @return
     */
    List<TransRegionConfig> selectTransRegionConfig(Integer regionId,Integer deviceTypeId);

    /**
     * 根据语言
     * @param from
     * @param to
     * @param mode
     * @return
     */
    TransRegionConfig selectConfigByLang(Integer from, Integer to, String mode);
}
