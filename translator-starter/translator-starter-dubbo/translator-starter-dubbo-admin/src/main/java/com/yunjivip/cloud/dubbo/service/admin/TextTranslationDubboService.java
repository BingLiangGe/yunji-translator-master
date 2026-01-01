package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.dubbo.dto.TextTranslationPageDubboDTO;
import com.yunjivip.cloud.dubbo.po.business.TextTranslationPO;

/**
 * 文本翻译
 *
 * @author: X-TAN
 * @date: 2021-06-30 14:26
 */
public interface TextTranslationDubboService {

    /**
     * 添加
     *
     * @param po 添加对象
     * @return
     */
    Boolean insert(TextTranslationPO po);

    /**
     * 重命名
     *
     * @param id         主键id
     * @param recordName 新的记录名称
     * @return
     */
    Boolean rename(Long id, String recordName);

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
     * @param pageNum  页码
     * @param pageSize 页大小
     * @param dto       查询对象
     * @return
     */
    PageVo<TextTranslationPO> page(TextTranslationPageDubboDTO dto);

}
