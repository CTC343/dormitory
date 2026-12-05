package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.*;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;

@Service
public class HousingPolicy {
    @Resource private DormBuildMapper buildMapper;
    @Resource private StudentMapper studentMapper;
    @Resource private DormRoomMapper roomMapper;

    public String buildingGender(Integer a) {
        List<DormBuild> b =
                buildMapper.selectList(new QueryWrapper<DormBuild>().eq("dormbuild_id", a));
        Set<String> c = new HashSet<>();
        for (DormBuild d : b) c.add(d.getDormBuildDetail());
        if (c.size() != 1) return null;
        String e = c.iterator().next();
        if (e == null) return null;
        if (e.contains("男") && !e.contains("女")) return "男";
        if (e.contains("女") && !e.contains("男")) return "女";
        return null;
    }

    public void requireEligible(String f, DormRoom g) {
        Student h = studentMapper.selectById(f);
        requireGender(h == null ? null : h.getGender(), g);
    }

    public void requireGender(String j, DormRoom k) {
        String l = k == null ? null : buildingGender(k.getDormBuildId());
        if (l == null) throw new IllegalArgumentException("目标楼宇尚未明确男女类型，请联系管理员配置");
        if (!l.equals(j)) throw new IllegalArgumentException("不能申请或入住异性宿舍楼");
    }

    public List<String> occupants(DormRoom m) {
        return Arrays.asList(m.getFirstBed(), m.getSecondBed(), m.getThirdBed(), m.getFourthBed());
    }

    public List<Integer> emptyBeds(DormRoom n) {
        List<Integer> o = new ArrayList<>();
        List<String> p = occupants(n);
        for (int i = 0; i < Math.min(4, n.getMaxCapacity()); i++) {
            if (p.get(i) == null || p.get(i).isBlank()) o.add(i + 1);
        }
        return o;
    }

    public void validateRoom(DormRoom r) {
        if (r.getMaxCapacity() < 1 || r.getMaxCapacity() > 4)
            throw new IllegalArgumentException("房间容量应为 1～4 人");
        if (buildingGender(r.getDormBuildId()) == null)
            throw new IllegalArgumentException("请先设置楼宇男女类型");
        Set<String> s = new HashSet<>();
        int t = 0;
        List<String> u = occupants(r);
        for (int i = 0; i < u.size(); i++) {
            String v = u.get(i);
            if (v == null || v.isBlank()) continue;
            if (i >= r.getMaxCapacity()) throw new IllegalArgumentException("床位超出房间容量");
            if (!s.add(v)) throw new IllegalArgumentException("同一学生不能占用多个床位");
            requireEligible(v, r);
            QueryWrapper<DormRoom> w = new QueryWrapper<>();
            w.ne("dormroom_id", r.getDormRoomId())
                    .and(
                            q ->
                                    q.eq("first_bed", v)
                                            .or()
                                            .eq("second_bed", v)
                                            .or()
                                            .eq("third_bed", v)
                                            .or()
                                            .eq("fourth_bed", v));
            if (roomMapper.selectCount(w) > 0) throw new IllegalArgumentException("该学生已有其他宿舍床位");
            t++;
        }
        r.setCurrentCapacity(t);
    }

    public void validateBuilding(DormBuild x) {
        String y = x.getDormBuildDetail();
        if (!"男宿舍".equals(y) && !"女宿舍".equals(y)) throw new IllegalArgumentException("必须选择男宿舍或女宿舍");
        List<DormBuild> z =
                buildMapper.selectList(
                        new QueryWrapper<DormBuild>().eq("dormbuild_id", x.getDormBuildId()));
        for (DormBuild aa : z) {
            if (!Objects.equals(aa.getId(), x.getId()))
                throw new IllegalArgumentException("楼宇编号已存在");
        }
        for (DormRoom ab :
                roomMapper.selectList(
                        new QueryWrapper<DormRoom>().eq("dormbuild_id", x.getDormBuildId()))) {
            for (String ac : occupants(ab)) {
                if (ac == null || ac.isBlank()) continue;
                Student ad = studentMapper.selectById(ac);
                if (ad == null || !y.equals(ad.getGender() + "宿舍"))
                    throw new IllegalArgumentException("已有住户性别与楼宇类型不符，请先调整住户");
            }
        }
    }
}
