package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.common.SessionAuth;
import com.example.springboot.entity.Repair;
import com.example.springboot.entity.DormRoom;
import com.example.springboot.service.DormRoomService;
import com.example.springboot.service.RepairService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/repair")
public class RepairController {
    @Resource private com.example.springboot.service.RepairPhotoService photos;
    @Resource private com.example.springboot.service.DormBuildService buildings;
    @Resource private com.example.springboot.service.MaintenanceWorkerService workers;

    private void requireWorker(HttpSession session) {
        SessionAuth.requireRole(session, "worker");
        com.example.springboot.entity.MaintenanceWorker worker = workers.find(SessionAuth.username(session));
        if (worker == null || !Integer.valueOf(1).equals(worker.getActive())) throw new SecurityException("维修工账号已停用");
    }

    private boolean completed(String state) {
        return java.util.Set.of("完成", "已完成", "已受理").contains(state == null ? "" : state);
    }

    @PostMapping("/photos")
    public Result<?> uploadPhoto(@RequestParam("file") org.springframework.web.multipart.MultipartFile file,
                                 @RequestParam String purpose, HttpSession session) throws java.io.IOException {
        if ("AFTER".equals(purpose)) requireWorker(session);
        return Result.success(photos.upload(file, purpose, session));
    }

    @GetMapping(value = "/photos/{filename}")
    public org.springframework.http.ResponseEntity<byte[]> photo(@PathVariable String filename, HttpSession session) throws java.io.IOException {
        return org.springframework.http.ResponseEntity.ok().contentType(org.springframework.http.MediaType.IMAGE_JPEG).cacheControl(org.springframework.http.CacheControl.noStore())
                .body(photos.read(filename, session));
    }

    @GetMapping("/buildings")
    public Result<?> buildingOrders(HttpSession session) {
        requireWorker(session);
        java.util.Map<Integer, java.util.Map<String, Object>> rows = new java.util.TreeMap<>();
        for (com.example.springboot.entity.DormBuild b : buildings.list()) {
            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("dormBuildId", b.getDormBuildId()); row.put("name", b.getDormBuildName());
            row.put("pending", 0); row.put("total", 0); rows.put(b.getDormBuildId(), row);
        }
        for (Repair repair : repairService.list()) {
            java.util.Map<String, Object> row = rows.computeIfAbsent(repair.getDormBuildId(), id -> {
                java.util.Map<String, Object> missing = new java.util.LinkedHashMap<>();
                missing.put("dormBuildId", id); missing.put("name", id + "号楼（历史工单）"); missing.put("pending", 0); missing.put("total", 0); return missing;
            });
            row.put("total", ((Number) row.get("total")).intValue() + 1);
            if (!completed(repair.getState())) row.put("pending", ((Number) row.get("pending")).intValue() + 1);
        }
        return Result.success(rows.values());
    }

    @GetMapping("/workOrders")
    public Result<?> workOrders(@RequestParam Integer buildId, @RequestParam(defaultValue = "pending") String status,
                               @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize, HttpSession session) {
        requireWorker(session);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Repair> q = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        q.eq("dormbuild_id", buildId);
        if ("pending".equals(status)) q.and(w -> w.notIn("state", "完成", "已完成", "已受理").or().isNull("state"));
        else if ("completed".equals(status)) q.in("state", "完成", "已完成", "已受理");
        else if (!"all".equals(status)) return Result.error("-1", "工单筛选状态不正确");
        q.orderByDesc("order_buildtime", "id");
        return Result.success(repairService.page(new Page<>(Math.max(1, pageNum), Math.max(1, Math.min(100, pageSize))), q));
    }

    @PutMapping("/{id}/complete")
    public Result<?> complete(@PathVariable Integer id, @RequestBody java.util.Map<String, String> body, HttpSession session) {
        requireWorker(session);
        Repair stored = repairService.getById(id);
        if (stored == null) return Result.error("-1", "报修工单不存在");
        if (completed(stored.getState())) return Result.error("-1", "该工单已办理，请刷新");
        String afterPhoto = body.get("afterPhoto");
        photos.requireOwned(afterPhoto, SessionAuth.username(session), "AFTER");
        if (repairService.count(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Repair>().eq("after_photo", afterPhoto)) > 0) return Result.error("-1", "该照片已用于其他工单，请上传本次修后照片");
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Repair> update = new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        update.eq("id", id).and(w -> w.notIn("state", "完成", "已完成", "已受理").or().isNull("state"))
                .set("state", "已受理").set("after_photo", afterPhoto).set("handled_by", SessionAuth.username(session))
                .set("order_finishtime", java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return repairService.update(update) ? Result.success() : Result.error("-1", "工单已由其他维修工办理，请刷新");
    }

    @Resource
    private RepairService repairService;

    @Resource
    private DormRoomService dormRoomService;

    /**
     * 添加订单
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Repair repair, HttpSession session) {
        SessionAuth.requireRole(session, "stu");
        repair.setRepairer(SessionAuth.username(session));
        DormRoom room = dormRoomService.judgeHadBed(SessionAuth.username(session));
        if (room == null) return Result.error("-1", "当前学生尚未分配宿舍");
        repair.setDormBuildId(room.getDormBuildId());
        repair.setDormRoomId(room.getDormRoomId());
        if (repair.getTitle() == null || repair.getTitle().isBlank() || repair.getTitle().length() > 200
                || repair.getContent() == null || repair.getContent().trim().length() < 4 || repair.getContent().length() > 2000) return Result.error("-1", "请填写标题及4～2000字的问题描述");
        photos.requireOwned(repair.getBeforePhoto(), SessionAuth.username(session), "BEFORE");
        repair.setId(null); repair.setState("未完成"); repair.setAfterPhoto(null); repair.setHandledBy(null);
        repair.setOrderBuildTime(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        repair.setOrderFinishTime(null); repair.setAiAssisted(0); repair.setAiRequestId(null);
        repair.setAiCategory(null); repair.setAiUrgency(null); repair.setAiDepartment(null);
        repair.setHumanConfirmedBy(null); repair.setHumanConfirmedAt(null);
        int i = repairService.addNewOrder(repair);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    /**
     * 更新订单
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Repair repair, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        Repair stored = repairService.getById(repair.getId());
        if (stored == null) return Result.error("-1", "报修工单不存在");
        SessionAuth.requireManagedBuild(session, stored.getDormBuildId());
        if (repair.getState() != null && !java.util.Objects.equals(stored.getState(), repair.getState())) return Result.error("-1", "请由维修工上传修后照片后办理，管理端不能直接修改工单状态");
        stored.setTitle(repair.getTitle()); stored.setContent(repair.getContent());
        int i = repairService.updateNewOrder(stored);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Integer id, HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        Repair stored = repairService.getById(id);
        if (stored == null) return Result.error("-1", "报修工单不存在");
        SessionAuth.requireManagedBuild(session, stored.getDormBuildId());
        int i = repairService.deleteOrder(id);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "删除失败");
        }
    }

    /**
     * 查找订单
     */
    @GetMapping("/find")
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search,
                              HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        Page page = SessionAuth.hasRole(session, "admin")
                ? repairService.find(pageNum, pageSize, search)
                : repairService.findByDormBuild(pageNum, pageSize, search, SessionAuth.dormBuildId(session));
        if (page != null) {
            return Result.success(page);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    /**
     * 个人申报报修 分页查询
     */
    @GetMapping("/find/{name}")
    public Result<?> individualFind(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(defaultValue = "") String search,
                                    @PathVariable String name,
                                    HttpSession session) {
        if (SessionAuth.hasRole(session, "stu")) {
            SessionAuth.requireSelfOrAdmin(session, name);
        } else {
            SessionAuth.requireRole(session, "admin");
        }
        // 个人报修查询
        Page page = repairService.individualFind(pageNum, pageSize, search, name);
        if (page != null) {
            return Result.success(page);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    /**
     * 首页顶部：报修统计
     */
    @GetMapping("/orderNum")
    public Result<?> orderNum(HttpSession session) {
        SessionAuth.requireRole(session, "admin", "dormManager");
        int num = SessionAuth.hasRole(session, "admin")
                ? repairService.showOrderNum()
                : repairService.showOrderNumByDormBuild(SessionAuth.dormBuildId(session));
        if (num >= 0) {
            return Result.success(num);
        } else {
            return Result.error("-1", "报修统计查询失败");
        }
    }
}
