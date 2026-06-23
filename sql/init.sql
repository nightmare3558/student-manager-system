-- =====================================================
-- 学生管理系统 数据库初始化脚本
-- 数据库版本: MySQL 8.0+
-- 字符集: utf8mb4
-- 创建日期: 2026-06-23
-- =====================================================

CREATE DATABASE IF NOT EXISTS `student_manage_db`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `student_manage_db`;

-- =====================================================
-- 1. 系统用户表
-- =====================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    `password`    VARCHAR(100) NOT NULL DEFAULT 'e10adc3949ba59abbe56e057f20f883e' COMMENT '登录密码(MD5加密)',
    `real_name`   VARCHAR(30)  NOT NULL COMMENT '真实姓名',
    `role`        TINYINT      NOT NULL COMMENT '角色: 1-管理员 2-教师 3-学生',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1-正常 0-禁用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- =====================================================
-- 2. 班级表
-- =====================================================
DROP TABLE IF EXISTS `clazz`;
CREATE TABLE `clazz` (
    `class_id`    INT          NOT NULL AUTO_INCREMENT COMMENT '班级ID',
    `class_name`  VARCHAR(50)  NOT NULL COMMENT '班级名称',
    `grade`       VARCHAR(20)  NOT NULL COMMENT '年级',
    `head_teacher` VARCHAR(50) DEFAULT NULL COMMENT '班主任',
    `student_count` INT        DEFAULT 0 COMMENT '学生人数',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`class_id`),
    KEY `idx_grade` (`grade`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级表';

-- =====================================================
-- 3. 学生信息表
-- =====================================================
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student` (
    `stu_id`      VARCHAR(20)  NOT NULL COMMENT '学号',
    `user_id`     INT          NOT NULL COMMENT '关联用户ID',
    `class_id`    INT          NOT NULL COMMENT '班级ID',
    `sex`         TINYINT      DEFAULT NULL COMMENT '性别: 1-男 2-女',
    `birthday`    DATE         DEFAULT NULL COMMENT '出生日期',
    `address`     VARCHAR(255) DEFAULT NULL COMMENT '家庭住址',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `enrollment_date` DATE    DEFAULT NULL COMMENT '入学日期',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`stu_id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_class_id` (`class_id`),
    CONSTRAINT `fk_student_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_student_class` FOREIGN KEY (`class_id`) REFERENCES `clazz` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生信息表';

-- =====================================================
-- 4. 教师信息表
-- =====================================================
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher` (
    `tea_id`      VARCHAR(20)  NOT NULL COMMENT '教师工号',
    `user_id`     INT          NOT NULL COMMENT '关联用户ID',
    `subject`     VARCHAR(50)  DEFAULT NULL COMMENT '授课科目',
    `title`       VARCHAR(30)  DEFAULT NULL COMMENT '职称',
    `sex`         TINYINT      DEFAULT NULL COMMENT '性别: 1-男 2-女',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`tea_id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    CONSTRAINT `fk_teacher_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师表';

-- =====================================================
-- 5. 成绩表
-- =====================================================
DROP TABLE IF EXISTS `score`;
CREATE TABLE `score` (
    `score_id`    INT           NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    `stu_id`      VARCHAR(20)   NOT NULL COMMENT '学号',
    `subject`     VARCHAR(50)   NOT NULL COMMENT '科目',
    `score`       DECIMAL(5,1)  NOT NULL COMMENT '分数',
    `semester`    VARCHAR(30)   DEFAULT NULL COMMENT '学期',
    `exam_type`   VARCHAR(30)   DEFAULT NULL COMMENT '考试类型: 期中 期末 平时',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`score_id`),
    KEY `idx_stu_id` (`stu_id`),
    KEY `idx_subject` (`subject`),
    CONSTRAINT `fk_score_student` FOREIGN KEY (`stu_id`) REFERENCES `student` (`stu_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成绩表';

-- =====================================================
-- 6. 公告表
-- =====================================================
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
    `notice_id`   INT          NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title`       VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content`     TEXT         NOT NULL COMMENT '公告内容',
    `author_id`   INT          NOT NULL COMMENT '发布人ID',
    `author_name` VARCHAR(50)  NOT NULL COMMENT '发布人姓名',
    `type`        TINYINT      NOT NULL DEFAULT 1 COMMENT '类型: 1-系统公告 2-班级通知 3-活动通知',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1-发布 0-草稿',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`notice_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- =====================================================
-- 7. 教师班级关联表（多对多）
-- =====================================================
DROP TABLE IF EXISTS `teacher_class`;
CREATE TABLE `teacher_class` (
    `id`        INT         NOT NULL AUTO_INCREMENT,
    `tea_id`    VARCHAR(20) NOT NULL COMMENT '教师工号',
    `class_id`  INT         NOT NULL COMMENT '班级ID',
    `subject`   VARCHAR(50) DEFAULT NULL COMMENT '授课科目',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tea_class` (`tea_id`, `class_id`, `subject`),
    KEY `idx_tea_id` (`tea_id`),
    KEY `idx_class_id` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师班级关联表';

-- =====================================================
-- 初始化测试数据
-- =====================================================

-- 系统用户数据
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `role`, `phone`, `email`) VALUES
(1, 'admin',  'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 1, '13800138000', 'admin@example.com'),
(2, 'tea001', 'e10adc3949ba59abbe56e057f20f883e', '张老师',   2, '13800138001', 'zhang@example.com'),
(3, 'tea002', 'e10adc3949ba59abbe56e057f20f883e', '李老师',   2, '13800138002', 'li@example.com'),
(4, 'tea003', 'e10adc3949ba59abbe56e057f20f883e', '王老师',   2, '13800138003', 'wang@example.com'),
(5, 'stu001', 'e10adc3949ba59abbe56e057f20f883e', '张三',     3, '13900139001', 'zhangsan@example.com'),
(6, 'stu002', 'e10adc3949ba59abbe56e057f20f883e', '李四',     3, '13900139002', 'lisi@example.com'),
(7, 'stu003', 'e10adc3949ba59abbe56e057f20f883e', '王五',     3, '13900139003', 'wangwu@example.com'),
(8, 'stu004', 'e10adc3949ba59abbe56e057f20f883e', '赵六',     3, '13900139004', 'zhaoliu@example.com'),
(9, 'stu005', 'e10adc3949ba59abbe56e057f20f883e', '陈七',     3, '13900139005', 'chenqi@example.com'),
(10, 'stu006', 'e10adc3949ba59abbe56e057f20f883e', '周八',    3, '13900139006', 'zhouba@example.com');

-- 班级数据
INSERT INTO `clazz` (`class_id`, `class_name`, `grade`, `head_teacher`, `student_count`) VALUES
(1, '计算机科学与技术1班', '2024级', '张老师', 6),
(2, '计算机科学与技术2班', '2024级', '李老师', 0),
(3, '软件工程1班',       '2023级', '王老师', 0);

-- 教师数据
INSERT INTO `teacher` (`tea_id`, `user_id`, `subject`, `title`, `sex`, `phone`, `email`) VALUES
('T001', 2, '高等数学', '讲师',   1, '13800138001', 'zhang@example.com'),
('T002', 3, 'Java程序设计', '副教授', 2, '13800138002', 'li@example.com'),
('T003', 4, '数据结构', '讲师',   1, '13800138003', 'wang@example.com');

-- 教师班级关联
INSERT INTO `teacher_class` (`tea_id`, `class_id`, `subject`) VALUES
('T001', 1, '高等数学'),
('T001', 2, '高等数学'),
('T002', 1, 'Java程序设计'),
('T002', 3, 'Java程序设计'),
('T003', 1, '数据结构'),
('T003', 2, '数据结构');

-- 学生数据
INSERT INTO `student` (`stu_id`, `user_id`, `class_id`, `sex`, `birthday`, `address`, `phone`, `enrollment_date`) VALUES
('2024001', 5,  1, 1, '2002-03-15', '北京市朝阳区',   '13900139001', '2024-09-01'),
('2024002', 6,  1, 1, '2002-05-20', '上海市浦东新区', '13900139002', '2024-09-01'),
('2024003', 7,  1, 2, '2002-07-10', '广州市天河区',   '13900139003', '2024-09-01'),
('2024004', 8,  1, 1, '2002-09-05', '深圳市南山区',   '13900139004', '2024-09-01'),
('2024005', 9,  1, 2, '2002-12-12', '杭州市西湖区',   '13900139005', '2024-09-01'),
('2024006', 10, 1, 1, '2003-01-18', '成都市武侯区',   '13900139006', '2024-09-01');

-- 成绩数据
INSERT INTO `score` (`stu_id`, `subject`, `score`, `semester`, `exam_type`) VALUES
('2024001', '高等数学',     85.5, '2024-2025第一学期', '期中'),
('2024001', 'Java程序设计', 92.0, '2024-2025第一学期', '期中'),
('2024001', '数据结构',     78.0, '2024-2025第一学期', '期中'),
('2024002', '高等数学',     90.0, '2024-2025第一学期', '期中'),
('2024002', 'Java程序设计', 88.5, '2024-2025第一学期', '期中'),
('2024002', '数据结构',     95.0, '2024-2025第一学期', '期中'),
('2024003', '高等数学',     72.5, '2024-2025第一学期', '期中'),
('2024003', 'Java程序设计', 85.0, '2024-2025第一学期', '期中'),
('2024003', '数据结构',     68.0, '2024-2025第一学期', '期中'),
('2024004', '高等数学',     88.0, '2024-2025第一学期', '期中'),
('2024004', 'Java程序设计', 76.5, '2024-2025第一学期', '期中'),
('2024004', '数据结构',     90.0, '2024-2025第一学期', '期中'),
('2024005', '高等数学',     95.5, '2024-2025第一学期', '期中'),
('2024005', 'Java程序设计', 91.0, '2024-2025第一学期', '期中'),
('2024005', '数据结构',     87.5, '2024-2025第一学期', '期中'),
('2024006', '高等数学',     65.0, '2024-2025第一学期', '期中'),
('2024006', 'Java程序设计', 70.5, '2024-2025第一学期', '期中'),
('2024006', '数据结构',     73.0, '2024-2025第一学期', '期中');

-- 公告数据
INSERT INTO `notice` (`title`, `content`, `author_id`, `author_name`, `type`, `status`) VALUES
('欢迎使用学生管理系统', '欢迎各位老师和同学使用学生管理系统，本系统支持学生信息管理、成绩管理、班级管理等功能。如有问题请联系管理员。', 1, '系统管理员', 1, 1),
('期中考试安排通知', '各位同学请注意，期中考试将于下周一开始，请大家做好复习准备。考试时间和地点详见教务系统通知。', 2, '张老师', 2, 1),
('校园文化节活动通知', '一年一度的校园文化节即将开幕，欢迎各位同学积极参与各项活动，展示自我风采！', 1, '系统管理员', 3, 1);
