package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.service.dto.AuthenticatedUserResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.example.springboot.common.SessionAuth;
import com.example.springboot.common.PasswordUtil;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.*;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import javax.annotation.Resource;
import java.util.Map;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/main")
public class MainController {
    @Resource private StudentMapper studentMapper;
    @Resource private DormManagerMapper dormManagerMapper;
    @Resource private AdminMapper adminMapper;
    @Resource private com.example.springboot.service.MaintenanceWorkerService workerService;

    @PutMapping("/password")
    public Result<?> changePassword(@RequestBody Map<String, String> body, HttpSession session) {
        SessionAuth.requireRole(session, "stu", "dormManager", "admin", "worker");
        String username = SessionAuth.username(session);
        String oldPassword = body.get("oldPassword");
        String value = body.get("newPassword");
        if (value == null || value.length() < 6 || value.length() > 32) return Result.error("-1", "新密码须为 6～32 位");
        if (!value.equals(body.get("confirmPassword"))) return Result.error("-1", "两次输入的新密码不一致");
        if (value.equals(oldPassword)) return Result.error("-1", "新密码不能与旧密码相同");
        String stored;
        String role = SessionAuth.identity(session);
        if ("stu".equals(role)) {
            Student user = studentMapper.selectById(username);
            stored = user == null ? null : user.getPassword();
        } else if ("dormManager".equals(role)) {
            DormManager user = dormManagerMapper.selectById(username);
            stored = user == null ? null : user.getPassword();
        } else if ("worker".equals(role)) {
            MaintenanceWorker user = workerService.find(username);
            stored = user == null ? null : user.getPassword();
        } else {
            Admin user = adminMapper.selectById(username);
            stored = user == null ? null : user.getPassword();
        }
        if (!PasswordUtil.matches(oldPassword, stored)) return Result.error("-1", "原密码不正确");
        String encoded = PasswordUtil.encode(value);
        int count;
        if ("stu".equals(role)) count = studentMapper.update(null, new UpdateWrapper<Student>().eq("username", username).eq("password", stored).set("password", encoded));
        else if ("dormManager".equals(role)) count = dormManagerMapper.update(null, new UpdateWrapper<DormManager>().eq("username", username).eq("password", stored).set("password", encoded));
        else if ("worker".equals(role)) count = workerService.changePassword(username, stored, encoded) ? 1 : 0;
        else count = adminMapper.update(null, new UpdateWrapper<Admin>().eq("username", username).eq("password", stored).set("password", encoded));
        if (count != 1) return Result.error("-1", "密码已发生变化，请重新登录后重试");
        session.invalidate();
        return Result.success();
    }

    /**
     * 获取身份信息
     */
    @GetMapping("/loadIdentity")
    public Result<?> loadIdentity(HttpSession session) {
        Object identity = session.getAttribute("Identity");

        if (identity != null) {
            return Result.success(identity);
        } else {
            return Result.error("-1", "加载失败");
        }
    }

    /**
     * 获取个人信息
     */
    @GetMapping("/loadUserInfo")
    public Result<?> loadUserInfo(HttpSession session) {
        Object User = session.getAttribute("User");

        if (User != null) {
            String username = SessionAuth.username(session);
            if (SessionAuth.hasRole(session, "stu")) User = studentMapper.selectById(username);
            else if (SessionAuth.hasRole(session, "dormManager")) User = dormManagerMapper.selectById(username);
            else if (SessionAuth.hasRole(session, "admin")) User = adminMapper.selectById(username);
            else if (SessionAuth.hasRole(session, "worker")) User = workerService.find(username);
            if (User == null) {
                session.invalidate();
                return Result.error("401", "账号不存在，请重新登录");
            }
            if (User instanceof Student) ((Student) User).setPassword(null);
            else if (User instanceof DormManager) ((DormManager) User).setPassword(null);
            else if (User instanceof Admin) ((Admin) User).setPassword(null);
            else if (User instanceof MaintenanceWorker) ((MaintenanceWorker) User).setPassword(null);
            session.setAttribute("User", User);
            return Result.success(AuthenticatedUserResponse.from(User));
        } else {
            return Result.error("-1", "加载失败");
        }
    }

    /**
     * 退出登录
     */
    @GetMapping("/signOut")
    public Result<?> signOut(HttpSession session) {
        session.invalidate();
        return Result.success();
    }
}
