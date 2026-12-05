package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.*;
import com.example.springboot.entity.*;
import com.example.springboot.service.DormManagerService;
import com.example.springboot.service.dto.AuthenticatedUserResponse;
import org.slf4j.*;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/dormManager")
public class DormManagerController {
    private static final Logger log = LoggerFactory.getLogger(DormManagerController.class);
    @Resource private DormManagerService dormManagerService;

    @PostMapping("/add")
    public Result<?> add(@RequestBody DormManager dormManager, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        int i = dormManagerService.addNewDormManager(dormManager);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody DormManager dormManager, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        SessionAuth.requireSelfOrAdmin(session, dormManager.getUsername());
        if (!SessionAuth.hasRole(session, "admin")) {
            dormManager.setDormBuildId(SessionAuth.dormBuildId(session));
        }
        int i = dormManagerService.updateNewDormManager(dormManager);
        if (i == 1) {
            if (dormManager.getUsername().equals(SessionAuth.username(session))) {
                DormManager a = dormManagerService.getById(dormManager.getUsername());
                a.setPassword(null);
                session.setAttribute("User", a);
            }
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    @DeleteMapping("/delete/{username}")
    public Result<?> delete(@PathVariable String username, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        int i = dormManagerService.deleteDormManager(username);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "删除失败");
        }
    }

    @GetMapping("/find")
    public Result<?> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "") String search,
            HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        Page b = dormManagerService.find(pageNum, pageSize, search);
        if (b != null) {
            return Result.success(b);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody User user, HttpSession session) {
        DormManager c = dormManagerService.dormManagerLogin(user.getUsername(), user.getPassword());
        if (c != null) {
            log.info("宿管登录成功: {}", user.getUsername());
            session.setAttribute("Identity", "dormManager");
            AuthenticatedUserResponse d = AuthenticatedUserResponse.from(c);
            c.setPassword(null);
            session.setAttribute("User", c);
            return Result.success(d);
        } else {
            return Result.error("-1", "用户名或密码错误");
        }
    }
}
