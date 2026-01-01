package com.yunjivip.cloud.admin.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.dto.SimpleAppInfoDTO;
import com.yunjivip.cloud.admin.model.user.CloudAppInfo;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudAppInfoMapper extends BaseMapper<CloudAppInfo> {


    /**
     * 自定义查询，只取 id 和 app_name 两列
     */
    @Select("SELECT id AS appId, app_name AS appName FROM cloud_app_info WHERE delete_flag = 0")
    List<SimpleAppInfoDTO> selectSimpleAppInfos();

}
