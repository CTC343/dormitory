package com.example.springboot.service;

import com.example.springboot.common.PasswordUtil;
import com.example.springboot.entity.MaintenanceWorker;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

@Service
public class MaintenanceWorkerService {
    @Resource private JdbcTemplate jdbc;

    public MaintenanceWorker find(String b) {
        List<MaintenanceWorker> c =
                jdbc.query(
                        "SELECT * FROM maintenance_worker WHERE username = ?",
                        (r, i) -> {
                            MaintenanceWorker w = new MaintenanceWorker();
                            w.setUsername(r.getString("username"));
                            w.setPassword(r.getString("password"));
                            w.setName(r.getString("name"));
                            w.setPhoneNum(r.getString("phone_num"));
                            w.setActive(r.getInt("active"));
                            return w;
                        },
                        b);
        return c.isEmpty() ? null : c.get(0);
    }

    public MaintenanceWorker login(String d, String e) {
        MaintenanceWorker w = find(d);
        return w != null
                        && Integer.valueOf(1).equals(w.getActive())
                        && PasswordUtil.matches(e, w.getPassword())
                ? w
                : null;
    }

    public List<java.util.Map<String, Object>> directory() {
        return jdbc.query(
                "SELECT name, phone_num FROM maintenance_worker WHERE active = 1 ORDER BY name, username",
                (r, i) -> {
                    java.util.Map<String, Object> f = new java.util.LinkedHashMap<>();
                    f.put("name", r.getString("name"));
                    f.put("phoneNum", r.getString("phone_num"));
                    return f;
                });
    }

    public List<java.util.Map<String, Object>> all() {
        return jdbc.query(
                "SELECT username, name, phone_num, active FROM maintenance_worker ORDER BY username",
                (r, i) -> {
                    java.util.Map<String, Object> g = new java.util.LinkedHashMap<>();
                    g.put("username", r.getString("username"));
                    g.put("name", r.getString("name"));
                    g.put("phoneNum", r.getString("phone_num"));
                    g.put("active", r.getInt("active"));
                    return g;
                });
    }

    public void save(MaintenanceWorker w, boolean h) {
        if (w.getUsername() == null || !w.getUsername().matches("[a-zA-Z0-9]{4,20}"))
            throw new IllegalArgumentException("账号须为 4～20 位字母或数字");
        if (w.getName() == null || w.getName().isBlank() || w.getName().length() > 50)
            throw new IllegalArgumentException("请填写姓名（最多50字）");
        if (w.getPhoneNum() == null || !w.getPhoneNum().matches("1[3-9][0-9]{9}"))
            throw new IllegalArgumentException("请输入正确的手机号");
        if (w.getActive() == null || (w.getActive() != 0 && w.getActive() != 1))
            throw new IllegalArgumentException("账号状态不正确");
        MaintenanceWorker j = find(w.getUsername());
        if (h && j != null) throw new IllegalArgumentException("维修工账号已存在");
        if (!h && j == null) throw new IllegalArgumentException("维修工不存在");
        String k = w.getPassword();
        if (h || (k != null && !k.isBlank())) {
            if (k == null || k.length() < 6 || k.length() > 32)
                throw new IllegalArgumentException("密码须为6～32位");
            k = PasswordUtil.encode(k);
        } else k = j.getPassword();
        if (h)
            jdbc.update(
                    "INSERT INTO maintenance_worker (username,password,name,phone_num,active) VALUES (?,?,?,?,?)",
                    w.getUsername(),
                    k,
                    w.getName(),
                    w.getPhoneNum(),
                    w.getActive());
        else
            jdbc.update(
                    "UPDATE maintenance_worker SET name=?,phone_num=?,password=?,active=? WHERE username=?",
                    w.getName(),
                    w.getPhoneNum(),
                    k,
                    w.getActive(),
                    w.getUsername());
    }

    public boolean changePassword(String l, String m, String n) {
        return jdbc.update(
                        "UPDATE maintenance_worker SET password=? WHERE username=? AND password=? AND active=1",
                        n,
                        l,
                        m)
                == 1;
    }
}
