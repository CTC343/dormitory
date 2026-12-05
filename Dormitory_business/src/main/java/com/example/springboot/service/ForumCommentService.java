package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.ForumComment;
import javax.servlet.http.HttpSession;

public interface ForumCommentService extends IService<ForumComment> {
    int addComment(ForumComment a, HttpSession b);

    int updateComment(ForumComment c, HttpSession d);

    int deleteComment(Integer id, HttpSession e);
}
