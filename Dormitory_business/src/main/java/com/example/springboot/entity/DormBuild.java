package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "dorm_build")
public class DormBuild {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("dormbuild_id")
    private int dormBuildId;

    @TableField("dormbuild_name")
    private String dormBuildName;

    @TableField("dormbuild_detail")
    private String dormBuildDetail;
}
