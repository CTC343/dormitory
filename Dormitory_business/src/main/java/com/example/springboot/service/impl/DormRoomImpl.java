package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.common.JudgeBedName;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.DormRoomMapper;
import com.example.springboot.service.DormRoomService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.Map;
import static com.example.springboot.common.CalPeopleNum.calNum;

@Service
public class DormRoomImpl extends ServiceImpl<DormRoomMapper, DormRoom> implements DormRoomService {
    @Resource private com.example.springboot.service.HousingPolicy housingPolicy;
    @Resource private DormRoomMapper dormRoomMapper;

    @Override
    public int notFullRoom() {
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.lt("current_capacity", 4);
        int a = Math.toIntExact(dormRoomMapper.selectCount(qw));
        return a;
    }

    @Override
    public int addNewRoom(DormRoom b) {
        housingPolicy.validateRoom(b);
        int c = dormRoomMapper.insert(b);
        return c;
    }

    @Override
    public Page find(Integer d, Integer e, String f) {
        Page g = new Page<>(d, e);
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.like("Dormroom_id", f);
        Page h = dormRoomMapper.selectPage(g, qw);
        return h;
    }

    @Override
    public Page findByDormBuild(Integer j, Integer k, String l, Integer m) {
        Page n = new Page<>(j, k);
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.like("dormroom_id", l).eq("dormbuild_id", m);
        return dormRoomMapper.selectPage(n, qw);
    }

    @Override
    public int updateNewRoom(DormRoom o) {
        DormRoom p = dormRoomMapper.selectById(o.getDormRoomId());
        if (p != null) {
            if (o.getFirstBed() == null) o.setFirstBed(p.getFirstBed());
            if (o.getSecondBed() == null) o.setSecondBed(p.getSecondBed());
            if (o.getThirdBed() == null) o.setThirdBed(p.getThirdBed());
            if (o.getFourthBed() == null) o.setFourthBed(p.getFourthBed());
        }
        housingPolicy.validateRoom(o);
        int i = dormRoomMapper.updateById(o);
        return i;
    }

    @Override
    public int deleteRoom(Integer q) {
        int i = dormRoomMapper.deleteById(q);
        return i;
    }

    @Override
    public int deleteBedInfo(String r, Integer s, int t) {
        UpdateWrapper u = new UpdateWrapper();
        u.eq("dormroom_id", s);
        u.set(r, null);
        u.set("current_capacity", Math.max(0, t - 1));
        int v = dormRoomMapper.update(null, u);
        return v;
    }

    @Override
    public DormRoom judgeHadBed(String w) {
        QueryWrapper qw = new QueryWrapper();
        qw.eq("first_bed", w);
        qw.or();
        qw.eq("second_bed", w);
        qw.or();
        qw.eq("third_bed", w);
        qw.or();
        qw.eq("fourth_bed", w);
        DormRoom x = dormRoomMapper.selectOne(qw);
        return x;
    }

    @Override
    public Long selectHaveRoomStuNum() {
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.select(
                "COUNT(first_bed) + COUNT(second_bed) + COUNT(third_bed) + COUNT(fourth_bed) as total");
        Map<String, Object> y = dormRoomMapper.selectMaps(qw).get(0);
        return ((Number) y.get("total")).longValue();
    }

    @Override
    public Long getEachBuildingStuNum(int z) {
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.eq("dormbuild_id", z);
        qw.select(
                "COUNT(first_bed) + COUNT(second_bed) + COUNT(third_bed) + COUNT(fourth_bed) as total");
        Map<String, Object> aa = dormRoomMapper.selectMaps(qw).get(0);
        return ((Number) aa.get("total")).longValue();
    }

    @Override
    @Transactional
    public int adjustRoomUpdate(AdjustRoom ab) {
        String ac = ab.getUsername();
        int ad = ab.getCurrentRoomId();
        String ae = JudgeBedName.getBedName(ab.getCurrentBedId());
        int af = ab.getTowardsRoomId();
        String ag = JudgeBedName.getBedName(ab.getTowardsBedId());
        if (ae == null || ag == null) {
            throw new IllegalArgumentException("床位号不合法");
        }
        if (ad == af) {
            throw new IllegalArgumentException("目标房间不能与当前房间相同");
        }
        QueryWrapper qw = new QueryWrapper();
        qw.eq("dormroom_id", ad);
        qw.eq(ae, ac);
        DormRoom ah = dormRoomMapper.selectOne(qw);
        if (ah == null) {
            throw new IllegalStateException("学生当前床位已发生变化");
        }
        DormRoom ai = dormRoomMapper.selectById(af);
        housingPolicy.requireEligible(ac, ai);
        if (!housingPolicy.emptyBeds(ai).contains(ab.getTowardsBedId())) {
            throw new IllegalStateException("目标床位不存在或已被占用");
        }
        if (ai == null || bedOccupant(ai, ab.getTowardsBedId()) != null) {
            throw new IllegalStateException("目标床位已被占用");
        }
        int aj = calNum(ah);
        UpdateWrapper ak = new UpdateWrapper();
        ak.eq("dormroom_id", ad);
        ak.set(ae, null);
        ak.set("current_capacity", aj - 1);
        int al = dormRoomMapper.update(null, ak);
        int am = calNum(ai);
        if (al == 1) {
            UpdateWrapper an = new UpdateWrapper();
            an.eq("dormroom_id", af);
            an.isNull(ag);
            an.set(ag, ac);
            an.set("current_capacity", am + 1);
            int ao = dormRoomMapper.update(null, an);
            if (ao == 1) return 1;
            throw new IllegalStateException("目标床位已被占用");
        }
        throw new IllegalStateException("学生当前床位已发生变化");
    }

    private String bedOccupant(DormRoom ap, int aq) {
        switch (aq) {
            case 1:
                return ap.getFirstBed();
            case 2:
                return ap.getSecondBed();
            case 3:
                return ap.getThirdBed();
            case 4:
                return ap.getFourthBed();
            default:
                return null;
        }
    }

    @Override
    public DormRoom checkRoomState(Integer ar) {
        QueryWrapper qw = new QueryWrapper();
        qw.eq("dormroom_id", ar);
        qw.lt("current_capacity", 4);
        DormRoom at = dormRoomMapper.selectOne(qw);
        return at;
    }

    @Override
    public DormRoom checkRoomExist(Integer au) {
        DormRoom av = dormRoomMapper.selectById(au);
        return av;
    }

    @Override
    public DormRoom checkBedState(Integer aw, int ax) {
        QueryWrapper qw = new QueryWrapper();
        qw.eq("dormroom_id", aw);
        qw.isNull(JudgeBedName.getBedName(ax));
        DormRoom ay = dormRoomMapper.selectOne(qw);
        return ay;
    }
}
