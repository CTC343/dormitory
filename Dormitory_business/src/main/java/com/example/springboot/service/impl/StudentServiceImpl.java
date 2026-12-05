package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.common.PasswordUtil;
import com.example.springboot.entity.Student;
import com.example.springboot.mapper.StudentMapper;
import com.example.springboot.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student>
        implements StudentService {
    @Resource private StudentMapper studentMapper;

    @Override
    public Student stuLogin(String a, String b) {
        Student c = studentMapper.selectById(a);
        if (c == null || !PasswordUtil.matches(b, c.getPassword())) {
            return null;
        }
        if (PasswordUtil.needsUpgrade(c.getPassword())) {
            c.setPassword(PasswordUtil.encode(b));
            studentMapper.updateById(c);
        }
        return c;
    }

    @Override
    public int addNewStudent(Student d) {
        if (studentMapper.selectById(d.getUsername()) != null) {
            throw new IllegalArgumentException("学号已存在，请勿重复添加");
        }
        d.setPassword(PasswordUtil.encode(d.getPassword()));
        try {
            return studentMapper.insert(d);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("学号已存在，请勿重复添加", e);
        }
    }

    @Override
    public Page find(Integer f, Integer g, String h) {
        Page j = new Page<>(f, g);
        QueryWrapper<Student> qw = new QueryWrapper<>();
        qw.like("name", h);
        Page k = studentMapper.selectPage(j, qw);
        return k;
    }

    @Override
    public Page findByDormBuild(Integer l, Integer m, String n, Integer o) {
        Page p = new Page<>(l, m);
        QueryWrapper<Student> qw = new QueryWrapper<>();
        String q = String.valueOf(o);
        String r =
                "SELECT first_bed FROM dorm_room WHERE dormbuild_id = "
                        + q
                        + " AND first_bed IS NOT NULL"
                        + " UNION SELECT second_bed FROM dorm_room WHERE dormbuild_id = "
                        + q
                        + " AND second_bed IS NOT NULL"
                        + " UNION SELECT third_bed FROM dorm_room WHERE dormbuild_id = "
                        + q
                        + " AND third_bed IS NOT NULL"
                        + " UNION SELECT fourth_bed FROM dorm_room WHERE dormbuild_id = "
                        + q
                        + " AND fourth_bed IS NOT NULL";
        qw.like("name", n).inSql("username", r);
        return studentMapper.selectPage(p, qw);
    }

    @Override
    public int updateNewStudent(Student s) {
        Student t = studentMapper.selectById(s.getUsername());
        if (t == null) {
            return 0;
        }
        if (s.getPassword() == null || s.getPassword().isBlank()) {
            s.setPassword(t.getPassword());
        } else if (!PasswordUtil.isBcrypt(s.getPassword())) {
            s.setPassword(PasswordUtil.encode(s.getPassword()));
        }
        int i = studentMapper.updateById(s);
        return i;
    }

    @Override
    public int deleteStudent(String u) {
        int i = studentMapper.deleteById(u);
        return i;
    }

    @Override
    public int stuNum() {
        QueryWrapper<Student> qw = new QueryWrapper<>();
        qw.isNotNull("username");
        int v = Math.toIntExact(studentMapper.selectCount(qw));
        return v;
    }

    @Override
    public Student stuInfo(String w) {
        QueryWrapper<Student> qw = new QueryWrapper<>();
        qw.eq("username", w);
        Student x = studentMapper.selectOne(qw);
        return x;
    }
}
