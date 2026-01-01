package com.yunjivip.cloud.admin.mapper;

import com.yunjivip.cloud.dubbo.vo.TransDeviceVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/23 9:25
 */
@Mapper
@Repository
public interface TransDeviceMapper {
    /**
     * 根据设备标识查询设备信息
     * @param deviceTag
     * @return
     */
    @Select("select d.id, d.tag, d.device_type_id,d.region_id,dt.`name` as deviceType from t_device d inner join t_device_type dt on dt.id = d.device_type_id where d.tag = #{deviceTag}")
    TransDeviceVO getDeviceInfoByTag(String deviceTag);
}
