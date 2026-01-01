package com.yunjivip.cloud.admin.dubbo.user;

import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.model.user.CloudUserAccount;
import com.yunjivip.cloud.admin.model.user.CloudUserApp;
import com.yunjivip.cloud.admin.service.CloudUserAccountService;
import com.yunjivip.cloud.admin.service.CloudUserAppService;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.po.user.CloudUserAccountPO;
import com.yunjivip.cloud.dubbo.service.admin.CloudUserAppDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
@DubboService
public class CloudUserAppDubboServiceImpl implements CloudUserAppDubboService {

    @Autowired
    private CloudUserAppService cloudUserAppService;

    @Autowired
    private CloudUserAccountService cloudUserAccountService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CloudUserAccountPO userBindApp(Long userId, Long appId) {
        if (userId == null || appId == null) throw new BusinessException(ResponseStatus.OPERATION_FAILURE);
        CloudUserApp build = CloudUserApp.builder()
                .id(SnowFlake.nextId())
                .appId(appId)
                .userId(userId)
                .build();
        boolean userAppBool = cloudUserAppService.save(build);
        if(!userAppBool){
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        //开通app对应的用户账户
        CloudUserAccount account=new CloudUserAccount();
        account.setAppId(appId);
        account.setUserId(userId);
        account.setLevel(1);
        account.setBalance(new BigDecimal("0"));
        account.setFreezeBalance(new BigDecimal("0"));
        account.setId(SnowFlake.nextId());
        cloudUserAccountService.save(account);
        return CloudUserAccountPO.builder()
                .accountId(account.getId())
                .level(account.getLevel())
                .balance(account.getBalance())
                .freezeBalance(account.getFreezeBalance())
                .build();
    }
}
