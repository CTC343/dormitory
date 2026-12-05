package com.example.springboot.controller;

import com.example.springboot.common.*;
import com.example.springboot.entity.*;
import com.example.springboot.service.AdminService;
import com.example.springboot.service.dto.AuthenticatedUserResponse;
import org.slf4j.*;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    @Resource private AdminService adminService;

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody User user, HttpSession session) {
        Admin a = adminService.adminLogin(user.getUsername(), user.getPassword());
        if (a != null) {
            log.info("管理员登录成功: {}", user.getUsername());
            session.setAttribute("Identity", "admin");
            AuthenticatedUserResponse b = AuthenticatedUserResponse.from(a);
            a.setPassword(null);
            session.setAttribute("User", a);
            return Result.success(b);
        } else {
            return Result.error("-1", "用户名或密码错误");
        }
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Admin admin, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        SessionAuth.requireSelfOrAdmin(session, admin.getUsername());
        int i = adminService.updateAdmin(admin);
        if (i == 1) {
            Admin c = adminService.getById(admin.getUsername());
            c.setPassword(null);
            session.setAttribute("User", c);
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }
}
