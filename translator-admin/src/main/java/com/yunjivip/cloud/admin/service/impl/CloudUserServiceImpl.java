package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.user.CloudUserMapper;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.service.CloudUserService;
import org.springframework.stereotype.Service;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Service
public class CloudUserServiceImpl extends ServiceImpl<CloudUserMapper, CloudUser> implements CloudUserService {

    @Override
    public CloudUser loadUserByPhone(String phone) {
        return this.getOne(Wrappers.<CloudUser>lambdaQuery()
                .eq(CloudUser::getPhone, phone)
                .eq(CloudUser::getEnabled, 1)
        );
    }
}
