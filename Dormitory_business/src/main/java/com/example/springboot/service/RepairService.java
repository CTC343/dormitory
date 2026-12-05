package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Repair;

public interface RepairService extends IService<Repair> {
    public int showOrderNum();

    int addNewOrder(Repair a);

    Page find(Integer b, Integer c, String d);

    Page findByDormBuild(Integer e, Integer f, String g, Integer h);

    Page individualFind(Integer i, Integer j, String k, String l);

    int updateNewOrder(Repair m);

    int deleteOrder(Integer id);

    int showOrderNumByDormBuild(Integer n);
}
