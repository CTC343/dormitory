package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Notice;
import java.util.List;

public interface NoticeService extends IService<Notice> {
    int addNewNotice(Notice a);

    Page find(Integer b, Integer c, String d);

    int updateNewNotice(Notice e);

    int deleteNotice(Integer id);

    List<?> homePageNotice();
}
