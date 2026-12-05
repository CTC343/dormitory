package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.*;
import com.example.springboot.entity.DormBuild;
import com.example.springboot.service.*;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/building")
public class DormBuildController {
    @Resource private com.example.springboot.service.HousingPolicy housingPolicy;
    @Resource private DormBuildService dormBuildService;
    @Resource private DormRoomService dormRoomService;

    @PostMapping("/add")
    public Result<?> add(@RequestBody DormBuild dormBuild, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        housingPolicy.validateBuilding(dormBuild);
        int i = dormBuildService.addNewBuilding(dormBuild);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody DormBuild dormBuild, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        DormBuild a = dormBuildService.getById(dormBuild.getId());
        if (a == null) return Result.error("-1", "楼宇不存在");
        dormBuild.setDormBuildId(a.getDormBuildId());
        housingPolicy.validateBuilding(dormBuild);
        int i = dormBuildService.updateNewBuilding(dormBuild);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    @DeleteMapping("/delete/{dormBuildId}")
    public Result<?> delete(@PathVariable Integer dormBuildId, HttpSession session) {
        SessionAuth.requireRole(session, "admin");
        int i = dormBuildService.deleteBuilding(dormBuildId);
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
        Page b = dormBuildService.find(pageNum, pageSize, search);
        if (b != null) {
            return Result.success(b);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    @GetMapping("/getBuildingName")
    public Result<?> getBuildingName() {
        List<DormBuild> c = dormBuildService.getBuildingId();
        List<Integer> d =
                c.stream()
                        .map(dormBuildId -> dormBuildId.getDormBuildId())
                        .collect(Collectors.toList());
        return !d.isEmpty() ? Result.success(d) : Result.error("-1", "查询失败");
    }

    @GetMapping("/occupancy")
    public Result<?> occupancy() {
        List<Map<String, Object>> e =
                dormBuildService.getBuildingId().stream()
                        .map(
                                building -> {
                                    Map<String, Object> f = new LinkedHashMap<>();
                                    f.put("dormBuildId", building.getDormBuildId());
                                    f.put(
                                            "dormBuildName",
                                            building.getDormBuildName() == null
                                                    ? building.getDormBuildId() + "号楼"
                                                    : building.getDormBuildName());
                                    f.put(
                                            "studentCount",
                                            dormRoomService.getEachBuildingStuNum(
                                                    building.getDormBuildId()));
                                    return f;
                                })
                        .collect(Collectors.toList());
        return Result.success(e);
    }
}
