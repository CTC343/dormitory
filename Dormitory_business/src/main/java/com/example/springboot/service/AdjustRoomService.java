package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.AdjustRoom;

public interface AdjustRoomService extends IService<AdjustRoom> {
    Page find(Integer a, Integer b, String c);

    Page findByDormBuild(Integer d, Integer e, String f, Integer g);

    int deleteAdjustment(Integer id);

    int updateApply(AdjustRoom h);

    int addApply(AdjustRoom i);
}
