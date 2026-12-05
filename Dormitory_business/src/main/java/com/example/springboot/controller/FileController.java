package com.example.springboot.controller;

import cn.hutool.core.io.FileUtil;
import com.example.springboot.common.*;
import com.example.springboot.entity.*;
import com.example.springboot.service.*;
import com.example.springboot.service.dto.AvatarUpdateRequest;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.util.Base64;

@RestController
@RequestMapping("/files")
public class FileController {
    @Resource private com.example.springboot.service.DormRoomService studentRoomService;
    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Value(
            "${file.upload-dir:#{systemProperties['user.dir'] + '/springboot/src/main/resources/files/'}}")
    private String rootFilePath;

    @Resource private StudentService studentService;
    @Resource private AdminService adminService;
    @Resource private DormManagerService dormManagerService;
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;
    private static final java.util.Set<String> ALLOWED_TYPES =
            java.util.Set.of(".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp");

    @PostMapping("/upload")
    public Result<?> upload(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("-1", "文件为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.error("-1", "文件大小不能超过2MB");
        }
        String a = file.getOriginalFilename();
        if (a == null || !a.contains(".")) {
            return Result.error("-1", "文件名不合法");
        }
        String c = a.substring(a.lastIndexOf(".")).toLowerCase();
        if (!ALLOWED_TYPES.contains(c)) {
            return Result.error("-1", "仅支持 jpg/png/gif/bmp/webp 格式");
        }
        String d = new UID().produceUID();
        String e = d + c;
        String f = rootFilePath + e;
        log.info("文件上传: {} -> {}", a, e);
        FileUtil.writeBytes(file.getBytes(), f);
        return Result.success(e);
    }

    @PostMapping("/uploadAvatar/stu")
    public Result<?> uploadStuAvatar(
            @RequestBody AvatarUpdateRequest request, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        if (SessionAuth.hasRole(session, "dormManager")) {
            com.example.springboot.entity.DormRoom g =
                    studentRoomService.judgeHadBed(request.getUsername());
            if (g == null) throw new SecurityException("只能维护本楼栋学生");
            SessionAuth.requireManagedBuild(session, g.getDormBuildId());
        }
        String h = request.getAvatar();
        if (h != null && !h.isEmpty()) {
            if (h.contains("..") || h.contains("/") || h.contains("\\")) {
                return Result.error("-1", "文件名不合法");
            }
            Student j = studentService.getById(request.getUsername());
            if (j == null) return Result.error("-1", "学生不存在");
            j.setAvatar(h);
            int i = studentService.updateNewStudent(j);
            if (i == 1) {
                j.setPassword(null);
                return Result.success(h);
            }
        }
        return Result.error("-1", "设置头像失败");
    }

    @PostMapping("/uploadAvatar/admin")
    public Result<?> uploadAdminAvatar(
            @RequestBody AvatarUpdateRequest request, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        SessionAuth.requireSelfOrAdmin(session, request.getUsername());
        String k = request.getAvatar();
        if (k != null && !k.isEmpty()) {
            if (k.contains("..") || k.contains("/") || k.contains("\\")) {
                return Result.error("-1", "文件名不合法");
            }
            Admin l = adminService.getById(request.getUsername());
            if (l == null) return Result.error("-1", "管理员不存在");
            l.setAvatar(k);
            int i = adminService.updateAdmin(l);
            if (i == 1) {
                l.setPassword(null);
                session.setAttribute("User", l);
                return Result.success(k);
            }
        }
        return Result.error("-1", "设置头像失败");
    }

    @PostMapping("/uploadAvatar/dormManager")
    public Result<?> uploadDormManagerAvatar(
            @RequestBody AvatarUpdateRequest request, HttpSession session) {
        SessionAuth.requireRole(session, "dormManager");
        SessionAuth.requireSelfOrAdmin(session, request.getUsername());
        String m = request.getAvatar();
        if (m != null && !m.isEmpty()) {
            if (m.contains("..") || m.contains("/") || m.contains("\\")) {
                return Result.error("-1", "文件名不合法");
            }
            DormManager n = dormManagerService.getById(request.getUsername());
            if (n == null) return Result.error("-1", "宿管不存在");
            n.setAvatar(m);
            int i = dormManagerService.updateNewDormManager(n);
            if (i == 1) {
                n.setPassword(null);
                session.setAttribute("User", n);
                return Result.success(m);
            }
        }
        return Result.error("-1", "设置头像失败");
    }

    @GetMapping("/initAvatar/{filename}")
    public Result<?> initAvatar(@PathVariable String filename) throws IOException {
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return Result.error("-1", "文件名不合法");
        }
        log.info("加载头像: {}", filename);
        String o = rootFilePath + filename;
        return Result.success(getImage(o));
    }

    @GetMapping("/image/{filename}")
    public Result<?> image(@PathVariable String filename) throws IOException {
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return Result.error("-1", "鏂囦欢鍚嶄笉鍚堟硶");
        }
        String p = rootFilePath + filename;
        return Result.success(getImage(p));
    }

    private String getImage(String path) throws IOException {
        try (FileInputStream q = new FileInputStream(path);
                ByteArrayOutputStream r = new ByteArrayOutputStream()) {
            byte[] b = new byte[1024];
            int s;
            while ((s = q.read(b)) != -1) {
                r.write(b, 0, s);
            }
            byte[] t = r.toByteArray();
            Base64.Encoder u = Base64.getEncoder();
            return u.encodeToString(t);
        }
    }
}
