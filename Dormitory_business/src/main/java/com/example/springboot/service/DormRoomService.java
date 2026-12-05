package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.*;

public interface DormRoomService extends IService<DormRoom> {
    public int notFullRoom();

    int addNewRoom(DormRoom a);

    Page find(Integer b, Integer c, String d);

    Page findByDormBuild(Integer e, Integer f, String g, Integer h);

    int updateNewRoom(DormRoom i);

    int deleteRoom(Integer j);

    int deleteBedInfo(String k, Integer l, int m);

    DormRoom judgeHadBed(String n);

    Long selectHaveRoomStuNum();

    Long getEachBuildingStuNum(int o);

    int adjustRoomUpdate(AdjustRoom p);

    DormRoom checkRoomState(Integer q);

    DormRoom checkRoomExist(Integer r);

    DormRoom checkBedState(Integer s, int t);
}
