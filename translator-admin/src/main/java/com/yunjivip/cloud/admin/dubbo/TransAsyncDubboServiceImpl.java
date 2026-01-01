package com.yunjivip.cloud.admin.dubbo;

import com.yunjivip.cloud.admin.service.TransAsyncService;
import com.yunjivip.cloud.dubbo.vo.TransAsyncVO;
import com.yunjivip.cloud.dubbo.dto.ShareTranAsyncDTO;
import com.yunjivip.cloud.dubbo.service.TransAsyncDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author John
 * @since 2021/9/26 16:34
 */
@DubboService
public class TransAsyncDubboServiceImpl implements TransAsyncDubboService {

    @Autowired
    private TransAsyncService transAsyncService;


    @Override
    public TransAsyncVO shareTransAsync(String orderNo) throws Exception {
        return transAsyncService.shareTransAsync(orderNo);
    }
}
