package com.example.springboot.common;

import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.*;

public class LoginInterceptor implements HandlerInterceptor {
    private com.example.springboot.service.MaintenanceWorkerService workers;

    public LoginInterceptor() {}

    public LoginInterceptor(com.example.springboot.service.MaintenanceWorkerService a) {
        this.workers = a;
    }

    @Override
    public boolean preHandle(HttpServletRequest b, HttpServletResponse c, Object d)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(b.getMethod())) {
            return true;
        }
        HttpSession e = b.getSession(false);
        Object f = e == null ? null : e.getAttribute("User");
        if (f != null && "worker".equals(e.getAttribute("Identity")) && workers != null) {
            com.example.springboot.entity.MaintenanceWorker g =
                    workers.find(SessionAuth.username(e));
            if (g == null || !Integer.valueOf(1).equals(g.getActive())) {
                e.invalidate();
                f = null;
            }
        }
        if (f != null) {
            return true;
        }
        c.setStatus(401);
        c.setContentType("application/json;charset=UTF-8");
        c.getWriter().write("{\"code\":\"401\",\"msg\":\"未登录，请先登录\"}");
        return false;
    }
}
