package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.*;
import com.example.springboot.entity.*;
import com.example.springboot.service.*;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/adjustRoom")
public class AdjustRoomController {
    @Resource private com.example.springboot.service.HousingPolicy housingPolicy;
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    @Resource private AdjustRoomService adjustRoomService;
    @Resource private DormRoomService dormRoomService;

    @PostMapping("/add")
    public Result<?> add(@RequestBody AdjustRoom adjustRoom, HttpSession session) {
        SessionAuth.requireRole(session, "stu");
        Student a = (Student) session.getAttribute("User");
        adjustRoom.setId(null);
        adjustRoom.setUsername(a.getUsername());
        adjustRoom.setName(a.getName());
        DormRoom b = dormRoomService.judgeHadBed(adjustRoom.getUsername());
        if (b == null) return Result.error("-1", "当前学生尚未分配宿舍");
        adjustRoom.setCurrentRoomId(b.getDormRoomId());
        adjustRoom.setCurrentBedId(findBedNumber(b, a.getUsername()));
        if (b.getDormRoomId().equals(adjustRoom.getTowardsRoomId())) {
            return Result.error("-1", "目标房间不能与当前房间相同");
        }
        DormRoom c = dormRoomService.getById(adjustRoom.getTowardsRoomId());
        if (c == null) {
            return Result.error("-1", "目标房间不存在");
        }
        housingPolicy.requireEligible(a.getUsername(), c);
        if (!housingPolicy.emptyBeds(c).contains(adjustRoom.getTowardsBedId())) {
            return Result.error("-1", "目标床位不存在或已被占用");
        }
        adjustRoom.setState("未处理");
        adjustRoom.setApplyTime(LocalDateTime.now().format(TIME_FORMATTER));
        adjustRoom.setFinishTime(null);
        int d = adjustRoomService.addApply(adjustRoom);
        if (d == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    @PutMapping("/update/{state}")
    public Result<?> update(
            @RequestBody AdjustRoom adjustRoom, @PathVariable Boolean state, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        AdjustRoom f = adjustRoomService.getById(adjustRoom.getId());
        if (f == null) return Result.error("-1", "调宿申请不存在");
        if (!"未处理".equals(f.getState())) return Result.error("-1", "该申请已处理");
        requireRoomAccess(f.getCurrentRoomId(), session);
        requireRoomAccess(f.getTowardsRoomId(), session);
        adjustRoom.setUsername(f.getUsername());
        adjustRoom.setCurrentRoomId(f.getCurrentRoomId());
        adjustRoom.setCurrentBedId(f.getCurrentBedId());
        adjustRoom.setTowardsRoomId(f.getTowardsRoomId());
        adjustRoom.setTowardsBedId(f.getTowardsBedId());
        adjustRoom.setName(f.getName());
        adjustRoom.setApplyTime(f.getApplyTime());
        adjustRoom.setState(state ? "通过" : "驳回");
        adjustRoom.setFinishTime(LocalDateTime.now().format(TIME_FORMATTER));
        if (state) {
            int i;
            try {
                i = dormRoomService.adjustRoomUpdate(adjustRoom);
            } catch (IllegalArgumentException | IllegalStateException e) {
                return Result.error("-1", e.getMessage());
            }
            if (i != 1) {
                return Result.error("-1", "重复操作");
            }
        }
        int i = adjustRoomService.updateApply(adjustRoom);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Integer id, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        AdjustRoom g = adjustRoomService.getById(id);
        if (g == null) return Result.error("-1", "调宿申请不存在");
        requireRoomAccess(g.getCurrentRoomId(), session);
        int i = adjustRoomService.deleteAdjustment(id);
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
        Page h =
                SessionAuth.hasRole(session, "admin")
                        ? adjustRoomService.find(pageNum, pageSize, search)
                        : adjustRoomService.findByDormBuild(
                                pageNum, pageSize, search, SessionAuth.dormBuildId(session));
        if (h != null) {
            return Result.success(h);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    private void requireRoomAccess(Integer roomId, HttpSession session) {
        DormRoom j = dormRoomService.getById(roomId);
        if (j == null) throw new IllegalArgumentException("房间不存在");
        SessionAuth.requireManagedBuild(session, j.getDormBuildId());
    }

    private int findBedNumber(DormRoom room, String username) {
        if (username.equals(room.getFirstBed())) return 1;
        if (username.equals(room.getSecondBed())) return 2;
        if (username.equals(room.getThirdBed())) return 3;
        if (username.equals(room.getFourthBed())) return 4;
        throw new IllegalStateException("当前床位信息异常");
    }

    private boolean isValidAndEmptyBed(DormRoom room, int bedNumber) {
        switch (bedNumber) {
            case 1:
                return room.getFirstBed() == null;
            case 2:
                return room.getSecondBed() == null;
            case 3:
                return room.getThirdBed() == null;
            case 4:
                return room.getFourthBed() == null;
            default:
                return false;
        }
    }
}
