package com.student.manage.util;

import com.student.manage.entity.SysUser;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public class SessionUtil {

    public static final String LOGIN_USER = "loginUser";

    public static SysUser getLoginUser(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Object obj = session.getAttribute(LOGIN_USER);
        if (obj == null) {
            return null;
        }
        return (SysUser) obj;
    }

    public static SysUser getLoginUser(HttpSession session) {
        Object obj = session.getAttribute(LOGIN_USER);
        if (obj == null) {
            return null;
        }
        return (SysUser) obj;
    }

    public static void setLoginUser(HttpSession session, SysUser user) {
        session.setAttribute(LOGIN_USER, user);
    }

    public static void removeLoginUser(HttpSession session) {
        session.removeAttribute(LOGIN_USER);
    }

}
