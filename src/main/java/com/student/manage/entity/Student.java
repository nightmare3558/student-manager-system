package com.student.manage.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("student")
public class Student {

    @TableId("stu_id")
    private String stuId;

    @TableField("user_id")
    private Integer userId;

    @TableField("class_id")
    private Integer classId;

    @TableField("sex")
    private Integer sex;

    @TableField("birthday")
    private LocalDate birthday;

    @TableField("address")
    private String address;

    @TableField("phone")
    private String phone;

    @TableField("enrollment_date")
    private LocalDate enrollmentDate;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
