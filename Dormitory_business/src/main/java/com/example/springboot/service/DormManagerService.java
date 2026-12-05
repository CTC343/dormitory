package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.DormManager;

public interface DormManagerService extends IService<DormManager> {
    DormManager dormManagerLogin(String a, String b);

    int addNewDormManager(DormManager c);

    Page find(Integer d, Integer e, String f);

    int updateNewDormManager(DormManager g);

    int deleteDormManager(String h);
}
