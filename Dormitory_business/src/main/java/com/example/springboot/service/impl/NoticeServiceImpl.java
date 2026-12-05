package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Notice;
import com.example.springboot.mapper.NoticeMapper;
import com.example.springboot.service.NoticeService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import javax.annotation.Resource;
import java.util.List;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
    @Resource private NoticeMapper noticeMapper;

    @Override
    public int addNewNotice(Notice a) {
        int b = noticeMapper.insert(a);
        return b;
    }

    @Override
    public Page find(Integer c, Integer d, String e) {
        Page f = new Page<>(c, d);
        QueryWrapper<Notice> qw = new QueryWrapper<>();
        qw.like("title", e);
        Page g = noticeMapper.selectPage(f, qw);
        return g;
    }

    @Override
    public int updateNewNotice(Notice h) {
        int i = noticeMapper.updateById(h);
        return i;
    }

    @Override
    public int deleteNotice(Integer id) {
        int i = noticeMapper.deleteById(id);
        return i;
    }

    @Override
    public List<?> homePageNotice() {
        QueryWrapper<Notice> qw = new QueryWrapper<>();
        qw.orderByDesc("release_time");
        List<Notice> j = noticeMapper.selectList(qw);
        return j;
    }
}
