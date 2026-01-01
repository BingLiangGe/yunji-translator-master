package com.yunjivip.cloud.admin.dubbo;

import com.yunjivip.cloud.admin.model.vsp.VspInfo;
import com.yunjivip.cloud.admin.service.VspInfoService;
import com.yunjivip.cloud.dubbo.service.admin.VspInfoDubboService;
import com.yunjivip.cloud.dubbo.vo.vsp.VspInfoVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 接入商app信息远程服务实现类
 *
 * @author: X-TAN
 * @date: 2021-05-25 11:11
 */
@Service
@DubboService
public class VspInfoDubboServiceImpl implements VspInfoDubboService {

    @Autowired
    private VspInfoService vspInfoService;


    @Override
    public VspInfoVO getInfoByVspId(Long vspId) {
        VspInfo vspInfo = vspInfoService.getById(vspId);
        if (null == vspInfo) return null;
        VspInfoVO vo = new VspInfoVO();
        vo.setId(vspId);
        vo.setVspBizId(vspInfo.getVspBizId());
        return vo;
    }
}
