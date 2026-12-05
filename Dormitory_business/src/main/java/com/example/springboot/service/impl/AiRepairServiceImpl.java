package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.*;
import com.example.springboot.service.*;
import com.example.springboot.service.dto.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiRepairServiceImpl implements AiRepairService {
    @Resource private com.example.springboot.service.RepairPhotoService repairPhotos;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<String> CATEGORIES =
            Collections.unmodifiableSet(
                    Arrays.stream(
                                    new String[] {
                                        "ELECTRICAL",
                                        "PLUMBING",
                                        "NETWORK",
                                        "DOOR_LOCK",
                                        "AIR_CONDITIONER",
                                        "FURNITURE",
                                        "PUBLIC_AREA",
                                        "OTHER"
                                    })
                            .collect(Collectors.toSet()));
    private static final Set<String> URGENCIES =
            Collections.unmodifiableSet(
                    Arrays.stream(new String[] {"EMERGENCY", "HIGH", "NORMAL", "LOW"})
                            .collect(Collectors.toSet()));
    private static final Set<String> DEPARTMENTS =
            Collections.unmodifiableSet(
                    Arrays.stream(
                                    new String[] {
                                        "WATER_ELECTRIC",
                                        "NETWORK_OPERATIONS",
                                        "FACILITY_MAINTENANCE",
                                        "CAMPUS_EMERGENCY",
                                        "GENERAL_SERVICES"
                                    })
                            .collect(Collectors.toSet()));
    private static final Set<String> FEEDBACK_RATINGS =
            Collections.unmodifiableSet(
                    Arrays.stream(new String[] {"UP", "DOWN"}).collect(Collectors.toSet()));
    private static final Set<String> FEEDBACK_REASONS =
            Collections.unmodifiableSet(
                    Arrays.stream(
                                    new String[] {
                                        "CLASSIFICATION_ERROR",
                                        "URGENCY_ERROR",
                                        "RETRIEVAL_ERROR",
                                        "UNSUPPORTED_ANSWER",
                                        "UNCLEAR_EXPLANATION",
                                        "OTHER"
                                    })
                            .collect(Collectors.toSet()));
    @Resource private AiRepairRequestMapper aiRepairRequestMapper;
    @Resource private DormRoomMapper dormRoomMapper;
    @Resource private RepairMapper repairMapper;
    @Resource private AiServiceClient aiServiceClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Map<String, Object> analyze(AiRepairAnalyzeRequest a, HttpSession b) {
        Student c = requireStudent(b);
        repairPhotos.requireOwned(a.getBeforePhoto(), c.getUsername(), "BEFORE");
        DormRoom d = findStudentRoom(c.getUsername());
        if (d == null) {
            throw new IllegalArgumentException("当前学生尚未分配宿舍");
        }
        AiServiceAnalyzeResponse f =
                aiServiceClient.analyze(
                        new AiServiceAnalyzeRequest(
                                d.getDormBuildId() + "号楼",
                                String.valueOf(d.getDormRoomId()),
                                a.getDescription().trim(),
                                c.getUsername()));
        if (aiRepairRequestMapper.selectById(f.getRequestId()) != null) {
            throw new IllegalStateException("AI请求编号重复，请重试");
        }
        AiRepairRequest g = toPending(a, c, d, f);
        aiRepairRequestMapper.insert(g);
        Map<String, Object> h = new LinkedHashMap<>();
        h.put("request", g);
        h.put("analysis", f);
        return h;
    }

    @Override
    public List<AiRepairRequest> mine(HttpSession i) {
        Student j = requireStudent(i);
        return aiRepairRequestMapper.selectList(
                new QueryWrapper<AiRepairRequest>()
                        .eq("applicant_username", j.getUsername())
                        .orderByDesc("created_at"));
    }

    @Override
    public Page<AiRepairRequest> pending(Integer k, Integer l, String m, HttpSession n) {
        requireManager(n);
        QueryWrapper<AiRepairRequest> o = new QueryWrapper<>();
        o.eq("status", "PENDING_REVIEW");
        if (m != null && !m.trim().isEmpty()) {
            o.and(p -> p.like("title", m.trim()).or().like("content", m.trim()));
        }
        Integer q = managerBuildId(n);
        if (q != null) {
            o.eq("dormbuild_id", q);
        }
        o.orderByDesc("created_at");
        return aiRepairRequestMapper.selectPage(new Page<>(k, l), o);
    }

    @Override
    @Transactional
    public Map<String, Object> confirm(String r, AiRepairConfirmRequest s, HttpSession t) {
        String u = requireManager(t);
        validateDecision(s);
        AiRepairRequest v = requireVisibleRequest(r, t);
        if ("CONFIRMED".equals(v.getStatus())) {
            return confirmationResult(v.getRepairId(), true);
        }
        if (!"PENDING_REVIEW".equals(v.getStatus())) {
            throw new IllegalStateException("该申请当前不可确认");
        }
        String w = now();
        UpdateWrapper<AiRepairRequest> x = new UpdateWrapper<>();
        x.eq("request_id", r)
                .eq("status", "PENDING_REVIEW")
                .set("status", "CONFIRMED")
                .set("category", s.getCategory())
                .set("urgency", s.getUrgency())
                .set("department", s.getDepartment())
                .set("reviewed_by", u)
                .set("reviewed_at", w)
                .set("operator_comment", trim(s.getOperatorComment()));
        if (aiRepairRequestMapper.update(null, x) != 1) {
            AiRepairRequest y = aiRepairRequestMapper.selectById(r);
            if (y != null && "CONFIRMED".equals(y.getStatus())) {
                return confirmationResult(y.getRepairId(), true);
            }
            throw new IllegalStateException("申请状态已变化，请刷新后重试");
        }
        Repair z = new Repair();
        z.setRepairer(v.getApplicantUsername());
        z.setBeforePhoto(v.getBeforePhoto());
        z.setDormBuildId(v.getDormBuildId());
        z.setDormRoomId(v.getDormRoomId());
        z.setTitle(v.getTitle());
        z.setContent(v.getContent());
        z.setState("未完成");
        z.setOrderBuildTime(w);
        z.setAiRequestId(r);
        z.setAiAssisted(1);
        z.setAiCategory(s.getCategory());
        z.setAiUrgency(s.getUrgency());
        z.setAiDepartment(s.getDepartment());
        z.setHumanConfirmedBy(u);
        z.setHumanConfirmedAt(w);
        repairMapper.insert(z);
        aiRepairRequestMapper.update(
                null,
                new UpdateWrapper<AiRepairRequest>()
                        .eq("request_id", r)
                        .set("repair_id", z.getId()));
        return confirmationResult(z.getId(), false);
    }

    @Override
    @Transactional
    public void reject(String aa, String ab, HttpSession ac) {
        String ad = requireManager(ac);
        AiRepairRequest ae = requireVisibleRequest(aa, ac);
        if (!"PENDING_REVIEW".equals(ae.getStatus())) {
            throw new IllegalStateException("该申请当前不可拒绝");
        }
        int af =
                aiRepairRequestMapper.update(
                        null,
                        new UpdateWrapper<AiRepairRequest>()
                                .eq("request_id", aa)
                                .eq("status", "PENDING_REVIEW")
                                .set("status", "REJECTED")
                                .set("reviewed_by", ad)
                                .set("reviewed_at", now())
                                .set("operator_comment", ab.trim()));
        if (af != 1) {
            throw new IllegalStateException("申请状态已变化，请刷新后重试");
        }
    }

    @Override
    public void feedback(AiRepairFeedbackRequest ag, HttpSession ah) {
        if (ag.getRequestId() == null || ag.getRequestId().trim().isEmpty()) {
            throw new IllegalArgumentException("反馈请求编号不能为空");
        }
        if (!FEEDBACK_RATINGS.contains(ag.getRating())) {
            throw new IllegalArgumentException("反馈评分不在允许范围内");
        }
        if ("DOWN".equals(ag.getRating())
                && (ag.getReason() == null || !FEEDBACK_REASONS.contains(ag.getReason()))) {
            throw new IllegalArgumentException("点踩时必须选择有效错误原因");
        }
        AiRepairRequest ai = aiRepairRequestMapper.selectById(ag.getRequestId());
        if (ai == null) {
            throw new IllegalArgumentException("AI报修申请不存在");
        }
        requireFeedbackAccess(ai, ah);
        aiServiceClient.feedback(ag);
    }

    @Override
    public AiRepairMetricsResponse metrics(HttpSession aj) {
        requireManager(aj);
        return aiServiceClient.metrics();
    }

    private AiRepairRequest toPending(
            AiRepairAnalyzeRequest ak, Student al, DormRoom am, AiServiceAnalyzeResponse an) {
        AiRepairRequest ao = new AiRepairRequest();
        ao.setBeforePhoto(ak.getBeforePhoto());
        ao.setRequestId(an.getRequestId());
        ao.setApplicantUsername(al.getUsername());
        ao.setApplicantName(al.getName());
        ao.setDormBuildId(am.getDormBuildId());
        ao.setDormRoomId(am.getDormRoomId());
        ao.setTitle(ak.getTitle().trim());
        ao.setContent(ak.getDescription().trim());
        ao.setCategory(an.getCategory());
        ao.setUrgency(an.getUrgency());
        ao.setConfidence(an.getConfidence());
        ao.setDepartment(an.getSuggestedDepartment());
        ao.setDepartmentName(an.getSuggestedDepartmentName());
        ao.setRecommendedActions(json(an.getRecommendedActions()));
        ao.setReviewReasons(json(an.getReviewReasons()));
        ao.setSources(json(an.getSources()));
        ao.setAiStatus(an.getStatus());
        ao.setStatus("PENDING_REVIEW");
        ao.setCreatedAt(now());
        return ao;
    }

    private DormRoom findStudentRoom(String ap) {
        QueryWrapper<DormRoom> aq = new QueryWrapper<>();
        aq.and(
                ar ->
                        ar.eq("first_bed", ap)
                                .or()
                                .eq("second_bed", ap)
                                .or()
                                .eq("third_bed", ap)
                                .or()
                                .eq("fourth_bed", ap));
        return dormRoomMapper.selectOne(aq);
    }

    private AiRepairRequest requireVisibleRequest(String as, HttpSession at) {
        requireManager(at);
        AiRepairRequest au = aiRepairRequestMapper.selectById(as);
        if (au == null) {
            throw new IllegalArgumentException("AI报修申请不存在");
        }
        Integer av = managerBuildId(at);
        if (av != null && !av.equals(au.getDormBuildId())) {
            throw new SecurityException("无权审核其他楼栋的申请");
        }
        return au;
    }

    private void requireFeedbackAccess(AiRepairRequest aw, HttpSession ax) {
        Object ay = ax.getAttribute("Identity");
        Object az = ax.getAttribute("User");
        if ("stu".equals(ay)
                && az instanceof Student
                && ((Student) az).getUsername().equals(aw.getApplicantUsername())) {
            return;
        }
        if ("admin".equals(ay) && az instanceof Admin) {
            return;
        }
        if ("dormManager".equals(ay)
                && az instanceof DormManager
                && Objects.equals(((DormManager) az).getDormBuildId(), aw.getDormBuildId())) {
            return;
        }
        throw new SecurityException("无权提交该申请的反馈");
    }

    private Student requireStudent(HttpSession ba) {
        if (!"stu".equals(ba.getAttribute("Identity"))
                || !(ba.getAttribute("User") instanceof Student)) {
            throw new SecurityException("仅学生可以发起AI报修分析");
        }
        return (Student) ba.getAttribute("User");
    }

    private String requireManager(HttpSession bb) {
        Object bc = bb.getAttribute("Identity");
        Object bd = bb.getAttribute("User");
        if ("admin".equals(bc) && bd instanceof Admin) {
            return ((Admin) bd).getUsername();
        }
        if ("dormManager".equals(bc) && bd instanceof DormManager) {
            return ((DormManager) bd).getUsername();
        }
        throw new SecurityException("仅宿管或管理员可以审核AI报修申请");
    }

    private Integer managerBuildId(HttpSession be) {
        Object bf = be.getAttribute("User");
        return bf instanceof DormManager ? ((DormManager) bf).getDormBuildId() : null;
    }

    private void validateDecision(AiRepairConfirmRequest bg) {
        if (!CATEGORIES.contains(bg.getCategory())
                || !URGENCIES.contains(bg.getUrgency())
                || !DEPARTMENTS.contains(bg.getDepartment())) {
            throw new IllegalArgumentException("类别、紧急程度或处理部门不在允许范围内");
        }
    }

    private String json(Object bh) {
        try {
            return objectMapper.writeValueAsString(bh == null ? Collections.emptyList() : bh);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("AI分析结果序列化失败", e);
        }
    }

    private Map<String, Object> confirmationResult(Integer bi, boolean bj) {
        Map<String, Object> bk = new LinkedHashMap<>();
        bk.put("repairId", bi);
        bk.put("duplicate", bj);
        return bk;
    }

    private static String now() {
        return LocalDateTime.now().format(FORMATTER);
    }

    private static String trim(String bl) {
        return bl == null ? null : bl.trim();
    }
}
