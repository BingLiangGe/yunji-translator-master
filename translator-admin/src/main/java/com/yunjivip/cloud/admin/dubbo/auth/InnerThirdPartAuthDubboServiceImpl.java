package com.yunjivip.cloud.admin.dubbo.auth;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.user.*;
import com.yunjivip.cloud.admin.service.*;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.core.utils.MD5;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.dto.ThirdPartAuthorizationDTO;
import com.yunjivip.cloud.dubbo.dto.ThirdPartRegisterDTO;
import com.yunjivip.cloud.dubbo.service.auth.InnerThirdPartAuthDubboService;
import com.yunjivip.cloud.dubbo.vo.auth.TokenVo;
import com.yunjivip.cloud.starter.webflux.utils.TokenUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/9
 */
@Slf4j
@DubboService
public class InnerThirdPartAuthDubboServiceImpl implements InnerThirdPartAuthDubboService {

    @Autowired
    private CloudAppInfoService cloudAppInfoService;

    @Autowired
    private CloudUserService cloudUserService;

    @Autowired
    private CloudUserAppService cloudUserAppService;

    @Autowired
    private CloudUserAccountService cloudUserAccountService;

    @Autowired
    private SysUserRoleService userRoleService;

    @Autowired
    private SysRoleService roleService;


    @Override
    public TokenVo thirdPartAuthorization(ThirdPartAuthorizationDTO authorizationDTO) {
        CloudAppInfo appInfo = cloudAppInfoService.getById(authorizationDTO.getAppId());
        if (appInfo == null) {
            throw new BusinessException(ResponseStatus.APP_INFO_NOT_FOUND);
        }
        //step 1.validation signature
        //signature = MD5(appId+apiKey+salt+userId)
        StringBuffer sb = new StringBuffer(String.valueOf(appInfo.getId()));
        sb.append(appInfo.getApiKey()).append(authorizationDTO.getSalt())
                .append(authorizationDTO.getUserId());
        String signature = MD5.MD5Encode(sb.toString());
        if (!StringUtils.equals(authorizationDTO.getSign(), signature)) {
            throw new BusinessException(ResponseStatus.ILLEGAL_REQUEST);
        }
        //step 2.Verify that the user is bound to the application
        CloudUserApp userApp = cloudUserAppService.getOne(Wrappers.<CloudUserApp>lambdaQuery()
                .eq(CloudUserApp::getUserId, authorizationDTO.getUserId())
                .eq(CloudUserApp::getAppId, authorizationDTO.getAppId())
        );
        //User not found.
        if (userApp == null) throw new BusinessException(ResponseStatus.USER_NOT_FOUND);
        //step 3. Verified get User information.
        CloudUser user = cloudUserService.getById(authorizationDTO.getUserId());
        //User not found.
        if (user == null) throw new BusinessException(ResponseStatus.USER_NOT_FOUND);

        CloudUserAccount userAccount = cloudUserAccountService.getOne(Wrappers.<CloudUserAccount>lambdaQuery()
                .eq(CloudUserAccount::getUserId, user.getId())
                .eq(CloudUserAccount::getAppId, appInfo.getId())
                .eq(CloudUserAccount::getEnabled, 1)
                .eq(CloudUserAccount::getDeleteFlag, 0)
        );
        //如果没有账户
        if (userAccount == null) {
            userAccount = new CloudUserAccount();
            userAccount.setAppId(appInfo.getId());
            userAccount.setUserId(user.getId());
            userAccount.setAccountType(1);
            userAccount.setId(SnowFlake.nextId());
            cloudUserAccountService.save(userAccount);
        }
        //step 4. Generate token
        Map<String, String> claim = new ConcurrentHashMap<>();
        claim.put("appId", String.valueOf(authorizationDTO.getAppId()));
        claim.put("userId", String.valueOf(authorizationDTO.getUserId()));
        claim.put("username", user.getUsername());
        claim.put("phone", user.getPhone());
        claim.put("accountId", String.valueOf(userAccount.getId()));
        //TODO 角色信息 列表信息
//        claim.put("authoise","");

        String jwtToken = JWTUtil.createJWTToken(appInfo.getApiSecretKey(), claim, 7L, TimeUnit.DAYS);
        TokenVo tokenVo = TokenVo.initToken(jwtToken, JWTUtil.getTime(7L, TimeUnit.DAYS));
        tokenVo.setUsername(user.getUsername());
        tokenVo.setUserId(user.getId());
        tokenVo.setPwdFlag(!StringUtils.isBlank(user.getPassword()));
        tokenVo.setAccountId(userAccount.getId());
        return tokenVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenVo thirdPartRegister(ThirdPartRegisterDTO registerDTO) {
        //step 1.Determine whether the application information exists
        CloudAppInfo appInfo = cloudAppInfoService.getById(registerDTO.getAppId());
        if (appInfo == null) {
            throw new BusinessException(ResponseStatus.APP_INFO_NOT_FOUND);
        }
        //step 2. Verify that the signature is correct
        //signature=MD5(appid+apiKey+phone+salt)
        StringBuffer sb = new StringBuffer(String.valueOf(registerDTO.getAppId()));
        sb.append(appInfo.getApiKey()).append(registerDTO.getPhone()).append(registerDTO.getSalt());
        String signature = MD5.MD5Encode(sb.toString());
        if (!StringUtils.equals(registerDTO.getSign(), signature))
            throw new BusinessException(ResponseStatus.ILLEGAL_REQUEST);
        //step 3.If the user already exists
        CloudUser cloudUser = cloudUserService.loadUserByPhone(registerDTO.getPhone());
        CloudUserAccount userAccount=null;
        if (cloudUser != null) {
            //开始判断用户是否绑定了当前APP，并且开通了当前APP的账户
            CloudUserApp userApp = cloudUserAppService.getOne(Wrappers.<CloudUserApp>lambdaQuery()
                    .eq(CloudUserApp::getUserId, cloudUser.getId())
                    .eq(CloudUserApp::getAppId, registerDTO.getAppId())
            );
            int count = cloudUserAccountService.count(Wrappers.<CloudUserAccount>lambdaQuery()
                    .eq(CloudUserAccount::getUserId, cloudUser.getId())
                    .eq(CloudUserAccount::getAppId, registerDTO.getAppId()));
            if(count<1){
                userAccount=notBindApp(appInfo,cloudUser);
            }else if(userApp!=null && count > 0){
                userAccount=alreadyBindApp(appInfo,cloudUser);
            }
        }else{
            // User not register
            cloudUser=CloudUser.builder()
                    .id(SnowFlake.nextId())
                    .phone(registerDTO.getPhone())
                    .username(registerDTO.getUsername())
                    .enabled(1)
                    .lastLoginTime(LocalDateTime.now())
                    .loginCount(1)
                    .build();
            cloudUserService.save(cloudUser);
            userAccount=notBindApp(appInfo,cloudUser);
        }
        Map<String,String> claim=new HashMap<>();
        claim.put("userId",String.valueOf(cloudUser.getId()));
        claim.put("appId",String.valueOf(appInfo.getId()));
        claim.put("phone",cloudUser.getPhone());
        claim.put("username",cloudUser.getUsername());
        claim.put("accountId",String.valueOf(userAccount.getId()));
        String toke = JWTUtil.createJWTToken(appInfo.getApiKey(), claim, 7, TimeUnit.DAYS);
        TokenVo tokenVo = TokenVo.initToken(toke, JWTUtil.getTime(7, TimeUnit.DAYS));
        tokenVo.setAccountId(userAccount.getId());
        tokenVo.setUserId(cloudUser.getId());
        tokenVo.setUsername(cloudUser.getUsername());
        tokenVo.setPwdFlag(!StringUtils.isBlank(cloudUser.getPassword()));
        return tokenVo;
    }


    /**
     * 当已经绑定过App
     * @param appInfo
     * @param user
     * @return
     */
    private CloudUserAccount alreadyBindApp(CloudAppInfo appInfo,CloudUser user){
        CloudUserAccount userAccount = cloudUserAccountService.getOne(Wrappers.<CloudUserAccount>lambdaQuery()
                .eq(CloudUserAccount::getUserId, user.getId())
                .eq(CloudUserAccount::getAppId, appInfo.getId())
        );
        if(userAccount!=null) return userAccount;
        //开始为当前用户的App绑定对应的账户
        userAccount=new CloudUserAccount();
        userAccount.setUserId(user.getId());
        userAccount.setAppId(appInfo.getId());
        userAccount.setAccountType(1);
        userAccount.setId(SnowFlake.nextId());
        boolean saveAccountBool = cloudUserAccountService.save(userAccount);
        if(!saveAccountBool){
            log.info("用户创建账户失败，userId：{}, appId：{}",user.getId(),appInfo.getId());
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        bindDefaultRole(user.getId(),userAccount.getId());
        return userAccount;
    }

    /**
     * 未绑定过APP
     * @param appInfo
     * @param user
     * @return
     */
    private CloudUserAccount notBindApp(CloudAppInfo appInfo,CloudUser user){
        CloudUserApp userApp=CloudUserApp.builder()
                .userId(user.getId())
                .appId(appInfo.getId())
                .id(SnowFlake.nextId())
                .build();
        boolean saveBool = cloudUserAppService.save(userApp);
        if(!saveBool){
            log.info("用户绑定APP失败");
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        CloudUserAccount userAccount = new CloudUserAccount();
        userAccount.setId(SnowFlake.nextId());
        userAccount.setUserId(user.getId());
        userAccount.setAppId(appInfo.getId());
        userAccount.setAccountType(1);
        boolean saveAccountBool = cloudUserAccountService.save(userAccount);
        if(!saveAccountBool){
            log.info("用户创建APP账户失败，userId：{}, appId：{}",user.getId(),appInfo.getId());
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        bindDefaultRole(user.getId(),userAccount.getId());
        return userAccount;
    }

    /**
     * 绑定默认的角色信息
     * @param userId
     * @param accountId
     * @return
     */
    private boolean bindDefaultRole(Long userId,Long accountId){
        SysRole defaultRole = roleService.getDefaultRole();
        //保存用户角色信息
        SysUserRole userRole=new SysUserRole();
        userRole.setUserId(userId);
        userRole.setAccountId(accountId);
        userRole.setRoleId(defaultRole.getId());
        userRole.setId(SnowFlake.nextId());
        userRole.setEnabled(1);
        userRole.setExpireTime(-1);
        userRole.setVersion(1);
        userRole.setCreateTime(LocalDateTime.now());
        userRole.setCreateUser(String.valueOf(userId));
        userRole.setUpdateTime(LocalDateTime.now());
        userRole.setUpdateUser(userRole.getCreateUser());
        return userRoleService.save(userRole);
    }

//    private CloudUserAccount
}
