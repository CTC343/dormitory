package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.ForumPost;
import javax.servlet.http.HttpSession;
import java.util.Map;

public interface ForumPostService extends IService<ForumPost> {
    Page find(Integer a, Integer b, String c, String d);

    Map<String, Object> detail(Integer id);

    int addPost(ForumPost e, HttpSession f);

    int updatePost(ForumPost g, HttpSession h);

    int deletePost(Integer id, HttpSession i);
}
