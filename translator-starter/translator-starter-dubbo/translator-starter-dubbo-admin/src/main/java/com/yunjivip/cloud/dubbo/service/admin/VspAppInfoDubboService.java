package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.dubbo.vo.vsp.VspAppInfoVO;

/**
 * 接入商app信息远程服务接口
 *
 * @author: X-TAN
 * @date: 2021-05-25 10:59
 */

public interface VspAppInfoDubboService {

    /**
     * 通过app业务id获取app信息
     *
     * @param appBizId
     * @return
     */
    VspAppInfoVO getAppInfoByBizId(String appBizId);

}
