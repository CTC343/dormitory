package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.*;
import com.example.springboot.service.ForumCommentService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@Service
public class ForumCommentServiceImpl extends ServiceImpl<ForumCommentMapper, ForumComment>
        implements ForumCommentService {
    @Resource private ForumCommentMapper forumCommentMapper;
    @Resource private ForumPostMapper forumPostMapper;

    @Override
    public int addComment(ForumComment a, HttpSession b) {
        if (a == null
                || a.getPostId() == null
                || a.getContent() == null
                || a.getContent().trim().isEmpty()) {
            return 0;
        }
        ForumPost c = forumPostMapper.selectById(a.getPostId());
        if (c == null || c.getDeleted() == null || c.getDeleted() != 0) {
            return 0;
        }
        a.setId(null);
        a.setAuthorUsername(ForumSessionHelper.username(b));
        a.setAuthorName(ForumSessionHelper.name(b));
        a.setCreateTime(ForumSessionHelper.now());
        a.setDeleted(0);
        return forumCommentMapper.insert(a);
    }

    @Override
    public int updateComment(ForumComment d, HttpSession e) {
        if (d == null
                || d.getId() == null
                || d.getContent() == null
                || d.getContent().trim().isEmpty()) {
            return 0;
        }
        ForumComment f = forumCommentMapper.selectById(d.getId());
        if (f == null || f.getDeleted() == null || f.getDeleted() != 0) {
            return 0;
        }
        if (!ForumSessionHelper.username(e).equals(f.getAuthorUsername())) {
            return 0;
        }
        f.setContent(d.getContent());
        return forumCommentMapper.updateById(f);
    }

    @Override
    public int deleteComment(Integer id, HttpSession g) {
        ForumComment h = forumCommentMapper.selectById(id);
        if (h == null || h.getDeleted() == null || h.getDeleted() != 0) {
            return 0;
        }
        boolean i = ForumSessionHelper.username(g).equals(h.getAuthorUsername());
        if (!i && !ForumSessionHelper.isManager(g)) {
            return 0;
        }
        h.setDeleted(1);
        return forumCommentMapper.updateById(h);
    }
}
