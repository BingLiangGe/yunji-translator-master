package com.yunjivip.cloud.admin.mapper.trans;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.trans.channel.TransDefaultSupport;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
public interface TransDefaultSupportMapper extends BaseMapper<TransDefaultSupport> {


    List<TransDefaultSupport> selectTransSupport(@Param("channel") String channel, @Param("model") String model, @Param("fromLangId") Integer fromLangId);

    List<String> selectTransFroms(@Param("channel") String channel,@Param("model") String model);

}
