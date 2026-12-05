package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.DormBuild;
import com.example.springboot.mapper.DormBuildMapper;
import com.example.springboot.service.DormBuildService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

@Service
public class DormBuildImpl extends ServiceImpl<DormBuildMapper, DormBuild>
        implements DormBuildService {
    @Resource private DormBuildMapper dormBuildMapper;

    @Override
    public int addNewBuilding(DormBuild a) {
        int b = dormBuildMapper.insert(a);
        return b;
    }

    @Override
    public Page find(Integer c, Integer d, String e) {
        Page f = new Page<>(c, d);
        QueryWrapper<DormBuild> qw = new QueryWrapper<>();
        qw.like("DormBuild_id", e);
        Page g = dormBuildMapper.selectPage(f, qw);
        return g;
    }

    @Override
    public int updateNewBuilding(DormBuild h) {
        int i = dormBuildMapper.updateById(h);
        return i;
    }

    @Override
    public int deleteBuilding(Integer id) {
        int i = dormBuildMapper.deleteById(id);
        return i;
    }

    @Override
    public List<DormBuild> getBuildingId() {
        QueryWrapper<DormBuild> qw = new QueryWrapper<>();
        qw.select("dormbuild_id", "MAX(dormbuild_name) AS dormbuild_name")
                .groupBy("dormbuild_id")
                .orderByAsc("dormbuild_id");
        List<DormBuild> j = dormBuildMapper.selectList(qw);
        return j;
    }
}
