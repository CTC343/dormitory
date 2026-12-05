package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "large_item_record")
public class LargeItemRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("student_username")
    private String studentUsername;

    @TableField("student_name")
    private String studentName;

    @TableField("dormbuild_id")
    private Integer dormBuildId;

    @TableField("dormroom_id")
    private Integer dormRoomId;

    @TableField("item_name")
    private String itemName;

    @TableField("direction")
    private String direction;

    @TableField("register_time")
    private String registerTime;

    @TableField("registrar")
    private String registrar;

    @TableField("remark")
    private String remark;
}
