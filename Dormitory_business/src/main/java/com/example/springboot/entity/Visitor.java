package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "visitor")
public class Visitor {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("name")
    private String visitorName;

    @TableField("gender")
    private String gender;

    @TableField("phone_num")
    private String phoneNum;

    @TableField("origin_city")
    private String originCity;

    @TableField("visit_time")
    private String visitTime;

    @TableField("content")
    private String content;

    @TableField("dormbuild_id")
    private Integer dormBuildId;

    @TableField("dormroom_id")
    private Integer dormRoomId;

    @TableField("registrar")
    private String registrar;
}
