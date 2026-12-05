package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.common.PasswordUtil;
import com.example.springboot.entity.Admin;
import com.example.springboot.mapper.AdminMapper;
import com.example.springboot.service.AdminService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {
    @Resource private AdminMapper adminMapper;

    @Override
    public Admin adminLogin(String a, String b) {
        Admin c = adminMapper.selectById(a);
        if (c == null || !PasswordUtil.matches(b, c.getPassword())) {
            return null;
        }
        if (PasswordUtil.needsUpgrade(c.getPassword())) {
            c.setPassword(PasswordUtil.encode(b));
            adminMapper.updateById(c);
        }
        return c;
    }

    @Override
    public int updateAdmin(Admin d) {
        Admin e = adminMapper.selectById(d.getUsername());
        if (e == null) {
            return 0;
        }
        if (d.getPassword() == null || d.getPassword().isBlank()) {
            d.setPassword(e.getPassword());
        } else if (!PasswordUtil.isBcrypt(d.getPassword())) {
            d.setPassword(PasswordUtil.encode(d.getPassword()));
        }
        int i = adminMapper.updateById(d);
        return i;
    }
}
