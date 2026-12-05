package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Visitor;
import com.example.springboot.mapper.VisitorMapper;
import com.example.springboot.service.VisitorService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class VisitorServiceImpl extends ServiceImpl<VisitorMapper, Visitor>
        implements VisitorService {
    @Resource private VisitorMapper visitorMapper;

    @Override
    public int addNewVisitor(Visitor a) {
        int b = visitorMapper.insert(a);
        return b;
    }

    @Override
    public Page find(Integer c, Integer d, String e) {
        Page f = new Page<>(c, d);
        QueryWrapper<Visitor> qw = new QueryWrapper<>();
        qw.like("name", e);
        Page g = visitorMapper.selectPage(f, qw);
        return g;
    }

    @Override
    public Page findByDormBuild(Integer h, Integer j, String k, Integer l) {
        Page m = new Page<>(h, j);
        QueryWrapper<Visitor> qw = new QueryWrapper<>();
        qw.like("name", k).eq("dormbuild_id", l);
        return visitorMapper.selectPage(m, qw);
    }

    @Override
    public int updateNewVisitor(Visitor n) {
        int i = visitorMapper.updateById(n);
        return i;
    }

    @Override
    public int deleteVisitor(Integer id) {
        int i = visitorMapper.deleteById(id);
        return i;
    }
}
