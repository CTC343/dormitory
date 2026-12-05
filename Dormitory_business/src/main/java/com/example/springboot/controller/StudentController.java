package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.common.SessionAuth;
import com.example.springboot.entity.Student;
import com.example.springboot.entity.User;
import com.example.springboot.service.StudentService;
import com.example.springboot.service.dto.AuthenticatedUserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
        if (studentService.getById(student.getUsername()) != null) return Result.error("-1", "学号已注册");
        student.setAvatar(null);
        return studentService.addNewStudent(student) == 1 ? Result.success() : Result.error("-1", "注册失败");
    }

    private void validateStudent(Student student, boolean requirePassword) {
        if (student.getUsername() == null || !student.getUsername().matches("[a-zA-Z0-9]{4,20}")) throw new IllegalArgumentException("学号须为 4～20 位字母或数字");
        if (student.getName() == null || student.getName().isBlank() || student.getName().length() > 30) throw new IllegalArgumentException("请填写正确的姓名");
        if (!"男".equals(student.getGender()) && !"女".equals(student.getGender())) throw new IllegalArgumentException("请选择性别");
        if (student.getAge() < 1 || student.getAge() > 100) throw new IllegalArgumentException("年龄须为 1～100");
        if (student.getPhoneNum() == null || !student.getPhoneNum().matches("1[3-9][0-9]{9}")) throw new IllegalArgumentException("请输入正确的手机号");
        if (student.getEmail() != null && !student.getEmail().isBlank() && !student.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("邮箱格式不正确");
        if (requirePassword) validatePassword(student.getPassword());
    }

    private void validatePassword(String value) {
        if (value == null || value.length() < 6 || value.length() > 32) throw new IllegalArgumentException("密码须为 6～32 位");
    }

    @PutMapping("/resetPassword/{username}")
    public Result<?> resetPassword(@PathVariable String username, @RequestBody java.util.Map<String, String> body, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        String value = body.get("newPassword");
        validatePassword(value);
        Student stored = studentService.getById(username);
        if (stored == null) return Result.error("-1", "学生不存在");
        Student update = new Student();
        update.setUsername(username);
        update.setPassword(com.example.springboot.common.PasswordUtil.encode(value));
        return studentService.update(new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Student>()
                .eq("username", username).set("password", update.getPassword())) ? Result.success() : Result.error("-1", "重置失败");
    }

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    @Resource
    private StudentService studentService;

    /**
     * 添加学生信息
     */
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

    /**
     * 更新学生信息
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Student student, HttpSession session) {
        SessionAuth.requireRole(session, "stu", "dormManager", "admin");
        Student stored = studentService.getById(student.getUsername());
        if (stored == null) return Result.error("-1", "学生不存在");
        if (SessionAuth.hasRole(session, "stu")) {
            SessionAuth.requireSelfOrAdmin(session, student.getUsername());
            if (student.getPhoneNum() == null || !student.getPhoneNum().matches("1[3-9][0-9]{9}")) return Result.error("-1", "请输入正确的手机号");
            stored.setPhoneNum(student.getPhoneNum());
            student = stored;
        } else {
            if (SessionAuth.hasRole(session, "dormManager")) {
                com.example.springboot.entity.DormRoom room = dormRoomService.judgeHadBed(student.getUsername());
                if (room == null) throw new SecurityException("只能维护本楼栋的学生");
                SessionAuth.requireManagedBuild(session, room.getDormBuildId());
            }
            validateStudent(student, false);
            com.example.springboot.entity.DormRoom room = dormRoomService.judgeHadBed(student.getUsername());
            if (room != null) housingPolicy.requireGender(student.getGender(), room);
            student.setPassword(stored.getPassword());
        }
        int i = studentService.updateNewStudent(student);
        if (i == 1) {
            if (student.getUsername().equals(SessionAuth.username(session))) {
                Student refreshed = studentService.getById(student.getUsername());
                refreshed.setPassword(null);
                session.setAttribute("User", refreshed);
            }
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    /**
     * 删除学生信息
     */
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

    /**
     * 查找学生信息
     */
    @GetMapping("/find")
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search,
                              HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        Page page = SessionAuth.hasRole(session, "admin")
                ? studentService.find(pageNum, pageSize, search)
                : studentService.findByDormBuild(pageNum, pageSize, search, SessionAuth.dormBuildId(session));
        if (page != null) {
            return Result.success(page);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    /**
     * 学生登录
     */
    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody User user, HttpSession session) {
        Student student = studentService.stuLogin(user.getUsername(), user.getPassword());
        if (student != null) {
            log.info("学生登录成功: {}", user.getUsername());
            session.setAttribute("Identity", "stu");
            AuthenticatedUserResponse response = AuthenticatedUserResponse.from(student);
            student.setPassword(null);
            session.setAttribute("User", student);
            return Result.success(response);
        } else {
            return Result.error("-1", "用户名或密码错误");
        }
    }

    /**
     * 主页顶部：学生统计
     */
    @GetMapping("/stuNum")
    public Result<?> stuNum(HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        int num = studentService.stuNum();
        if (num > 0) {
            return Result.success(num);
        } else {
            return Result.error("-1", "查询失败");
        }
    }


    /**
     * 床位信息，查询是否存在该学生
     * 床位信息，查询床位上的学生信息
     */
    @GetMapping("/exist/{value}")
    public Result<?> exist(@PathVariable String value) {
        Student student = studentService.stuInfo(value);
        if (student != null) {
            java.util.Map<String, Object> summary = new java.util.LinkedHashMap<>();
            summary.put("username", student.getUsername());
            summary.put("name", student.getName());
            summary.put("avatar", student.getAvatar());
            return Result.success(summary);
        } else {
            return Result.error("-1", "不存在该学生");
        }
    }
}
