package com.student.manage.controller;

import com.student.manage.common.Result;
import com.student.manage.entity.SysUser;
import com.student.manage.service.SysUserService;
import com.student.manage.util.SessionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    @ResponseBody
    public Result<?> doLogin(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam Integer role,
                             HttpSession session) {
        SysUser user = sysUserService.login(username, password, role);
        if (user == null) {
            return Result.fail("用户名或密码错误");
        }
        SessionUtil.setLoginUser(session, user);
        return Result.success(user);
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        SessionUtil.removeLoginUser(session);
        return "redirect:/login";
    }

}
