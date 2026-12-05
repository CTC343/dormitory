package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.*;
import com.example.springboot.mapper.*;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;

/** Shared allocation rules for applications, approvals and direct assignments. */
@Service
public class HousingPolicy {
    @Resource private DormBuildMapper buildMapper;
    @Resource private StudentMapper studentMapper;
    @Resource private DormRoomMapper roomMapper;

    public String buildingGender(Integer buildId) {
        List<DormBuild> rows = buildMapper.selectList(new QueryWrapper<DormBuild>().eq("dormbuild_id", buildId));
        Set<String> genders = new HashSet<>();
        for (DormBuild row : rows) genders.add(row.getDormBuildDetail());
        if (genders.size() != 1) return null;
        String value = genders.iterator().next();
        if (value == null) return null;
        // Older installations stored descriptions such as “男生宿舍楼，靠近东门”.
        if (value.contains("男") && !value.contains("女")) return "男";
        if (value.contains("女") && !value.contains("男")) return "女";
        return null;
    }

    public void requireEligible(String username, DormRoom room) {
        Student student = studentMapper.selectById(username);
        requireGender(student == null ? null : student.getGender(), room);
    }

    public void requireGender(String gender, DormRoom room) {
        String target = room == null ? null : buildingGender(room.getDormBuildId());
        if (target == null) throw new IllegalArgumentException("目标楼宇尚未明确男女类型，请联系管理员配置");
        if (!target.equals(gender)) throw new IllegalArgumentException("不能申请或入住异性宿舍楼");
    }

    public List<String> occupants(DormRoom room) {
        return Arrays.asList(room.getFirstBed(), room.getSecondBed(), room.getThirdBed(), room.getFourthBed());
    }

    public List<Integer> emptyBeds(DormRoom room) {
        List<Integer> beds = new ArrayList<>();
        List<String> occupants = occupants(room);
        for (int i = 0; i < Math.min(4, room.getMaxCapacity()); i++) {
            if (occupants.get(i) == null || occupants.get(i).isBlank()) beds.add(i + 1);
        }
        return beds;
    }

    public void validateRoom(DormRoom room) {
        if (room.getMaxCapacity() < 1 || room.getMaxCapacity() > 4) throw new IllegalArgumentException("房间容量应为 1～4 人");
        if (buildingGender(room.getDormBuildId()) == null) throw new IllegalArgumentException("请先设置楼宇男女类型");
        Set<String> unique = new HashSet<>();
        int count = 0;
        List<String> occupants = occupants(room);
        for (int i = 0; i < occupants.size(); i++) {
            String username = occupants.get(i);
            if (username == null || username.isBlank()) continue;
            if (i >= room.getMaxCapacity()) throw new IllegalArgumentException("床位超出房间容量");
            if (!unique.add(username)) throw new IllegalArgumentException("同一学生不能占用多个床位");
            requireEligible(username, room);
            QueryWrapper<DormRoom> scope = new QueryWrapper<>();
            scope.ne("dormroom_id", room.getDormRoomId()).and(q -> q.eq("first_bed", username).or().eq("second_bed", username).or().eq("third_bed", username).or().eq("fourth_bed", username));
            if (roomMapper.selectCount(scope) > 0) throw new IllegalArgumentException("该学生已有其他宿舍床位");
            count++;
        }
        room.setCurrentCapacity(count);
    }

    public void validateBuilding(DormBuild build) {
        String type = build.getDormBuildDetail();
        if (!"男宿舍".equals(type) && !"女宿舍".equals(type)) throw new IllegalArgumentException("必须选择男宿舍或女宿舍");
        List<DormBuild> duplicates = buildMapper.selectList(new QueryWrapper<DormBuild>().eq("dormbuild_id", build.getDormBuildId()));
        for (DormBuild existing : duplicates) {
            if (!Objects.equals(existing.getId(), build.getId())) throw new IllegalArgumentException("楼宇编号已存在");
        }
        for (DormRoom room : roomMapper.selectList(new QueryWrapper<DormRoom>().eq("dormbuild_id", build.getDormBuildId()))) {
            for (String username : occupants(room)) {
                if (username == null || username.isBlank()) continue;
                Student student = studentMapper.selectById(username);
                if (student == null || !type.equals(student.getGender() + "宿舍")) throw new IllegalArgumentException("已有住户性别与楼宇类型不符，请先调整住户");
            }
        }
    }
}
