package com.student.manage.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ScoreVO {

    private Integer scoreId;

    private String stuId;

    private String realName;

    private String className;

    private String subject;

    private BigDecimal score;

    private String semester;

    private String examType;
}
