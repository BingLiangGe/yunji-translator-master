package com.yunjivip.cloud.admin.dubbo.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.model.user.CloudUserAccount;
import com.yunjivip.cloud.admin.model.user.CloudUserApp;
import com.yunjivip.cloud.admin.service.CloudUserAccountService;
import com.yunjivip.cloud.admin.service.CloudUserAppService;
import com.yunjivip.cloud.admin.service.CloudUserService;
import com.yunjivip.cloud.core.enums.RegisterChannelEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.dubbo.po.user.CloudUserAccountPO;
import com.yunjivip.cloud.dubbo.po.user.CloudUserPO;
import com.yunjivip.cloud.dubbo.service.admin.CloudUserDubboService;
import com.yunjivip.cloud.starter.redis.RedisLock;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalField;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@DubboService
public class CloudUserDubboServiceImpl implements CloudUserDubboService {

    @Autowired
    private CloudUserService cloudUserService;

    @Autowired
    private CloudUserAppService cloudUserAppService;

    @Autowired
    private CloudUserAccountService cloudUserAccountService;

    @Autowired
    private RedisLock redisLock;

    /**
     * 根据用户名/邮箱，查询用户信息
     * @param username
     * @return
     */
    @Override
    public CloudUserPO loadUserByUsername(String username,Long appId) {
        if(StringUtils.isBlank(username)) return null;
        LambdaQueryWrapper<CloudUser> queryWrapper = Wrappers.<CloudUser>lambdaQuery();
        queryWrapper.eq(CloudUser::getEnabled,1)
                        .and(QueryWrapper -> QueryWrapper.eq(CloudUser::getUsername,username)
                                .or().eq(CloudUser::getPhone,username)
                                .or().eq(CloudUser::getEmail,username));
        //查询用户信息，必须是可用的用户
        CloudUser user = cloudUserService.getOne(queryWrapper);
        if(user==null)
            //为空，则注册为新用户
            return null;
        //该APPID是否有注册账户
        CloudUserAccount account = cloudUserAccountService.getOne(Wrappers.<CloudUserAccount>lambdaQuery()
                .eq(CloudUserAccount::getUserId, user.getId())
                .eq(CloudUserAccount::getAppId, appId));
        if(account==null){
            //为空，则该用户尚未在当前APP上注册账户
            account = new CloudUserAccount();
            account.setUserId(user.getId());
            account.setAppId(appId);
            account.setAccountType(1);
            account.setId(IdWorker.getId());
            cloudUserAccountService.save(account);
        }
        return parseToUserPO(user,account);
    }

    /**
     * 根据手机号码查询用户信息
     * @param phone
     * @return
     */
    @Override
    public CloudUserPO loadUserByPhone(String phone,Long appId) {
        if(StringUtils.isBlank(phone)) return null;
        CloudUser user = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getPhone, phone).eq(CloudUser::getEnabled, 1));
        if(user==null) return null;
        //该APPID是否有注册账户
        CloudUserAccount account = cloudUserAccountService.getOne(Wrappers.<CloudUserAccount>lambdaQuery()
                .eq(CloudUserAccount::getUserId, user.getId())
                .eq(CloudUserAccount::getAppId, appId));
        return parseToUserPO(user,account);
    }

    /**
     * 刷新用户登录时间跟次数
     * @param id
     * @return
     */
    @Override
    public void refreshUserLoginById(Long id,String ip) {
        cloudUserService.update(Wrappers.<CloudUser>lambdaUpdate().set(CloudUser::getLastLoginTime, LocalDateTime.now())
                .set(CloudUser::getLastLoginIp,ip)
                .setSql("login_count=login_count+1").eq(CloudUser::getId,id));
    }

    @Override
    public void refreshUserLogoutById(Long id) {
        cloudUserService.update(Wrappers.<CloudUser>lambdaUpdate()
                .set(CloudUser::getLastLogoutTime,LocalDateTime.now())
                .eq(CloudUser::getId,id));
    }

    @Override
    public boolean userIsExpireById(Long userId) {
        CloudUser user = cloudUserService.getById(userId);
        return userIsExpire(user);
    }

    @Override
    public boolean userIsExpireByUsername(Long username) {
        CloudUser user = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getUsername, username));
        return userIsExpire(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CloudUserPO registerUserByTag(String phone,Long appId) {
        if(!redisLock.acquire(phone,2,15)){
            throw new BusinessException(ResponseStatus.LOCKED);
        }
        LocalDateTime now = LocalDateTime.now();
        CloudUser user = CloudUser.builder()
                .id(IdWorker.getId())
                .channel(RegisterChannelEnum.SDK.getCode())
                .createUser("系统")
                .createTime(now)
                .deleteFlag(0)
                .enabled(1)
                .lastLoginTime(now)
//                .phone(phone)
                .username(phone)
                .type(1)
                .updateTime(now)
                .build();
        CloudUserApp userApp = CloudUserApp.builder()
                .id(IdWorker.getId())
                .appId(appId)
                .userId(user.getId())
                .build();
        CloudUserAccount userAccount = new CloudUserAccount();
        userAccount.setUserId(user.getId());
        userAccount.setAppId(appId);
        userAccount.setAccountType(1);
        userAccount.setId(IdWorker.getId());

        boolean saveUser = cloudUserService.save(user);
        if (!saveUser) {
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        boolean saveAccount = cloudUserAccountService.save(userAccount);
        if (!saveAccount) {
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        cloudUserAppService.save(userApp);
        return CloudUserPO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .phone(user.getPhone())
                .build();
    }


    /**
     * 根据邮箱查询用户信息
     * @return
     */
//    @Override
//    public CloudUserPO loadUserByEmail(String email) {
//        if(StringUtils.isBlank(email)) return null;
//        CloudUser user = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getEmail, email).eq(CloudUser::getEnabled, 1));
//        if(user==null) return null;
//        return parseToUserPO(user);
//    }
    
    private boolean userIsExpire(CloudUser user){
        if(user==null || user.getEnabled()==0)
            return false;
        //获取当前时间的秒数
        long seconds = LocalDateTime.now().toEpochSecond(ZoneOffset.of("+8"));
//        if(seconds >= user.getExpireTime())
//            return false;
        return true;
    }


    private CloudUserPO parseToUserPO(CloudUser user,CloudUserAccount account){
        CloudUserAccountPO accountPO=null;
        if(account!=null) {
             accountPO= CloudUserAccountPO.builder()
                    .accountId(account.getId())
                    .balance(account.getBalance())
                    .level(account.getLevel())
                    .freezeBalance(account.getFreezeBalance())
                    .accountType(account.getAccountType())
                    .build();
        }
        return CloudUserPO.builder()
                .id(user.getId())
                .createUser(user.getCreateUser())
                .channel(user.getChannel())
                .createTime(user.getCreateTime())
                .email(user.getEmail())
                .enabled(user.getEnabled())
                .lastLoginIp(user.getLastLoginIp())
                .lastLoginTime(user.getLastLoginTime())
                .lastLogoutTime(user.getLastLogoutTime())
                .loginCount(user.getLoginCount())
                .password(user.getPassword())
                .phone(user.getPhone())
                .userAccountPO(accountPO)
                .updateUser(user.getUpdateUser())
                .type(user.getType())
                .username(user.getUsername())
                .updateTime(user.getUpdateTime())
                .build();
    }

}
