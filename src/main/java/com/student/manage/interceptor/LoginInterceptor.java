package com.student.manage.interceptor;

import com.student.manage.entity.SysUser;
import com.student.manage.util.SessionUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        SysUser loginUser = SessionUtil.getLoginUser(request);
        if (loginUser == null) {
            redirectLogin(request, response);
            return false;
        }

        String uri = request.getRequestURI();
        Integer role = loginUser.getRole();

        if (!hasPermission(role, uri)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "无权限访问");
            return false;
        }

        return true;
    }

    private boolean hasPermission(Integer role, String uri) {
        if (role == null) {
            return false;
        }
        if (role == 1) {
            return true;
        }
        if (role == 2) {
            if (uri.startsWith("/teacher") || uri.startsWith("/student") || uri.startsWith("/score")
                    || uri.startsWith("/notice") || uri.startsWith("/user") || uri.startsWith("/index")
                    || uri.equals("/")) {
                return true;
            }
        }
        if (role == 3) {
            if (uri.startsWith("/student") || uri.startsWith("/score") || uri.startsWith("/notice")
                    || uri.startsWith("/user") || uri.startsWith("/index") || uri.equals("/")) {
                return true;
            }
        }
        return uri.startsWith("/user") || uri.startsWith("/index") || uri.equals("/") || uri.startsWith("/notice");
    }

    private void redirectLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String xRequestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(xRequestedWith)) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录\",\"data\":null}");
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

}
