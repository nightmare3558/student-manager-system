package com.student.manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("score")
public class Score {

    @TableId(value = "score_id", type = IdType.AUTO)
    private Integer scoreId;

    @TableField("stu_id")
    private String stuId;

    @TableField("subject")
    private String subject;

    @TableField("score")
    private BigDecimal score;

    @TableField("semester")
    private String semester;

    @TableField("exam_type")
    private String examType;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
