package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Student;

public interface StudentService extends IService<Student> {
    Student stuLogin(String a, String b);

    int addNewStudent(Student c);

    Page find(Integer d, Integer e, String f);

    Page findByDormBuild(Integer g, Integer h, String i, Integer j);

    int updateNewStudent(Student k);

    int deleteStudent(String l);

    int stuNum();

    Student stuInfo(String m);
}
