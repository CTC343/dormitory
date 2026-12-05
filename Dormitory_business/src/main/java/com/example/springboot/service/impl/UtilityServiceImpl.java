package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.*;
import com.example.springboot.service.UtilityService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.math.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class UtilityServiceImpl implements UtilityService {
    private static final int CONFIG_ID = 1;
    private static final String ALERT_UNHANDLED = "UNHANDLED";
    private static final String ALERT_HANDLED = "HANDLED";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    @Resource private DormRoomMapper dormRoomMapper;
    @Resource private UtilityUsageMapper usageMapper;
    @Resource private UtilityAlertMapper alertMapper;
    @Resource private UtilityConfigMapper configMapper;

    @Override
    public Page<Map<String, Object>> findLatest(Integer a, Integer b, String c, HttpSession d) {
        List<DormRoom> e = visibleRooms(c, d);
        UtilityConfig f = getConfig();
        int g = Math.min((a - 1) * b, e.size());
        int h = Math.min(g + b, e.size());
        List<Map<String, Object>> i = new ArrayList<>();
        for (DormRoom j : e.subList(g, h)) {
            UtilityUsage k = latestUsage(j.getDormRoomId());
            i.add(toRow(j, k, f));
        }
        Page<Map<String, Object>> l = new Page<>(a, b);
        l.setTotal(e.size());
        l.setRecords(i);
        return l;
    }

    @Override
    public List<?> history(Integer m, HttpSession n) {
        DormRoom o = dormRoomMapper.selectById(m);
        if (!canViewRoom(o, n)) {
            return new ArrayList<>();
        }
        QueryWrapper<UtilityUsage> p = new QueryWrapper<>();
        p.eq("dormroom_id", m).orderByDesc("collect_time");
        return usageMapper.selectList(p);
    }

    @Override
    public Map<String, Object> monthlyUsage(Integer q, HttpSession r) {
        DormRoom s = dormRoomMapper.selectById(q);
        String t = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Map<String, Object> u = new LinkedHashMap<>();
        u.put("dormRoomId", q);
        u.put("month", t);
        u.put("electricUsageSum", BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        u.put("waterUsageSum", BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        if (!canViewRoom(s, r)) {
            return u;
        }
        QueryWrapper<UtilityUsage> v = new QueryWrapper<>();
        v.eq("dormroom_id", q).likeRight("collect_time", t);
        List<UtilityUsage> w = usageMapper.selectList(v);
        BigDecimal x = BigDecimal.ZERO;
        BigDecimal y = BigDecimal.ZERO;
        for (UtilityUsage z : w) {
            if (z.getElectricUsage() != null) {
                x = x.add(z.getElectricUsage());
            }
            if (z.getWaterUsage() != null) {
                y = y.add(z.getWaterUsage());
            }
        }
        u.put("electricUsageSum", x.setScale(2, RoundingMode.HALF_UP));
        u.put("waterUsageSum", y.setScale(2, RoundingMode.HALF_UP));
        return u;
    }

    @Override
    public UtilityConfig getConfig() {
        UtilityConfig aa = configMapper.selectById(CONFIG_ID);
        if (aa != null) {
            return aa;
        }
        UtilityConfig ab =
                new UtilityConfig(
                        CONFIG_ID, new BigDecimal("80.00"), new BigDecimal("20.00"), now());
        configMapper.insert(ab);
        return ab;
    }

    @Override
    public int updateConfig(UtilityConfig ac, HttpSession ad) {
        if (!"admin".equals(ad.getAttribute("Identity"))) {
            return 0;
        }
        UtilityConfig ae = getConfig();
        ae.setElectricLimit(ac.getElectricLimit());
        ae.setWaterLimit(ac.getWaterLimit());
        ae.setUpdateTime(now());
        return configMapper.updateById(ae);
    }

    @Override
    public int simulate(String af, HttpSession ag) {
        List<DormRoom> ah = visibleRooms("", ag);
        UtilityConfig ai = getConfig();
        for (DormRoom aj : ah) {
            createUsage(aj, ai, af);
        }
        return ah.size();
    }

    @Override
    public void simulateAllRooms(String ak) {
        QueryWrapper<DormRoom> al = new QueryWrapper<>();
        al.orderByAsc("dormbuild_id").orderByAsc("dormroom_id");
        List<DormRoom> am = dormRoomMapper.selectList(al);
        UtilityConfig an = getConfig();
        for (DormRoom ao : am) {
            createUsage(ao, an, ak);
        }
    }

    @Override
    public Page<Map<String, Object>> findAlerts(Integer ap, Integer aq, HttpSession ar) {
        QueryWrapper<UtilityAlert> as = alertScope(ar);
        as.eq("status", ALERT_UNHANDLED).orderByDesc("create_time");
        Page<UtilityAlert> at = alertMapper.selectPage(new Page<>(ap, aq), as);
        Page<Map<String, Object>> au = new Page<>(ap, aq);
        au.setTotal(at.getTotal());
        List<Map<String, Object>> av = new ArrayList<>();
        for (UtilityAlert aw : at.getRecords()) {
            av.add(alertRow(aw));
        }
        au.setRecords(av);
        return au;
    }

    @Override
    public Map<String, Object> homeAlerts(HttpSession ax) {
        QueryWrapper<UtilityAlert> ay = alertScope(ax);
        ay.eq("status", ALERT_UNHANDLED);
        Long az = alertMapper.selectCount(ay);
        QueryWrapper<UtilityAlert> ba = alertScope(ax);
        ba.eq("status", ALERT_UNHANDLED).orderByDesc("create_time").last("limit 5");
        List<UtilityAlert> bb = alertMapper.selectList(ba);
        List<Map<String, Object>> bc = new ArrayList<>();
        for (UtilityAlert bd : bb) {
            bc.add(alertRow(bd));
        }
        Map<String, Object> be = new HashMap<>();
        be.put("unhandledCount", az);
        be.put("recentAlerts", bc);
        return be;
    }

    @Override
    public int handleAlert(Integer id, HttpSession bf) {
        QueryWrapper<UtilityAlert> bg = alertScope(bf);
        bg.eq("id", id);
        UtilityAlert bh = alertMapper.selectOne(bg);
        if (bh == null) {
            return 0;
        }
        bh.setStatus(ALERT_HANDLED);
        bh.setHandleTime(now());
        return alertMapper.updateById(bh);
    }

    private void createUsage(DormRoom bi, UtilityConfig bj, String bk) {
        BigDecimal bl = randomUsage(bj.getElectricLimit(), true);
        BigDecimal bm = randomUsage(bj.getWaterLimit(), true);
        UtilityUsage bn =
                new UtilityUsage(null, bi.getDormRoomId(), bi.getDormBuildId(), bl, bm, now(), bk);
        usageMapper.insert(bn);
        insertAlertIfOverLimit(bi, "ELECTRIC", bl, bj.getElectricLimit(), bn.getCollectTime());
        insertAlertIfOverLimit(bi, "WATER", bm, bj.getWaterLimit(), bn.getCollectTime());
    }

    private void insertAlertIfOverLimit(
            DormRoom bo, String bp, BigDecimal bq, BigDecimal br, String bs) {
        if (bq.compareTo(br) <= 0) {
            return;
        }
        UtilityAlert bt =
                new UtilityAlert(
                        null,
                        bo.getDormRoomId(),
                        bo.getDormBuildId(),
                        bp,
                        bq,
                        br,
                        ALERT_UNHANDLED,
                        bs,
                        null);
        alertMapper.insert(bt);
    }

    protected BigDecimal randomUsage(BigDecimal bu, boolean bv) {
        ThreadLocalRandom bw = ThreadLocalRandom.current();
        double bx =
                bv && bw.nextInt(10) < 2 ? bw.nextDouble(1.05, 1.45) : bw.nextDouble(0.35, 0.92);
        return bu.multiply(BigDecimal.valueOf(bx)).setScale(2, RoundingMode.HALF_UP);
    }

    private List<DormRoom> visibleRooms(String by, HttpSession bz) {
        if ("stu".equals(bz.getAttribute("Identity"))) {
            return new ArrayList<>();
        }
        QueryWrapper<DormRoom> ca = new QueryWrapper<>();
        Integer cb = visibleDormBuildId(bz);
        if (cb != null) {
            ca.eq("dormbuild_id", cb);
        }
        if (by != null && !by.trim().isEmpty()) {
            ca.like("dormroom_id", by.trim());
        }
        ca.orderByAsc("dormbuild_id").orderByAsc("dormroom_id");
        return dormRoomMapper.selectList(ca);
    }

    private Integer visibleDormBuildId(HttpSession cc) {
        Object cd = cc.getAttribute("Identity");
        Object ce = cc.getAttribute("User");
        if ("dormManager".equals(cd) && ce instanceof DormManager) {
            return ((DormManager) ce).getDormBuildId();
        }
        return null;
    }

    private boolean canViewRoom(DormRoom cf, HttpSession cg) {
        com.example.springboot.common.SessionAuth.requireRole(cg, "admin", "dormManager", "stu");
        if (cf == null) {
            return false;
        }
        Object ch = cg.getAttribute("Identity");
        Object ci = cg.getAttribute("User");
        if ("stu".equals(ch) && ci instanceof Student) {
            String cj = ((Student) ci).getUsername();
            return cj != null
                    && (cj.equals(cf.getFirstBed())
                            || cj.equals(cf.getSecondBed())
                            || cj.equals(cf.getThirdBed())
                            || cj.equals(cf.getFourthBed()));
        }
        Integer ck = visibleDormBuildId(cg);
        return ck == null || ck.equals(cf.getDormBuildId());
    }

    private QueryWrapper<UtilityAlert> alertScope(HttpSession cl) {
        QueryWrapper<UtilityAlert> cm = new QueryWrapper<>();
        if ("stu".equals(cl.getAttribute("Identity"))) {
            cm.eq("dormbuild_id", -1);
            return cm;
        }
        Integer cn = visibleDormBuildId(cl);
        if (cn != null) {
            cm.eq("dormbuild_id", cn);
        }
        return cm;
    }

    private UtilityUsage latestUsage(Integer co) {
        QueryWrapper<UtilityUsage> cp = new QueryWrapper<>();
        cp.eq("dormroom_id", co).orderByDesc("collect_time").last("limit 1");
        return usageMapper.selectOne(cp);
    }

    private Map<String, Object> toRow(DormRoom cq, UtilityUsage cr, UtilityConfig cs) {
        Map<String, Object> ct = new LinkedHashMap<>();
        ct.put("dormRoomId", cq.getDormRoomId());
        ct.put("dormBuildId", cq.getDormBuildId());
        ct.put("electricLimit", cs.getElectricLimit());
        ct.put("waterLimit", cs.getWaterLimit());
        if (cr != null) {
            ct.put("usageId", cr.getId());
            ct.put("electricUsage", cr.getElectricUsage());
            ct.put("waterUsage", cr.getWaterUsage());
            ct.put("collectTime", cr.getCollectTime());
            ct.put("collectSource", cr.getCollectSource());
            ct.put("electricOverLimit", cr.getElectricUsage().compareTo(cs.getElectricLimit()) > 0);
            ct.put("waterOverLimit", cr.getWaterUsage().compareTo(cs.getWaterLimit()) > 0);
        } else {
            ct.put("usageId", null);
            ct.put("electricUsage", null);
            ct.put("waterUsage", null);
            ct.put("collectTime", null);
            ct.put("collectSource", null);
            ct.put("electricOverLimit", false);
            ct.put("waterOverLimit", false);
        }
        return ct;
    }

    private Map<String, Object> alertRow(UtilityAlert cu) {
        Map<String, Object> cv = new LinkedHashMap<>();
        cv.put("id", cu.getId());
        cv.put("dormRoomId", cu.getDormRoomId());
        cv.put("dormBuildId", cu.getDormBuildId());
        cv.put("alertType", cu.getAlertType());
        cv.put("triggerValue", cu.getTriggerValue());
        cv.put("limitValue", cu.getLimitValue());
        cv.put("status", cu.getStatus());
        cv.put("createTime", cu.getCreateTime());
        cv.put("handleTime", cu.getHandleTime());
        return cv;
    }

    private String now() {
        return LocalDateTime.now().format(FORMATTER);
    }
}
