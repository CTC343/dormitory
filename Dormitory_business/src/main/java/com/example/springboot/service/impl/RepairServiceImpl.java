package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Repair;
import com.example.springboot.mapper.RepairMapper;
import com.example.springboot.service.RepairService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import javax.annotation.Resource;

@Service
public class RepairServiceImpl extends ServiceImpl<RepairMapper, Repair> implements RepairService {
    @Resource private RepairMapper repairMapper;

    @Override
    public int addNewOrder(Repair a) {
        int b = repairMapper.insert(a);
        return b;
    }

    @Override
    public Page find(Integer c, Integer d, String e) {
        Page f = new Page<>(c, d);
        QueryWrapper<Repair> qw = new QueryWrapper<>();
        qw.like("title", e);
        Page g = repairMapper.selectPage(f, qw);
        return g;
    }

    @Override
    public Page findByDormBuild(Integer h, Integer j, String k, Integer l) {
        Page m = new Page<>(h, j);
        QueryWrapper<Repair> qw = new QueryWrapper<>();
        qw.like("title", k).eq("dormbuild_id", l);
        return repairMapper.selectPage(m, qw);
    }

    @Override
    public Page individualFind(Integer n, Integer o, String p, String q) {
        Page r = new Page<>(n, o);
        QueryWrapper<Repair> qw = new QueryWrapper<>();
        qw.like("title", p);
        qw.eq("repairer", q);
        Page s = repairMapper.selectPage(r, qw);
        return s;
    }

    @Override
    public int updateNewOrder(Repair t) {
        int i = repairMapper.updateById(t);
        Assert.notNull(i, "保修单为空");
        return i;
    }

    @Override
    public int deleteOrder(Integer id) {
        int i = repairMapper.deleteById(id);
        Assert.notNull(i, "保修单为空");
        return i;
    }

    @Override
    public int showOrderNum() {
        QueryWrapper<Repair> qw = new QueryWrapper<>();
        int u = Math.toIntExact(repairMapper.selectCount(qw));
        return u;
    }

    @Override
    public int showOrderNumByDormBuild(Integer v) {
        QueryWrapper<Repair> qw = new QueryWrapper<>();
        qw.eq("dormbuild_id", v);
        return Math.toIntExact(repairMapper.selectCount(qw));
    }
}
