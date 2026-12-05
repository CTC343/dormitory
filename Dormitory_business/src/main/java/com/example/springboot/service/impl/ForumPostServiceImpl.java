package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.*;
import com.example.springboot.service.ForumPostService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.*;

@Service
public class ForumPostServiceImpl extends ServiceImpl<ForumPostMapper, ForumPost>
        implements ForumPostService {
    private static final List<String> CATEGORIES = Arrays.asList("失物", "招领", "分享", "求助");
    @Resource private ForumPostMapper forumPostMapper;
    @Resource private ForumCommentMapper forumCommentMapper;

    @Override
    public Page find(Integer a, Integer b, String c, String d) {
        Page<ForumPost> e = new Page<>(a, b);
        QueryWrapper<ForumPost> qw = new QueryWrapper<>();
        qw.eq("deleted", 0);
        if (d != null && !d.isEmpty()) {
            qw.eq("category", d);
        }
        if (c != null && !c.isEmpty()) {
            qw.and(f -> f.like("title", c).or().like("content", c));
        }
        qw.orderByDesc("create_time");
        return forumPostMapper.selectPage(e, qw);
    }

    @Override
    public Map<String, Object> detail(Integer id) {
        Map<String, Object> g = new HashMap<>();
        ForumPost h = forumPostMapper.selectById(id);
        if (h == null || h.getDeleted() == null || h.getDeleted() != 0) {
            return null;
        }
        QueryWrapper<ForumComment> qw = new QueryWrapper<>();
        qw.eq("post_id", id).eq("deleted", 0).orderByAsc("create_time");
        g.put("post", h);
        g.put("comments", forumCommentMapper.selectList(qw));
        return g;
    }

    @Override
    public int addPost(ForumPost i, HttpSession j) {
        if (!"stu".equals(ForumSessionHelper.identity(j)) || !validPost(i)) {
            return 0;
        }
        String k = ForumSessionHelper.now();
        i.setId(null);
        i.setAuthorUsername(ForumSessionHelper.username(j));
        i.setAuthorName(ForumSessionHelper.name(j));
        i.setCreateTime(k);
        i.setUpdateTime(k);
        i.setDeleted(0);
        return forumPostMapper.insert(i);
    }

    @Override
    public int updatePost(ForumPost l, HttpSession m) {
        if (l.getId() == null || !validPost(l)) {
            return 0;
        }
        ForumPost n = forumPostMapper.selectById(l.getId());
        if (n == null || n.getDeleted() == null || n.getDeleted() != 0) {
            return 0;
        }
        if (!ForumSessionHelper.username(m).equals(n.getAuthorUsername())) {
            return 0;
        }
        n.setTitle(l.getTitle());
        n.setContent(l.getContent());
        n.setCategory(l.getCategory());
        n.setImage(l.getImage());
        n.setUpdateTime(ForumSessionHelper.now());
        return forumPostMapper.updateById(n);
    }

    @Override
    public int deletePost(Integer id, HttpSession o) {
        ForumPost p = forumPostMapper.selectById(id);
        if (p == null || p.getDeleted() == null || p.getDeleted() != 0) {
            return 0;
        }
        boolean q = ForumSessionHelper.username(o).equals(p.getAuthorUsername());
        if (!q && !ForumSessionHelper.isManager(o)) {
            return 0;
        }
        p.setDeleted(1);
        p.setUpdateTime(ForumSessionHelper.now());
        int r = forumPostMapper.updateById(p);
        if (r == 1) {
            ForumComment s = new ForumComment();
            s.setDeleted(1);
            UpdateWrapper<ForumComment> t = new UpdateWrapper<>();
            t.eq("post_id", id).eq("deleted", 0);
            forumCommentMapper.update(s, t);
        }
        return r;
    }

    private boolean validPost(ForumPost u) {
        return u != null
                && u.getTitle() != null
                && !u.getTitle().trim().isEmpty()
                && u.getContent() != null
                && !u.getContent().trim().isEmpty()
                && CATEGORIES.contains(u.getCategory())
                && validImage(u.getImage());
    }

    private boolean validImage(String v) {
        return v == null
                || v.isEmpty()
                || (!v.contains("..") && !v.contains("/") && !v.contains("\\"));
    }
}
