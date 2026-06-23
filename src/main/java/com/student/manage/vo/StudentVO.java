package com.student.manage.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StudentVO {

    private String stuId;

    private Integer userId;

    private Integer classId;

    private String realName;

    private Integer sex;

    private String sexName;

    private LocalDate birthday;

    private String address;

    private String phone;

    private String email;

    private LocalDate enrollmentDate;

    private String className;

    private String password;
}
