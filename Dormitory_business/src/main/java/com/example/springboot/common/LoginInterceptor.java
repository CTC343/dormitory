package com.example.springboot.common;

import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginInterceptor implements HandlerInterceptor {
    private com.example.springboot.service.MaintenanceWorkerService workers;
    public LoginInterceptor() { }
    public LoginInterceptor(com.example.springboot.service.MaintenanceWorkerService workers) { this.workers = workers; }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute("User");
        if (user != null && "worker".equals(session.getAttribute("Identity")) && workers != null) {
            com.example.springboot.entity.MaintenanceWorker worker = workers.find(SessionAuth.username(session));
            if (worker == null || !Integer.valueOf(1).equals(worker.getActive())) {
                session.invalidate(); user = null;
            }
        }
        if (user != null) {
            return true;
        }
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":\"401\",\"msg\":\"未登录，请先登录\"}");
        return false;
    }
}
