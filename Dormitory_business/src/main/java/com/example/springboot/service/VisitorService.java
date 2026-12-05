package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Visitor;

public interface VisitorService extends IService<Visitor> {
    int addNewVisitor(Visitor a);

    Page find(Integer b, Integer c, String d);

    Page findByDormBuild(Integer e, Integer f, String g, Integer h);

    int updateNewVisitor(Visitor i);

    int deleteVisitor(Integer id);
}
