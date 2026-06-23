package com.student.manage.controller;

import com.student.manage.common.Result;
import com.student.manage.entity.SysUser;
import com.student.manage.service.SysUserService;
import com.student.manage.util.SessionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/profile")
    public String profile(HttpServletRequest request, Model model) {
        SysUser loginUser = SessionUtil.getLoginUser(request);
        if (loginUser != null) {
            SysUser user = sysUserService.getById(loginUser.getId());
            model.addAttribute("user", user);
        }
        return "user/profile";
    }

    @PostMapping("/profile")
    @ResponseBody
    public Result<?> updateProfile(SysUser user, HttpSession session) {
        boolean update = sysUserService.updateById(user);
        if (update) {
            SysUser updatedUser = sysUserService.getById(user.getId());
            SessionUtil.setLoginUser(session, updatedUser);
            return Result.success();
        }
        return Result.fail("修改失败");
    }

    @GetMapping("/password")
    public String password() {
        return "user/password";
    }

    @PostMapping("/password")
    @ResponseBody
    public Result<?> updatePassword(String oldPwd, String newPwd, HttpServletRequest request) {
        SysUser loginUser = SessionUtil.getLoginUser(request);
        if (loginUser == null) {
            return Result.fail("用户未登录");
        }
        boolean result = sysUserService.updatePassword(loginUser.getId(), oldPwd, newPwd);
        return result ? Result.success() : Result.fail("密码修改失败");
    }

}
