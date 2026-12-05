package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.AdjustRoom;
import com.example.springboot.mapper.AdjustRoomMapper;
import com.example.springboot.service.AdjustRoomService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class AdjustRoomServiceImpl extends ServiceImpl<AdjustRoomMapper, AdjustRoom>
        implements AdjustRoomService {
    @Resource private AdjustRoomMapper adjustRoomMapper;

    @Override
    public int addApply(AdjustRoom a) {
        int b = adjustRoomMapper.insert(a);
        return b;
    }

    @Override
    public Page find(Integer c, Integer d, String e) {
        Page f = new Page<>(c, d);
        QueryWrapper<AdjustRoom> qw = new QueryWrapper<>();
        qw.like("username", e);
        Page g = adjustRoomMapper.selectPage(f, qw);
        return g;
    }

    @Override
    public Page findByDormBuild(Integer h, Integer j, String k, Integer l) {
        Page m = new Page<>(h, j);
        QueryWrapper<AdjustRoom> qw = new QueryWrapper<>();
        qw.like("username", k)
                .inSql(
                        "currentroom_id",
                        "SELECT dormroom_id FROM dorm_room WHERE dormbuild_id = " + l);
        return adjustRoomMapper.selectPage(m, qw);
    }

    @Override
    public int deleteAdjustment(Integer id) {
        int i = adjustRoomMapper.deleteById(id);
        return i;
    }

    @Override
    public int updateApply(AdjustRoom n) {
        int i = adjustRoomMapper.updateById(n);
        return i;
    }
}
