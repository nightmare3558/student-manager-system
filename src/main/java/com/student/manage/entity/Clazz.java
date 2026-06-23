package com.student.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("clazz")
public class Clazz {

    @TableId(value = "class_id", type = IdType.AUTO)
    private Integer classId;

    @TableField("class_name")
    private String className;

    @TableField("grade")
    private String grade;

    @TableField("head_teacher")
    private String headTeacher;

    @TableField("student_count")
    private Integer studentCount;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
