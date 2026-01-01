package com.yunjivip.cloud.admin.dubbo.trans;

import com.yunjivip.cloud.admin.model.trans.channel.TransDefaultSupport;
import com.yunjivip.cloud.admin.service.trans.TransDefaultSupportService;
import com.yunjivip.cloud.dubbo.service.trans.TransDefaultSupportDubboService;
import com.yunjivip.cloud.dubbo.vo.TransDefaultSupportVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
@DubboService
public class TransDefaultSupportDubboServiceImpl implements TransDefaultSupportDubboService {

    @Autowired
    private TransDefaultSupportService transDefaultSupportService;

    @Override
    public List<TransDefaultSupportVO> selectTransSupport(String channel, String model, Integer fromLangId) {
        List<TransDefaultSupport> transDefaultSupports = transDefaultSupportService.selectTransSupport(channel, model, fromLangId);
        List<TransDefaultSupportVO> collect = transDefaultSupports.stream().map(support -> {
            TransDefaultSupportVO vo = new TransDefaultSupportVO();
            BeanUtils.copyProperties(support, vo);
            return vo;
        }).collect(Collectors.toList());
        return collect;
    }

    @Override
    public List<String> selectTransFroms(String channel, String model) {
        return transDefaultSupportService.selectTransFroms(channel,model);
    }

    /**
     * 判断新译是否支持该语言对
     * @param channel
     * @param model
     * @param fromLangId
     * @param toLangId
     * @return
     */
    @Override
    public boolean exitsTransSupport(Integer channel, String model, Integer fromLangId, Integer toLangId) {
        return transDefaultSupportService.exitsTransSupport(channel,model,fromLangId,toLangId);
    }
}
