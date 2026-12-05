package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.common.PasswordUtil;
import com.example.springboot.entity.DormManager;
import com.example.springboot.mapper.DormManagerMapper;
import com.example.springboot.service.DormManagerService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class DormManagerServiceImpl extends ServiceImpl<DormManagerMapper, DormManager>
        implements DormManagerService {
    @Resource private DormManagerMapper dormManagerMapper;

    @Override
    public DormManager dormManagerLogin(String a, String b) {
        DormManager c = dormManagerMapper.selectById(a);
        if (c == null || !PasswordUtil.matches(b, c.getPassword())) {
            return null;
        }
        if (PasswordUtil.needsUpgrade(c.getPassword())) {
            c.setPassword(PasswordUtil.encode(b));
            dormManagerMapper.updateById(c);
        }
        return c;
    }

    @Override
    public int addNewDormManager(DormManager d) {
        d.setPassword(PasswordUtil.encode(d.getPassword()));
        int e = dormManagerMapper.insert(d);
        return e;
    }

    @Override
    public Page find(Integer f, Integer g, String h) {
        Page j = new Page<>(f, g);
        QueryWrapper<DormManager> qw = new QueryWrapper<>();
        qw.like("name", h);
        Page k = dormManagerMapper.selectPage(j, qw);
        return k;
    }

    @Override
    public int updateNewDormManager(DormManager l) {
        DormManager m = dormManagerMapper.selectById(l.getUsername());
        if (m == null) {
            return 0;
        }
        if (l.getPassword() == null || l.getPassword().isBlank()) {
            l.setPassword(m.getPassword());
        } else if (!PasswordUtil.isBcrypt(l.getPassword())) {
            l.setPassword(PasswordUtil.encode(l.getPassword()));
        }
        int i = dormManagerMapper.updateById(l);
        return i;
    }

    @Override
    public int deleteDormManager(String n) {
        int i = dormManagerMapper.deleteById(n);
        return i;
    }
}
