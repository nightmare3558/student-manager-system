package com.student.manage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manage.entity.SysUser;

public interface SysUserService extends IService<SysUser> {

    SysUser login(String username, String password, Integer role);

    SysUser findByUsername(String username);

    boolean updatePassword(Integer userId, String oldPwd, String newPwd);
}
