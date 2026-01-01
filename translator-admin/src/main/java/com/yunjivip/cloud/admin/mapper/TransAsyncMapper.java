package com.yunjivip.cloud.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.TransAsync;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author John
 * @since 2021/9/26 16:43
 */
@Repository
public interface TransAsyncMapper extends BaseMapper<TransAsync> {

    List<TransAsync> shareTransAsync(String orderNo);

    String getFileUrl(String orderNo);

    String languages(String to);

    @Select("select username from cloud_user where id = #{userId}")
    String getUserName(String userId);

    @Select("select img from trans_lang where lang_id = #{lang}")
    String language(String lang);
}
