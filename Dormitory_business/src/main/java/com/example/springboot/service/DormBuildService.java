package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.DormBuild;
import java.util.List;

public interface DormBuildService extends IService<DormBuild> {
    int addNewBuilding(DormBuild a);

    Page find(Integer b, Integer c, String d);

    int updateNewBuilding(DormBuild e);

    int deleteBuilding(Integer id);

    List<DormBuild> getBuildingId();
}
