package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.*;
import com.example.springboot.entity.*;
import com.example.springboot.service.StudentService;
import com.example.springboot.service.dto.AuthenticatedUserResponse;
import org.slf4j.*;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/stu")
public class StudentController {
    @Resource private com.example.springboot.service.DormRoomService dormRoomService;
    @Resource private com.example.springboot.service.HousingPolicy housingPolicy;

    @PostMapping("/register")
    public Result<?> register(@RequestBody Student student) {
        validateStudent(student, true);
        if (studentService.getById(student.getUsername()) != null)
            return Result.error("-1", "学号已注册");
        student.setAvatar(null);
        return studentService.addNewStudent(student) == 1
                ? Result.success()
                : Result.error("-1", "注册失败");
    }

    private void validateStudent(Student student, boolean requirePassword) {
        if (student.getUsername() == null || !student.getUsername().matches("[a-zA-Z0-9]{4,20}"))
            throw new IllegalArgumentException("学号须为 4～20 位字母或数字");
        if (student.getName() == null
                || student.getName().isBlank()
                || student.getName().length() > 30) throw new IllegalArgumentException("请填写正确的姓名");
        if (!"男".equals(student.getGender()) && !"女".equals(student.getGender()))
            throw new IllegalArgumentException("请选择性别");
        if (student.getAge() < 1 || student.getAge() > 100)
            throw new IllegalArgumentException("年龄须为 1～100");
        if (student.getPhoneNum() == null || !student.getPhoneNum().matches("1[3-9][0-9]{9}"))
            throw new IllegalArgumentException("请输入正确的手机号");
        if (student.getEmail() != null
                && !student.getEmail().isBlank()
                && !student.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("邮箱格式不正确");
        if (requirePassword) validatePassword(student.getPassword());
    }

    private void validatePassword(String value) {
        if (value == null || value.length() < 6 || value.length() > 32)
            throw new IllegalArgumentException("密码须为 6～32 位");
    }

    @PutMapping("/resetPassword/{username}")
    public Result<?> resetPassword(
            @PathVariable String username,
            @RequestBody java.util.Map<String, String> body,
            HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        String b = body.get("newPassword");
        validatePassword(b);
        Student c = studentService.getById(username);
        if (c == null) return Result.error("-1", "学生不存在");
        Student d = new Student();
        d.setUsername(username);
        d.setPassword(com.example.springboot.common.PasswordUtil.encode(b));
        return studentService.update(
                        new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Student>()
                                .eq("username", username)
                                .set("password", d.getPassword()))
                ? Result.success()
                : Result.error("-1", "重置失败");
    }

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);
    @Resource private StudentService studentService;

    @PostMapping("/add")
    public Result<?> add(@RequestBody Student student, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        validateStudent(student, true);
        int i = studentService.addNewStudent(student);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Student student, HttpSession session) {
        SessionAuth.requireRole(session, "stu", "dormManager", "admin");
        Student e = studentService.getById(student.getUsername());
        if (e == null) return Result.error("-1", "学生不存在");
        if (SessionAuth.hasRole(session, "stu")) {
            SessionAuth.requireSelfOrAdmin(session, student.getUsername());
            if (student.getPhoneNum() == null || !student.getPhoneNum().matches("1[3-9][0-9]{9}"))
                return Result.error("-1", "请输入正确的手机号");
            e.setPhoneNum(student.getPhoneNum());
            student = e;
        } else {
            if (SessionAuth.hasRole(session, "dormManager")) {
                com.example.springboot.entity.DormRoom f =
                        dormRoomService.judgeHadBed(student.getUsername());
                if (f == null) throw new SecurityException("只能维护本楼栋的学生");
                SessionAuth.requireManagedBuild(session, f.getDormBuildId());
            }
            validateStudent(student, false);
            com.example.springboot.entity.DormRoom g =
                    dormRoomService.judgeHadBed(student.getUsername());
            if (g != null) housingPolicy.requireGender(student.getGender(), g);
            student.setPassword(e.getPassword());
        }
        int i = studentService.updateNewStudent(student);
        if (i == 1) {
            if (student.getUsername().equals(SessionAuth.username(session))) {
                Student h = studentService.getById(student.getUsername());
                h.setPassword(null);
                session.setAttribute("User", h);
            }
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    @DeleteMapping("/delete/{username}")
    public Result<?> delete(@PathVariable String username, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        int i = studentService.deleteStudent(username);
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
        SessionAuth.requireRole(session, "admin", "dormManager");
        Page j =
                SessionAuth.hasRole(session, "admin")
                        ? studentService.find(pageNum, pageSize, search)
                        : studentService.findByDormBuild(
                                pageNum, pageSize, search, SessionAuth.dormBuildId(session));
        if (j != null) {
            return Result.success(j);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody User user, HttpSession session) {
        Student k = studentService.stuLogin(user.getUsername(), user.getPassword());
        if (k != null) {
            log.info("学生登录成功: {}", user.getUsername());
            session.setAttribute("Identity", "stu");
            AuthenticatedUserResponse l = AuthenticatedUserResponse.from(k);
            k.setPassword(null);
            session.setAttribute("User", k);
            return Result.success(l);
        } else {
            return Result.error("-1", "用户名或密码错误");
        }
    }

    @GetMapping("/stuNum")
    public Result<?> stuNum(HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        int m = studentService.stuNum();
        if (m > 0) {
            return Result.success(m);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    @GetMapping("/exist/{value}")
    public Result<?> exist(@PathVariable String value) {
        Student n = studentService.stuInfo(value);
        if (n != null) {
            java.util.Map<String, Object> o = new java.util.LinkedHashMap<>();
            o.put("username", n.getUsername());
            o.put("name", n.getName());
            o.put("avatar", n.getAvatar());
            return Result.success(o);
        } else {
            return Result.error("-1", "不存在该学生");
        }
    }
}
