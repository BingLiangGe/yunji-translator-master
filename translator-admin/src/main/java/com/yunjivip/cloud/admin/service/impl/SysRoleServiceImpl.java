package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.user.SysRoleMapper;
import com.yunjivip.cloud.admin.model.user.SysRole;
import com.yunjivip.cloud.admin.service.SysRoleService;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/8
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    //默认的角色Code
    private final String DEFAULT_ROLE_CODE="ROLE_USER";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    @Override
    public List<SysRole> selectAll() {
        List<SysRole> roles = null;
        if(redisTemplate.opsForHash().hasKey(RedisPrefixKey.SYSTEM_ROLE,RedisPrefixKey.SYSTEM_ROLE_ALL_FIELD)){
            roles = (List<SysRole>) redisTemplate.opsForHash().get(RedisPrefixKey.SYSTEM_ROLE, RedisPrefixKey.SYSTEM_ROLE_ALL_FIELD);
        }else{
            roles = this.list();
            redisTemplate.opsForHash().put(RedisPrefixKey.SYSTEM_ROLE, RedisPrefixKey.SYSTEM_ROLE_ALL_FIELD, roles);
        }
        return roles;
    }

    @Override
    public SysRole getDefaultRole() {
        SysRole defaultRole=null;
        if(redisTemplate.opsForHash().hasKey(RedisPrefixKey.SYSTEM_ROLE,RedisPrefixKey.SYSTEM_ROLE_DEFAULT_FIELD)){
            defaultRole = (SysRole) redisTemplate.opsForHash().get(RedisPrefixKey.SYSTEM_ROLE, RedisPrefixKey.SYSTEM_ROLE_DEFAULT_FIELD);
        }else{
            defaultRole = this.getOne(Wrappers.<SysRole>lambdaQuery().eq(SysRole::getRoleCode, DEFAULT_ROLE_CODE).eq(SysRole::getDeleteFlag, 0));
            redisTemplate.opsForHash().put(RedisPrefixKey.SYSTEM_ROLE,RedisPrefixKey.SYSTEM_ROLE_DEFAULT_FIELD,defaultRole);
        }
        return defaultRole;
    }
}
