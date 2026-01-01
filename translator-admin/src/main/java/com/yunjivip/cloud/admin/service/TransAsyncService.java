package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.TransAsync;
import com.yunjivip.cloud.dubbo.vo.TransAsyncVO;

/**
 * @author John
 * @since 2021/9/26 16:35
 */
public interface TransAsyncService extends IService<TransAsync> {

    TransAsyncVO shareTransAsync(String  orderNo) throws Exception;

    String language(String lang);
}
