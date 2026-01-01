package com.yunjivip.cloud.admin.dubbo.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.business.TextTranslation;
import com.yunjivip.cloud.admin.service.TextTranslationService;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.dubbo.dto.TextTranslationPageDubboDTO;
import com.yunjivip.cloud.dubbo.po.business.TextTranslationPO;
import com.yunjivip.cloud.dubbo.service.admin.TextTranslationDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 文本翻译
 *
 * @author: X-TAN
 * @date: 2021-06-30 14:26
 */
@Service
@DubboService
public class TextTranslationDubboServiceImpl implements TextTranslationDubboService {

    @Autowired
    private TextTranslationService textTranslationService;

    @Override
    public Boolean insert(TextTranslationPO po) {
        TextTranslation entity = new TextTranslation();
        BeanUtils.copyProperties(po, entity);
        return textTranslationService.save(entity);
    }

    @Override
    public Boolean rename(Long id, String recordName) {
        return textTranslationService.update(
                Wrappers.<TextTranslation>lambdaUpdate()
                        .set(TextTranslation::getRecordName, recordName)
                        .eq(TextTranslation::getId, id)
        );
    }

    @Override
    public Boolean deleteById(Long id) {
        TextTranslation textTranslation = textTranslationService.getById(id);
        textTranslation.setIsDel(Boolean.TRUE);
        return textTranslationService.updateById(textTranslation);
    }

    @Override
    public PageVo<TextTranslationPO> page(TextTranslationPageDubboDTO dto) {

        LambdaQueryWrapper<TextTranslation> sql = Wrappers.<TextTranslation>lambdaQuery()
                .eq(TextTranslation::getTag, dto.getTag())
                .eq(TextTranslation::getAppBizId, dto.getAppBizId())
                .eq(TextTranslation::getIsDel, false);

        if (null!= dto.getOrderByTxtSizeDesc() && dto.getOrderByTxtSizeDesc()) sql.orderByDesc(TextTranslation::getTxtSize);
        if (null!= dto.getOrderByCreateTimeDesc() && dto.getOrderByCreateTimeDesc()) sql.orderByDesc(TextTranslation::getCreateTime);

        IPage<TextTranslationPO> page = textTranslationService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), sql).convert(entity -> {
            TextTranslationPO textTranslationPO = new TextTranslationPO();
            BeanUtils.copyProperties(entity, textTranslationPO);
            return textTranslationPO;
        });
        return PageVo.builder(page.getRecords(), page.getCurrent(), page.getSize(), page.getTotal());
    }
}
