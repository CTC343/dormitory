package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.*;
import com.example.springboot.entity.*;
import com.example.springboot.service.*;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.Objects;

@RestController
@RequestMapping("/visitor")
public class VisitorController {
    @Resource private VisitorService visitorService;
    @Resource private DormRoomService dormRoomService;

    @PostMapping("/add")
    public Result<?> add(@RequestBody Visitor visitor, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        applyVisitorScope(visitor, session, null);
        int i = visitorService.addNewVisitor(visitor);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Visitor visitor, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        Visitor a = visitorService.getById(visitor.getId());
        if (a == null) return Result.error("-1", "访客记录不存在");
        SessionAuth.requireManagedBuild(session, a.getDormBuildId());
        applyVisitorScope(visitor, session, a);
        int i = visitorService.updateNewVisitor(visitor);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Integer id, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        Visitor b = visitorService.getById(id);
        if (b == null) return Result.error("-1", "访客记录不存在");
        SessionAuth.requireManagedBuild(session, b.getDormBuildId());
        int i = visitorService.deleteVisitor(id);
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
            @RequestParam(defaultValue = "") String search,
            HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        Page c =
                SessionAuth.hasRole(session, "admin")
                        ? visitorService.find(pageNum, pageSize, search)
                        : visitorService.findByDormBuild(
                                pageNum, pageSize, search, SessionAuth.dormBuildId(session));
        if (c != null) {
            return Result.success(c);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    private void applyVisitorScope(Visitor visitor, HttpSession session, Visitor stored) {
        Integer d =
                visitor.getDormRoomId() != null
                        ? visitor.getDormRoomId()
                        : stored == null ? null : stored.getDormRoomId();
        if (d == null) throw new IllegalArgumentException("请选择被访宿舍");
        DormRoom e = dormRoomService.getById(d);
        if (e == null) throw new IllegalArgumentException("被访宿舍不存在");
        if (visitor.getDormBuildId() != null
                && !Objects.equals(visitor.getDormBuildId(), e.getDormBuildId())) {
            throw new IllegalArgumentException("楼栋号与房间不匹配");
        }
        SessionAuth.requireManagedBuild(session, e.getDormBuildId());
        visitor.setDormBuildId(e.getDormBuildId());
        visitor.setDormRoomId(d);
        visitor.setRegistrar(
                stored == null || stored.getRegistrar() == null
                        ? SessionAuth.username(session)
                        : stored.getRegistrar());
    }
}
