package com.student.manage.service.impl;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manage.entity.SysUser;
import com.student.manage.mapper.SysUserMapper;
import com.student.manage.service.SysUserService;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Override
    public SysUser login(String username, String password, Integer role) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username)
                .eq(SysUser::getPassword, SecureUtil.md5(password))
                .eq(SysUser::getRole, role)
                .eq(SysUser::getStatus, 1);
        return getOne(wrapper);
    }

    @Override
    public SysUser findByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return getOne(wrapper);
    }

    @Override
    public boolean updatePassword(Integer userId, String oldPwd, String newPwd) {
        SysUser user = getById(userId);
        if (user == null) {
            return false;
        }
        if (!user.getPassword().equals(SecureUtil.md5(oldPwd))) {
            return false;
        }
        user.setPassword(SecureUtil.md5(newPwd));
        return updateById(user);
    }
}
