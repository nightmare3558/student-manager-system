package com.student.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("teacher_class")
public class TeacherClass {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("tea_id")
    private String teaId;

    @TableField("class_id")
    private Integer classId;

    @TableField("subject")
    private String subject;
}
