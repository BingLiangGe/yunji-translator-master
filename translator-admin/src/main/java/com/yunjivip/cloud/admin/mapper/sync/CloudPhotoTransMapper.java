package com.yunjivip.cloud.admin.mapper.sync;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.CloudPhotoTrans;
import com.yunjivip.cloud.dubbo.vo.CloudPhotoTransDelVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 拍照翻译mapper
 *
 * @author cyr
 * @date 2021/8/9
 */
public interface CloudPhotoTransMapper extends BaseMapper<CloudPhotoTrans> {
    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudPhotoTransDelVO> getListByUIdAndIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);

    /**
     * 查询要删除的网盘文件同步id集合
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<Long> getSyncIdsByIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);
}