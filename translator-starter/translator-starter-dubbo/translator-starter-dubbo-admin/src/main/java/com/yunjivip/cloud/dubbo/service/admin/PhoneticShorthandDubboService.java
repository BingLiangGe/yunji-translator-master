package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.dubbo.dto.PhoneticShorthandPageDubboDTO;
import com.yunjivip.cloud.dubbo.po.business.PhoneticShorthandPO;

/**
 * 语音速记
 *
 * @author: X-TAN
 * @date: 2021-06-30 14:26
 */
public interface PhoneticShorthandDubboService {

    /**
     * 添加
     *
     * @param po 添加实体对象
     * @return
     */
    Boolean insert(PhoneticShorthandPO po);

    /**
     * 重命名
     *
     * @param id   主键id
     * @param name 新的记录名称
     * @return
     */
    Boolean rename(Long id, String name);

    /**
     * 删除
     *
     * @param id 主键id
     * @return
     */
    Boolean deleteById(Long id);

    /**
     * 分页查询
     *
     * @param dto 查询对象
     * @return
     */
    PageVo<PhoneticShorthandPO> page(PhoneticShorthandPageDubboDTO dto);


}
