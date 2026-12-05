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

    public MaintenanceWorker find(String username) {
        List<MaintenanceWorker> rows = jdbc.query("SELECT * FROM maintenance_worker WHERE username = ?", (r, i) -> {
            MaintenanceWorker w = new MaintenanceWorker();
            w.setUsername(r.getString("username")); w.setPassword(r.getString("password"));
            w.setName(r.getString("name")); w.setPhoneNum(r.getString("phone_num")); w.setActive(r.getInt("active"));
            return w;
        }, username);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public MaintenanceWorker login(String username, String password) {
        MaintenanceWorker w = find(username);
        return w != null && Integer.valueOf(1).equals(w.getActive()) && PasswordUtil.matches(password, w.getPassword()) ? w : null;
    }

    public List<java.util.Map<String, Object>> directory() {
        return jdbc.query("SELECT name, phone_num FROM maintenance_worker WHERE active = 1 ORDER BY name, username", (r, i) -> {
            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("name", r.getString("name")); row.put("phoneNum", r.getString("phone_num")); return row;
        });
    }

    public List<java.util.Map<String, Object>> all() {
        return jdbc.query("SELECT username, name, phone_num, active FROM maintenance_worker ORDER BY username", (r, i) -> {
            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("username", r.getString("username")); row.put("name", r.getString("name"));
            row.put("phoneNum", r.getString("phone_num")); row.put("active", r.getInt("active")); return row;
        });
    }

    public void save(MaintenanceWorker w, boolean create) {
        if (w.getUsername() == null || !w.getUsername().matches("[a-zA-Z0-9]{4,20}")) throw new IllegalArgumentException("账号须为 4～20 位字母或数字");
        if (w.getName() == null || w.getName().isBlank() || w.getName().length() > 50) throw new IllegalArgumentException("请填写姓名（最多50字）");
        if (w.getPhoneNum() == null || !w.getPhoneNum().matches("1[3-9][0-9]{9}")) throw new IllegalArgumentException("请输入正确的手机号");
        if (w.getActive() == null || (w.getActive() != 0 && w.getActive() != 1)) throw new IllegalArgumentException("账号状态不正确");
        MaintenanceWorker stored = find(w.getUsername());
        if (create && stored != null) throw new IllegalArgumentException("维修工账号已存在");
        if (!create && stored == null) throw new IllegalArgumentException("维修工不存在");
        String password = w.getPassword();
        if (create || (password != null && !password.isBlank())) {
            if (password == null || password.length() < 6 || password.length() > 32) throw new IllegalArgumentException("密码须为6～32位");
            password = PasswordUtil.encode(password);
        } else password = stored.getPassword();
        if (create) jdbc.update("INSERT INTO maintenance_worker (username,password,name,phone_num,active) VALUES (?,?,?,?,?)", w.getUsername(), password, w.getName(), w.getPhoneNum(), w.getActive());
        else jdbc.update("UPDATE maintenance_worker SET name=?,phone_num=?,password=?,active=? WHERE username=?", w.getName(), w.getPhoneNum(), password, w.getActive(), w.getUsername());
    }

    public boolean changePassword(String username, String oldHash, String newHash) {
        return jdbc.update("UPDATE maintenance_worker SET password=? WHERE username=? AND password=? AND active=1", newHash, username, oldHash) == 1;
    }
}
