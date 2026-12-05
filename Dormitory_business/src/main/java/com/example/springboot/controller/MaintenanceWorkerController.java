package com.example.springboot.controller;

import com.example.springboot.common.*;
import com.example.springboot.entity.*;
import com.example.springboot.service.MaintenanceWorkerService;
import com.example.springboot.service.dto.AuthenticatedUserResponse;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/worker")
public class MaintenanceWorkerController {
    @Resource private MaintenanceWorkerService service;

    @PostMapping("/login")
    public Result<?> login(@RequestBody User user, HttpSession session) {
        MaintenanceWorker a = service.login(user.getUsername(), user.getPassword());
        if (a == null) return Result.error("-1", "用户名或密码错误，或账号已停用");
        a.setPassword(null);
        session.setAttribute("Identity", "worker");
        session.setAttribute("User", a);
        return Result.success(AuthenticatedUserResponse.from(a));
    }

    @GetMapping("/directory")
    public Result<?> directory(HttpSession session) {
        SessionAuth.requireRole(session, "stu", "admin", "dormManager", "worker");
        return Result.success(service.directory());
    }

    @GetMapping("/all")
    public Result<?> all(HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        return Result.success(service.all());
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody MaintenanceWorker worker, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        service.save(worker, true);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody MaintenanceWorker worker, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        service.save(worker, false);
        return Result.success();
    }
}
