package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.*;
import com.example.springboot.service.AccessService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AccessServiceImpl implements AccessService {
    private static final LocalTime CURFEW_TIME = LocalTime.of(23, 0);
    private static final String ALERT_UNHANDLED = "UNHANDLED";
    private static final String ALERT_HANDLED = "HANDLED";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    @Resource private StudentMapper studentMapper;
    @Resource private DormRoomMapper dormRoomMapper;
    @Resource private StudentReturnRecordMapper returnRecordMapper;
    @Resource private LateReturnAlertMapper lateReturnAlertMapper;
    @Resource private LargeItemRecordMapper largeItemRecordMapper;

    @Override
    public Page<StudentReturnRecord> findReturnRecords(
            Integer a, Integer b, String c, HttpSession d) {
        QueryWrapper<StudentReturnRecord> e = returnScope(d);
        applyReturnSearch(e, c);
        e.orderByDesc("return_time");
        return returnRecordMapper.selectPage(new Page<>(a, b), e);
    }

    @Override
    public int addReturnRecord(StudentReturnRecord f, HttpSession g) {
        if (!prepareStudentDorm(f, g)) {
            return 0;
        }
        f.setLate(isLate(f.getReturnTime()) ? 1 : 0);
        f.setRegistrar(currentUsername(g));
        int h = returnRecordMapper.insert(f);
        if (h == 1 && f.getLate() != null && f.getLate() == 1) {
            createOrRefreshAlert(f);
        }
        return h;
    }

    @Override
    public int updateReturnRecord(Integer id, StudentReturnRecord i, HttpSession j) {
        StudentReturnRecord k = findVisibleReturnRecord(id, j);
        if (k == null) {
            return 0;
        }
        i.setId(id);
        if (!prepareStudentDorm(i, j)) {
            return 0;
        }
        i.setLate(isLate(i.getReturnTime()) ? 1 : 0);
        i.setRegistrar(k.getRegistrar());
        int l = returnRecordMapper.updateById(i);
        if (l == 1) {
            syncAlert(i);
        }
        return l;
    }

    @Override
    public int deleteReturnRecord(Integer id, HttpSession m) {
        StudentReturnRecord n = findVisibleReturnRecord(id, m);
        if (n == null) {
            return 0;
        }
        deleteAllAlerts(id);
        return returnRecordMapper.deleteById(id);
    }

    @Override
    public Page<Map<String, Object>> findLateAlerts(Integer o, Integer p, HttpSession q) {
        QueryWrapper<LateReturnAlert> r = alertScope(q);
        r.eq("status", ALERT_UNHANDLED).orderByDesc("create_time");
        Page<LateReturnAlert> s = lateReturnAlertMapper.selectPage(new Page<>(o, p), r);
        Page<Map<String, Object>> t = new Page<>(o, p);
        t.setTotal(s.getTotal());
        List<Map<String, Object>> u = new ArrayList<>();
        for (LateReturnAlert v : s.getRecords()) {
            u.add(alertRow(v));
        }
        t.setRecords(u);
        return t;
    }

    @Override
    public Map<String, Object> homeAlerts(HttpSession w) {
        QueryWrapper<LateReturnAlert> x = alertScope(w);
        x.eq("status", ALERT_UNHANDLED);
        Long y = lateReturnAlertMapper.selectCount(x);
        QueryWrapper<LateReturnAlert> z = alertScope(w);
        z.eq("status", ALERT_UNHANDLED).orderByDesc("create_time").last("limit 5");
        List<LateReturnAlert> aa = lateReturnAlertMapper.selectList(z);
        List<Map<String, Object>> ab = new ArrayList<>();
        for (LateReturnAlert ac : aa) {
            ab.add(alertRow(ac));
        }
        Map<String, Object> ad = new HashMap<>();
        ad.put("unhandledCount", y);
        ad.put("recentAlerts", ab);
        return ad;
    }

    @Override
    public int handleLateAlert(Integer id, HttpSession ae) {
        QueryWrapper<LateReturnAlert> af = alertScope(ae);
        af.eq("id", id);
        LateReturnAlert ag = lateReturnAlertMapper.selectOne(af);
        if (ag == null) {
            return 0;
        }
        ag.setStatus(ALERT_HANDLED);
        ag.setHandleTime(now());
        return lateReturnAlertMapper.updateById(ag);
    }

    @Override
    public Page<LargeItemRecord> findLargeItemRecords(
            Integer ah, Integer ai, String aj, HttpSession ak) {
        QueryWrapper<LargeItemRecord> al = itemScope(ak);
        applyItemSearch(al, aj);
        al.orderByDesc("register_time");
        return largeItemRecordMapper.selectPage(new Page<>(ah, ai), al);
    }

    @Override
    public int addLargeItemRecord(LargeItemRecord am, HttpSession an) {
        if (!prepareStudentDorm(am, an)) {
            return 0;
        }
        if (am.getRegisterTime() == null || am.getRegisterTime().trim().isEmpty()) {
            am.setRegisterTime(now());
        }
        am.setRegistrar(currentUsername(an));
        return largeItemRecordMapper.insert(am);
    }

    @Override
    public int updateLargeItemRecord(Integer id, LargeItemRecord ao, HttpSession ap) {
        LargeItemRecord aq = findVisibleItemRecord(id, ap);
        if (aq == null) {
            return 0;
        }
        ao.setId(id);
        if (!prepareStudentDorm(ao, ap)) {
            return 0;
        }
        ao.setRegistrar(aq.getRegistrar());
        return largeItemRecordMapper.updateById(ao);
    }

    @Override
    public int deleteLargeItemRecord(Integer id, HttpSession ar) {
        LargeItemRecord as = findVisibleItemRecord(id, ar);
        if (as == null) {
            return 0;
        }
        return largeItemRecordMapper.deleteById(id);
    }

    private boolean prepareStudentDorm(StudentReturnRecord at, HttpSession au) {
        Student av = studentMapper.selectById(at.getStudentUsername());
        DormRoom aw = findStudentRoom(at.getStudentUsername());
        if (av == null || aw == null || !canManageBuild(aw.getDormBuildId(), au)) {
            return false;
        }
        at.setStudentName(av.getName());
        at.setDormBuildId(aw.getDormBuildId());
        at.setDormRoomId(aw.getDormRoomId());
        return true;
    }

    private boolean prepareStudentDorm(LargeItemRecord ax, HttpSession ay) {
        Student az = studentMapper.selectById(ax.getStudentUsername());
        DormRoom ba = findStudentRoom(ax.getStudentUsername());
        if (az == null || ba == null || !canManageBuild(ba.getDormBuildId(), ay)) {
            return false;
        }
        ax.setStudentName(az.getName());
        ax.setDormBuildId(ba.getDormBuildId());
        ax.setDormRoomId(ba.getDormRoomId());
        return true;
    }

    private DormRoom findStudentRoom(String bb) {
        if (bb == null || bb.trim().isEmpty()) {
            return null;
        }
        QueryWrapper<DormRoom> bc = new QueryWrapper<>();
        bc.eq("first_bed", bb)
                .or()
                .eq("second_bed", bb)
                .or()
                .eq("third_bed", bb)
                .or()
                .eq("fourth_bed", bb)
                .last("limit 1");
        return dormRoomMapper.selectOne(bc);
    }

    private StudentReturnRecord findVisibleReturnRecord(Integer id, HttpSession bd) {
        QueryWrapper<StudentReturnRecord> be = returnScope(bd);
        be.eq("id", id);
        return returnRecordMapper.selectOne(be);
    }

    private LargeItemRecord findVisibleItemRecord(Integer id, HttpSession bf) {
        QueryWrapper<LargeItemRecord> bg = itemScope(bf);
        bg.eq("id", id);
        return largeItemRecordMapper.selectOne(bg);
    }

    private void syncAlert(StudentReturnRecord bh) {
        if (bh.getLate() != null && bh.getLate() == 1) {
            createOrRefreshAlert(bh);
        } else {
            deleteUnhandledAlert(bh.getId());
        }
    }

    private void createOrRefreshAlert(StudentReturnRecord bi) {
        QueryWrapper<LateReturnAlert> bj = new QueryWrapper<>();
        bj.eq("return_record_id", bi.getId()).eq("status", ALERT_UNHANDLED);
        LateReturnAlert bk = lateReturnAlertMapper.selectOne(bj);
        if (bk == null) {
            bk = new LateReturnAlert();
            bk.setReturnRecordId(bi.getId());
            bk.setStatus(ALERT_UNHANDLED);
            bk.setCreateTime(now());
        }
        bk.setStudentUsername(bi.getStudentUsername());
        bk.setStudentName(bi.getStudentName());
        bk.setDormBuildId(bi.getDormBuildId());
        bk.setDormRoomId(bi.getDormRoomId());
        bk.setReturnTime(bi.getReturnTime());
        if (bk.getId() == null) {
            lateReturnAlertMapper.insert(bk);
        } else {
            lateReturnAlertMapper.updateById(bk);
        }
    }

    private void deleteUnhandledAlert(Integer bl) {
        QueryWrapper<LateReturnAlert> bm = new QueryWrapper<>();
        bm.eq("return_record_id", bl).eq("status", ALERT_UNHANDLED);
        lateReturnAlertMapper.delete(bm);
    }

    private void deleteAllAlerts(Integer bn) {
        QueryWrapper<LateReturnAlert> bo = new QueryWrapper<>();
        bo.eq("return_record_id", bn);
        lateReturnAlertMapper.delete(bo);
    }

    private QueryWrapper<StudentReturnRecord> returnScope(HttpSession bp) {
        QueryWrapper<StudentReturnRecord> bq = new QueryWrapper<>();
        applyBuildScope(bq, bp);
        return bq;
    }

    private QueryWrapper<LateReturnAlert> alertScope(HttpSession br) {
        QueryWrapper<LateReturnAlert> bs = new QueryWrapper<>();
        applyBuildScope(bs, br);
        return bs;
    }

    private QueryWrapper<LargeItemRecord> itemScope(HttpSession bt) {
        QueryWrapper<LargeItemRecord> bu = new QueryWrapper<>();
        applyBuildScope(bu, bt);
        return bu;
    }

    private void applyBuildScope(QueryWrapper<?> bv, HttpSession bw) {
        Object bx = bw.getAttribute("Identity");
        if ("stu".equals(bx)) {
            bv.eq("dormbuild_id", -1);
            return;
        }
        Integer by = visibleDormBuildId(bw);
        if (by != null) {
            bv.eq("dormbuild_id", by);
        }
    }

    private Integer visibleDormBuildId(HttpSession bz) {
        Object ca = bz.getAttribute("Identity");
        Object cb = bz.getAttribute("User");
        if ("dormManager".equals(ca) && cb instanceof DormManager) {
            return ((DormManager) cb).getDormBuildId();
        }
        return null;
    }

    private boolean canManageBuild(Integer cc, HttpSession cd) {
        if ("stu".equals(cd.getAttribute("Identity")) || cc == null) {
            return false;
        }
        Integer ce = visibleDormBuildId(cd);
        return ce == null || ce.equals(cc);
    }

    private void applyReturnSearch(QueryWrapper<StudentReturnRecord> cf, String cg) {
        if (cg == null || cg.trim().isEmpty()) {
            return;
        }
        String ch = cg.trim();
        cf.and(
                qw ->
                        qw.like("student_username", ch)
                                .or()
                                .like("student_name", ch)
                                .or()
                                .like("dormroom_id", ch));
    }

    private void applyItemSearch(QueryWrapper<LargeItemRecord> ci, String cj) {
        if (cj == null || cj.trim().isEmpty()) {
            return;
        }
        String ck = cj.trim();
        ci.and(
                qw ->
                        qw.like("student_username", ck)
                                .or()
                                .like("student_name", ck)
                                .or()
                                .like("item_name", ck)
                                .or()
                                .like("dormroom_id", ck));
    }

    private boolean isLate(String cl) {
        if (cl == null || cl.trim().isEmpty()) {
            return false;
        }
        try {
            LocalDateTime cm = LocalDateTime.parse(cl, FORMATTER);
            return cm.toLocalTime().isAfter(CURFEW_TIME);
        } catch (Exception cn) {
            return false;
        }
    }

    private Map<String, Object> alertRow(LateReturnAlert co) {
        Map<String, Object> cp = new LinkedHashMap<>();
        cp.put("id", co.getId());
        cp.put("returnRecordId", co.getReturnRecordId());
        cp.put("studentUsername", co.getStudentUsername());
        cp.put("studentName", co.getStudentName());
        cp.put("dormBuildId", co.getDormBuildId());
        cp.put("dormRoomId", co.getDormRoomId());
        cp.put("returnTime", co.getReturnTime());
        cp.put("status", co.getStatus());
        cp.put("createTime", co.getCreateTime());
        cp.put("handleTime", co.getHandleTime());
        return cp;
    }

    private String currentUsername(HttpSession cq) {
        Object cr = cq.getAttribute("User");
        if (cr instanceof Student) {
            return ((Student) cr).getUsername();
        }
        if (cr instanceof DormManager) {
            return ((DormManager) cr).getUsername();
        }
        try {
            Object cs = cr.getClass().getMethod("getUsername").invoke(cr);
            return cs == null ? "" : cs.toString();
        } catch (Exception ct) {
            return "";
        }
    }

    private String now() {
        return LocalDateTime.now().format(FORMATTER);
    }
}
