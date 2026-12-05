package com.example.springboot.controller;

import com.example.springboot.common.*;
import com.example.springboot.service.dto.AuthenticatedUserResponse;
import org.springframework.web.bind.annotation.*;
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
        String a = SessionAuth.username(session);
        String b = body.get("oldPassword");
        String c = body.get("newPassword");
        if (c == null || c.length() < 6 || c.length() > 32)
            return Result.error("-1", "新密码须为 6～32 位");
        if (!c.equals(body.get("confirmPassword"))) return Result.error("-1", "两次输入的新密码不一致");
        if (c.equals(b)) return Result.error("-1", "新密码不能与旧密码相同");
        String d;
        String e = SessionAuth.identity(session);
        if ("stu".equals(e)) {
            Student f = studentMapper.selectById(a);
            d = f == null ? null : f.getPassword();
        } else if ("dormManager".equals(e)) {
            DormManager g = dormManagerMapper.selectById(a);
            d = g == null ? null : g.getPassword();
        } else if ("worker".equals(e)) {
            MaintenanceWorker h = workerService.find(a);
            d = h == null ? null : h.getPassword();
        } else {
            Admin i = adminMapper.selectById(a);
            d = i == null ? null : i.getPassword();
        }
        if (!PasswordUtil.matches(b, d)) return Result.error("-1", "原密码不正确");
        String j = PasswordUtil.encode(c);
        int k;
        if ("stu".equals(e))
            k =
                    studentMapper.update(
                            null,
                            new UpdateWrapper<Student>()
                                    .eq("username", a)
                                    .eq("password", d)
                                    .set("password", j));
        else if ("dormManager".equals(e))
            k =
                    dormManagerMapper.update(
                            null,
                            new UpdateWrapper<DormManager>()
                                    .eq("username", a)
                                    .eq("password", d)
                                    .set("password", j));
        else if ("worker".equals(e)) k = workerService.changePassword(a, d, j) ? 1 : 0;
        else
            k =
                    adminMapper.update(
                            null,
                            new UpdateWrapper<Admin>()
                                    .eq("username", a)
                                    .eq("password", d)
                                    .set("password", j));
        if (k != 1) return Result.error("-1", "密码已发生变化，请重新登录后重试");
        session.invalidate();
        return Result.success();
    }

    @GetMapping("/loadIdentity")
    public Result<?> loadIdentity(HttpSession session) {
        Object l = session.getAttribute("Identity");
        if (l != null) {
            return Result.success(l);
        } else {
            return Result.error("-1", "加载失败");
        }
    }

    @GetMapping("/loadUserInfo")
    public Result<?> loadUserInfo(HttpSession session) {
        Object m = session.getAttribute("User");
        if (m != null) {
            String n = SessionAuth.username(session);
            if (SessionAuth.hasRole(session, "stu")) m = studentMapper.selectById(n);
            else if (SessionAuth.hasRole(session, "dormManager"))
                m = dormManagerMapper.selectById(n);
            else if (SessionAuth.hasRole(session, "admin")) m = adminMapper.selectById(n);
            else if (SessionAuth.hasRole(session, "worker")) m = workerService.find(n);
            if (m == null) {
                session.invalidate();
                return Result.error("401", "账号不存在，请重新登录");
            }
            if (m instanceof Student) ((Student) m).setPassword(null);
            else if (m instanceof DormManager) ((DormManager) m).setPassword(null);
            else if (m instanceof Admin) ((Admin) m).setPassword(null);
            else if (m instanceof MaintenanceWorker) ((MaintenanceWorker) m).setPassword(null);
            session.setAttribute("User", m);
            return Result.success(AuthenticatedUserResponse.from(m));
        } else {
            return Result.error("-1", "加载失败");
        }
    }

    @GetMapping("/signOut")
    public Result<?> signOut(HttpSession session) {
        session.invalidate();
        return Result.success();
    }
}
