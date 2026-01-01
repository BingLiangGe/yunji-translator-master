package com.yunjivip.cloud.admin.dubbo.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.business.PhoneticShorthand;
import com.yunjivip.cloud.admin.service.PhoneticShorthandService;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.dubbo.dto.PhoneticShorthandPageDubboDTO;
import com.yunjivip.cloud.dubbo.po.business.PhoneticShorthandPO;
import com.yunjivip.cloud.dubbo.service.admin.PhoneticShorthandDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 语音速记
 *
 * @author: X-TAN
 * @date: 2021-06-30 14:28
 */
@Service
@DubboService
public class PhoneticShorthandDubboServiceImpl implements PhoneticShorthandDubboService {

    @Autowired
    private PhoneticShorthandService phoneticShorthandService;

    @Override
    public Boolean insert(PhoneticShorthandPO po) {
        PhoneticShorthand entity = new PhoneticShorthand();
        BeanUtils.copyProperties(po, entity);
        return phoneticShorthandService.save(entity);
    }

    @Override
    public Boolean rename(Long id, String name) {
        return phoneticShorthandService.update(
                Wrappers.<PhoneticShorthand>lambdaUpdate()
                        .set(PhoneticShorthand::getRecordName, name)
                        .eq(PhoneticShorthand::getId, id)
        );
    }

    @Override
    public Boolean deleteById(Long id) {
        PhoneticShorthand phoneticShorthand = phoneticShorthandService.getById(id);
        phoneticShorthand.setIsDel(Boolean.TRUE);
        return phoneticShorthandService.updateById(phoneticShorthand);
    }

    @Override
    public PageVo<PhoneticShorthandPO> page(PhoneticShorthandPageDubboDTO dto) {

        LambdaQueryWrapper<PhoneticShorthand> sql = Wrappers.<PhoneticShorthand>lambdaQuery()
                .eq(PhoneticShorthand::getTag, dto.getTag())
                .eq(PhoneticShorthand::getAppBizId, dto.getAppBizId())
                .eq(PhoneticShorthand::getIsDel, false);

        if (null != dto.getOrderByVoiceTimeDesc() && dto.getOrderByVoiceTimeDesc()) sql.orderByDesc(PhoneticShorthand::getVoiceTime);
        if (null != dto.getOrderByCreateTimeDesc() && dto.getOrderByCreateTimeDesc()) sql.orderByDesc(PhoneticShorthand::getCreateTime);

        IPage<PhoneticShorthandPO> page = phoneticShorthandService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), sql)
                .convert(entity -> {
                    PhoneticShorthandPO phoneticShorthandPO = new PhoneticShorthandPO();
                    BeanUtils.copyProperties(entity, phoneticShorthandPO);
                    return phoneticShorthandPO;
                });
        return PageVo.builder(page.getRecords(), page.getCurrent(), page.getSize(), page.getTotal());
    }
}
