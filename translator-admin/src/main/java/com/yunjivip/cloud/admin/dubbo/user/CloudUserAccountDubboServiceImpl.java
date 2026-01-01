package com.yunjivip.cloud.admin.dubbo.user;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.user.CloudUserAccount;
import com.yunjivip.cloud.admin.service.CloudUserAccountService;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.po.user.CloudUserAccountPO;
import com.yunjivip.cloud.dubbo.po.user.CloudUserPO;
import com.yunjivip.cloud.dubbo.service.admin.CloudUserAccountDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/8
 */
@DubboService
public class CloudUserAccountDubboServiceImpl implements CloudUserAccountDubboService {

    @Autowired
    private CloudUserAccountService cloudUserAccountService;


    @Override
    public boolean openAppAccount(CloudUserPO userPO, Long appId) {
        if (appId == null || userPO == null) return false;
        CloudUserAccount userAccount = new CloudUserAccount();
        userAccount.setAppId(appId);
        userAccount.setUserId(userPO.getId());
        userAccount.setAccountType(1);
        userAccount.setId(SnowFlake.nextId());
        return cloudUserAccountService.save(userAccount);
    }

    @Override
    public CloudUserAccountPO openAppAccount(Long userId, Long appId) {
        if (userId == null || appId == null) throw new BusinessException(ResponseStatus.OPERATION_FAILURE);
        CloudUserAccount account = new CloudUserAccount();
        account.setUserId(userId);
        account.setAppId(appId);
        account.setAccountType(1);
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

    @Override
    public CloudUserAccountPO selectUserAppAccount(Long userId, Long appId) {
        if (userId == null || appId == null) throw new BusinessException(ResponseStatus.OPERATION_FAILURE);
        CloudUserAccount account = cloudUserAccountService.getOne(Wrappers.<CloudUserAccount>lambdaQuery()
                .eq(CloudUserAccount::getUserId, userId)
                .eq(CloudUserAccount::getAppId, appId)
                .eq(CloudUserAccount::getDeleteFlag, 0)
        );
        return convertToUserAccountPO(account);
    }

    /**
     * 实体转换成PO
     * @param account
     * @return
     */
    private CloudUserAccountPO convertToUserAccountPO(CloudUserAccount account){
        if(account==null) return null;
        return CloudUserAccountPO.builder()
                .accountType(account.getAccountType())
                .accountId(account.getId())
                .balance(account.getBalance())
                .freezeBalance(account.getFreezeBalance())
                .build();
    }
}
