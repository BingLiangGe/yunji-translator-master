package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.user.SysRole;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/8
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 获取所有的系统角色信息
     * @return
     */
    List<SysRole> selectAll();

    /**
     * 获取默认角色
     * @return
     */
    SysRole getDefaultRole();
}
