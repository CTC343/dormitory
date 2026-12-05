package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Admin;

public interface AdminService extends IService<Admin> {
    Admin adminLogin(String a, String b);

    int updateAdmin(Admin c);
}
