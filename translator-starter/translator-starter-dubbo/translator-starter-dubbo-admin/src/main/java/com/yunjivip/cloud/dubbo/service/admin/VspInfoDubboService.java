package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.dubbo.vo.vsp.VspInfoVO;

/**
 * 接入商信息远程服务接口
 *
 * @author: X-TAN
 * @date: 2021-05-25 10:59
 */

public interface VspInfoDubboService {

    /**
     * 通过主键获取用户信息
     *
     * @param vspId
     * @return
     */
    VspInfoVO getInfoByVspId(Long vspId);

}
