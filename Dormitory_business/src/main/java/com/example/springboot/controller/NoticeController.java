package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.*;
import com.example.springboot.entity.Notice;
import com.example.springboot.service.NoticeService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {
    @Resource NoticeService noticeService;

    @PostMapping("/add")
    public Result<?> add(@RequestBody Notice notice, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        int i = noticeService.addNewNotice(notice);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Notice notice, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        int i = noticeService.updateNewNotice(notice);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Integer id, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        int i = noticeService.deleteNotice(id);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "删除失败");
        }
    }

    @GetMapping("/find")
    public Result<?> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "") String search) {
        Page a = noticeService.find(pageNum, pageSize, search);
        if (a != null) {
            return Result.success(a);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    @GetMapping("/homePageNotice")
    public Result<?> homePageNotice() {
        List<?> b = noticeService.homePageNotice();
        if (b != null) {
            return Result.success(b);
        } else {
            return Result.error("-1", "首页公告查询失败");
        }
    }
}
