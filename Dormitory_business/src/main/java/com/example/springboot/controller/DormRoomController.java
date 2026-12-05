package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.*;
import com.example.springboot.entity.DormRoom;
import com.example.springboot.service.DormRoomService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.*;

@RestController
@RequestMapping("/room")
public class DormRoomController {
    @Resource private com.example.springboot.service.HousingPolicy housingPolicy;
    @Resource private com.example.springboot.service.StudentService studentService;

    @GetMapping("/vacancies")
    public Result<?> vacancies(HttpSession session) {
        SessionAuth.requireRole(session, "stu");
        com.example.springboot.entity.Student a =
                studentService.getById(SessionAuth.username(session));
        List<Map<String, Object>> b = new ArrayList<>();
        for (DormRoom c :
                dormRoomService.list(
                        new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DormRoom>()
                                .orderByAsc("dormbuild_id", "floor_num", "dormroom_id"))) {
            List<Integer> d = housingPolicy.emptyBeds(c);
            if (d.isEmpty()) continue;
            String e = housingPolicy.buildingGender(c.getDormBuildId());
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("dormBuildId", c.getDormBuildId());
            f.put("dormRoomId", c.getDormRoomId());
            f.put("floorNum", c.getFloorNum());
            f.put("buildingType", e == null ? "未配置" : e + "宿舍");
            f.put("emptyBeds", d);
            f.put(
                    "eligible",
                    a != null
                            && e != null
                            && e.equals(a.getGender())
                            && !housingPolicy.occupants(c).contains(a.getUsername()));
            b.add(f);
        }
        return Result.success(b);
    }

    @Resource private DormRoomService dormRoomService;

    @PostMapping("/add")
    public Result<?> add(@RequestBody DormRoom dormRoom, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        SessionAuth.requireManagedBuild(session, dormRoom.getDormBuildId());
        int i = dormRoomService.addNewRoom(dormRoom);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody DormRoom dormRoom, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        DormRoom g = dormRoomService.getById(dormRoom.getDormRoomId());
        if (g == null) return Result.error("-1", "房间不存在");
        SessionAuth.requireManagedBuild(session, g.getDormBuildId());
        dormRoom.setDormBuildId(g.getDormBuildId());
        int i = dormRoomService.updateNewRoom(dormRoom);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    @DeleteMapping("/delete/{dormRoomId}")
    public Result<?> delete(@PathVariable Integer dormRoomId, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        DormRoom h = dormRoomService.getById(dormRoomId);
        if (h == null) return Result.error("-1", "房间不存在");
        SessionAuth.requireManagedBuild(session, h.getDormBuildId());
        int i = dormRoomService.deleteRoom(dormRoomId);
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
        Page j =
                SessionAuth.hasRole(session, "admin")
                        ? dormRoomService.find(pageNum, pageSize, search)
                        : dormRoomService.findByDormBuild(
                                pageNum, pageSize, search, SessionAuth.dormBuildId(session));
        if (j != null) {
            return Result.success(j);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    @GetMapping("/noFullRoom")
    public Result<?> noFullRoom() {
        int k = dormRoomService.notFullRoom();
        if (k >= 0) {
            return Result.success(k);
        } else {
            return Result.error("-1", "空宿舍查询失败");
        }
    }

    @DeleteMapping("/delete/{bedName}/{dormRoomId}/{calCurrentNum}")
    public Result<?> deleteBedInfo(
            @PathVariable String bedName,
            @PathVariable Integer dormRoomId,
            @PathVariable int calCurrentNum,
            HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        DormRoom l = dormRoomService.getById(dormRoomId);
        if (l == null) return Result.error("-1", "房间不存在");
        SessionAuth.requireManagedBuild(session, l.getDormBuildId());
        if (!java.util.Set.of("first_bed", "second_bed", "third_bed", "fourth_bed")
                .contains(bedName)) {
            return Result.error("400", "床位名称不合法");
        }
        int i = dormRoomService.deleteBedInfo(bedName, dormRoomId, l.getCurrentCapacity());
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "删除失败");
        }
    }

    @GetMapping("/judgeHadBed/{value}")
    public Result<?> judgeHadBed(@PathVariable String value, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        DormRoom m = dormRoomService.judgeHadBed(value);
        if (m == null) {
            return Result.success();
        } else {
            SessionAuth.requireManagedBuild(session, m.getDormBuildId());
            return Result.error("-1", "该学生已有宿舍");
        }
    }

    @GetMapping("/selectHaveRoomStuNum")
    public Result<?> selectHaveRoomStuNum() {
        Long n = dormRoomService.selectHaveRoomStuNum();
        if (n >= 0) {
            return Result.success(n);
        } else {
            return Result.error("-1", "查询首页住宿人数失败");
        }
    }

    @GetMapping("/getEachBuildingStuNum/{num}")
    public Result<?> getEachBuildingStuNum(@PathVariable int num) {
        ArrayList<Long> o = new ArrayList();
        for (int i = 1; i <= num; i++) {
            Long p = dormRoomService.getEachBuildingStuNum(i);
            o.add(p);
        }
        if (!o.isEmpty()) {
            return Result.success(o);
        } else {
            return Result.error("-1", "获取人数失败");
        }
    }

    @GetMapping("/getMyRoom/{name}")
    public Result<?> getMyRoom(@PathVariable String name, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager", "stu");
        if (SessionAuth.hasRole(session, "stu")) SessionAuth.requireSelfOrAdmin(session, name);
        DormRoom q = dormRoomService.judgeHadBed(name);
        if (q != null) {
            if (SessionAuth.hasRole(session, "dormManager")) {
                SessionAuth.requireManagedBuild(session, q.getDormBuildId());
            }
            return Result.success(
                    SessionAuth.hasRole(session, "stu") ? studentRoomSummary(q, name) : q);
        } else {
            return Result.error("-1", "不存在该生");
        }
    }

    @GetMapping("/checkRoomState/{dormRoomId}")
    public Result<?> checkRoomState(@PathVariable Integer dormRoomId, HttpSession session) {
        requireManagedRoom(dormRoomId, session);
        DormRoom r = dormRoomService.checkRoomState(dormRoomId);
        if (r != null) {
            return Result.success();
        } else {
            return Result.error("-1", "该房间人满了");
        }
    }

    @GetMapping("/checkBedState/{dormRoomId}/{bedNum}")
    public Result<?> checkBedState(
            @PathVariable Integer dormRoomId, @PathVariable int bedNum, HttpSession session) {
        requireManagedRoom(dormRoomId, session);
        requireBedNumber(bedNum);
        DormRoom s = dormRoomService.checkBedState(dormRoomId, bedNum);
        if (s != null) {
            return Result.success();
        } else {
            return Result.error("-1", "该床位已有人");
        }
    }

    @GetMapping("/checkRoomExist/{dormRoomId}")
    public Result<?> checkRoomExist(@PathVariable Integer dormRoomId, HttpSession session) {
        requireManagedRoom(dormRoomId, session);
        return Result.success();
    }

    @GetMapping("/availability/{dormRoomId}")
    public Result<?> roomAvailability(@PathVariable Integer dormRoomId, HttpSession session) {
        SessionAuth.requireRole(session, "stu");
        DormRoom t = dormRoomService.getById(dormRoomId);
        if (t == null) return Result.error("-1", "不存在该房间");
        housingPolicy.requireEligible(SessionAuth.username(session), t);
        return !housingPolicy.emptyBeds(t).isEmpty()
                ? Result.success()
                : Result.error("-1", "该房间人满了");
    }

    @GetMapping("/availability/{dormRoomId}/{bedNum}")
    public Result<?> bedAvailability(
            @PathVariable Integer dormRoomId, @PathVariable int bedNum, HttpSession session) {
        SessionAuth.requireRole(session, "stu");
        requireBedNumber(bedNum);
        DormRoom u = dormRoomService.getById(dormRoomId);
        if (u == null) return Result.error("-1", "不存在该房间");
        housingPolicy.requireEligible(SessionAuth.username(session), u);
        return housingPolicy.emptyBeds(u).contains(bedNum)
                ? Result.success()
                : Result.error("-1", "该床位已有人");
    }

    private DormRoom requireManagedRoom(Integer dormRoomId, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        DormRoom v = dormRoomService.getById(dormRoomId);
        if (v == null) throw new IllegalArgumentException("不存在该房间");
        SessionAuth.requireManagedBuild(session, v.getDormBuildId());
        return v;
    }

    private void requireBedNumber(int bedNum) {
        if (bedNum < 1 || bedNum > 4) throw new IllegalArgumentException("床位号不合法");
    }

    private Map<String, Object> studentRoomSummary(DormRoom room, String username) {
        Map<String, Object> w = new LinkedHashMap<>();
        w.put("dormRoomId", room.getDormRoomId());
        w.put("dormBuildId", room.getDormBuildId());
        w.put("floorNum", room.getFloorNum());
        w.put("maxCapacity", room.getMaxCapacity());
        w.put("currentCapacity", room.getCurrentCapacity());
        List<String> x =
                List.of(
                        room.getFirstBed() == null ? "" : room.getFirstBed(),
                        room.getSecondBed() == null ? "" : room.getSecondBed(),
                        room.getThirdBed() == null ? "" : room.getThirdBed(),
                        room.getFourthBed() == null ? "" : room.getFourthBed());
        List<Map<String, Object>> y = new ArrayList<>();
        for (int z = 0; z < x.size(); z++) {
            String aa = x.get(z);
            Map<String, Object> ab = new LinkedHashMap<>();
            ab.put("bedNumber", z + 1);
            ab.put("occupied", !aa.isEmpty());
            ab.put("mine", username.equals(aa));
            y.add(ab);
            if (username.equals(aa)) w.put("ownBedNumber", z + 1);
        }
        w.put("beds", y);
        return w;
    }
}
