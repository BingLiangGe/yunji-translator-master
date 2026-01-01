package com.yunjivip.cloud.admin.mapper.sync;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.SysConfig;
import com.yunjivip.cloud.dubbo.vo.SysConfigVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * @Description: 系统参数字典表
 * @Author: PX
 * @Date: 2021/9/18 17:03
 */
@Mapper
@Repository
public interface SysConfigMapper extends BaseMapper<SysConfig> {
}
