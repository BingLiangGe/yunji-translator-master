package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.dubbo.vo.TransAsyncVO;

/**
 * @author John
 * @since 2021/9/26 16:35
 */
public interface TransAsyncDubboService {

    TransAsyncVO shareTransAsync(String orderNo) throws Exception;
}
