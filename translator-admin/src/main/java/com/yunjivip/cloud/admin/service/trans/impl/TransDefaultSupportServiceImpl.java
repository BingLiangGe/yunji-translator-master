package com.yunjivip.cloud.admin.service.trans.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.trans.TransDefaultSupportMapper;
import com.yunjivip.cloud.admin.model.trans.channel.TransDefaultSupport;
import com.yunjivip.cloud.admin.service.trans.TransDefaultSupportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
@Service
public class TransDefaultSupportServiceImpl extends ServiceImpl<TransDefaultSupportMapper, TransDefaultSupport> implements TransDefaultSupportService {

    @Autowired
    private TransDefaultSupportMapper transDefaultSupportMapper;

    @Override
    public List<TransDefaultSupport> selectTransSupport(String channel, String model, Integer fromLangId) {
        return transDefaultSupportMapper.selectTransSupport(channel, model, fromLangId);
    }

    @Override
    public List<String> selectTransFroms(String channel, String model) {
        return transDefaultSupportMapper.selectTransFroms(channel, model);
    }

    @Override
    public boolean exitsTransSupport(Integer channel, String model, Integer fromLangId, Integer toLangId) {
        TransDefaultSupport transDefaultSupport = transDefaultSupportMapper.selectOne(Wrappers.<TransDefaultSupport>lambdaQuery()
                .eq(TransDefaultSupport::getChannel, channel)
                .eq(TransDefaultSupport::getModel, model)
                .eq(TransDefaultSupport::getFromLangId, fromLangId)
                .eq(TransDefaultSupport::getToLangId, toLangId)
                .eq(TransDefaultSupport::getEnabled, 1));
        return transDefaultSupport!=null;
    }
}
