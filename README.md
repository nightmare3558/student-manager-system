# 学生管理系统 (Student Management System)

基于 SpringBoot + Thymeleaf + MySQL 的多角色学生管理系统，支持管理员、教师、学生三级权限分离，覆盖班级、学生、教师、成绩、公告全生命周期管理。

![License](https://img.shields.io/badge/License-MIT-green.svg)
![SpringBoot](https://img.shields.io/badge/SpringBoot-2.7.15-brightgreen.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)
![Java](https://img.shields.io/badge/Java-1.8-orange.svg)

---

## 📋 项目简介

本项目是一个完整的学生管理系统，采用经典的 B/S 架构，前后端分离（服务端渲染模式），适合作为毕业设计项目或 Java Web 学习入门项目。

### 核心特性

- **三级权限隔离**：管理员、教师、学生三种角色，菜单与数据权限完全隔离
- **完整业务闭环**：学生、教师、班级、成绩、公告五大核心模块
- **数据可视化**：ECharts 图表展示成绩统计分析
- **Excel 导入导出**：支持学生信息、成绩的批量导入导出
- **密码加密存储**：MD5 加密保护用户密码安全
- **操作便捷**：Layui 前端框架，界面简洁美观

---

## 🛠 技术栈

| 分层 | 技术选型 | 版本 | 用途 |
|------|---------|------|------|
| 后端框架 | Spring Boot | 2.7.15 | 后端基础框架 |
| ORM框架 | MyBatis-Plus | 3.5.3.1 | 数据库操作 |
| 模板引擎 | Thymeleaf | 3.0.x | 页面渲染 |
| 前端UI | Layui | 2.8.x | 后台界面框架 |
| 图表库 | ECharts | 5.4.x | 数据可视化 |
| 数据库 | MySQL | 8.0+ | 数据存储 |
| 工具库 | Hutool | 5.8.20 | 通用工具类 |
| Excel处理 | Apache POI | 5.2.3 | Excel导入导出 |
| 构建工具 | Maven | 3.x | 项目构建 |

---

## 📁 项目结构

```
student-manage/
├── sql/                        # 数据库脚本
│   └── init.sql                # 数据库初始化脚本（含测试数据）
├── doc/                        # 项目文档
│   └── screenshots/            # 项目截图
├── src/
│   └── main/
│       ├── java/
│       │   └── com/student/manage/
│       │       ├── StudentManageApplication.java    # 启动类
│       │       ├── common/                         # 通用类
│       │       │   ├── Result.java                 # 统一返回结果
│       │       │   └── ResultCode.java             # 状态码枚举
│       │       ├── config/                         # 配置类
│       │       │   ├── MybatisPlusConfig.java      # MyBatis-Plus配置
│       │       │   ├── WebMvcConfig.java           # Web MVC配置
│       │       │   └── GlobalExceptionHandler.java # 全局异常处理
│       │       ├── entity/                         # 实体类
│       │       │   ├── SysUser.java
│       │       │   ├── Clazz.java
│       │       │   ├── Student.java
│       │       │   ├── Teacher.java
│       │       │   ├── Score.java
│       │       │   ├── Notice.java
│       │       │   └── TeacherClass.java
│       │       ├── mapper/                         # Mapper层
│       │       ├── service/                        # Service接口
│       │       │   └── impl/                       # Service实现
│       │       ├── controller/                     # Controller层
│       │       ├── interceptor/                    # 拦截器
│       │       │   └── LoginInterceptor.java       # 登录拦截器
│       │       └── util/                           # 工具类
│       └── resources/
│           ├── templates/                          # Thymeleaf模板
│           │   ├── common/                         # 公共片段
│           │   ├── login.html                      # 登录页
│           │   ├── index.html                      # 首页
│           │   ├── student/                        # 学生管理
│           │   ├── teacher/                        # 教师管理
│           │   ├── clazz/                          # 班级管理
│           │   ├── score/                          # 成绩管理
│           │   ├── notice/                         # 公告管理
│           │   └── user/                           # 个人中心
│           ├── application.yml                     # 本地配置（不上传）
│           └── application-template.yml            # 配置模板
├── pom.xml
├── .gitignore
├── LICENSE
├── CHANGELOG.md
└── README.md
```

---

## 🚀 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- IDE（推荐 IntelliJ IDEA）

### 部署步骤

#### 1. 克隆项目

```bash
git clone https://github.com/your-username/student-management-system-springboot.git
cd student-management-system-springboot
```

#### 2. 导入数据库

- 使用 MySQL Workbench 或 Navicat 连接 MySQL
- 执行 `sql/init.sql` 脚本，自动创建数据库和数据表并导入测试数据

#### 3. 修改配置

复制 `src/main/resources/application-template.yml` 为 `application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_manage_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: your_mysql_username    # 改为你的MySQL账号
    password: your_mysql_password    # 改为你的MySQL密码
```

#### 4. 启动项目

**方式一：IDEA 启动**
- 用 IDEA 打开项目，等待 Maven 依赖下载完成
- 运行 `StudentManageApplication.java` 主类

**方式二：命令行启动**
```bash
mvn clean package
java -jar target/student-manage-1.0.0.jar
```

#### 5. 访问系统

打开浏览器访问：http://localhost:8080

### 测试账号

| 角色 | 账号 | 密码 | 权限说明 |
|------|------|------|---------|
| 管理员 | admin | 123456 | 全部菜单、全部数据权限 |
| 教师 | tea001 | 123456 | 学生管理、成绩管理、公告管理 |
| 学生 | stu001 | 123456 | 个人信息、我的成绩、公告查看 |

---

## 📊 功能模块

### 1. 登录模块
- 账号密码登录
- 角色选择（自动匹配）
- 登录拦截与权限校验

### 2. 学生管理
- 学生信息的增删改查
- 按学号/姓名模糊搜索
- 按班级筛选
- 分页显示
- Excel 批量导入导出

### 3. 教师管理
- 教师信息的增删改查
- 按工号/姓名搜索
- 授课科目管理

### 4. 班级管理
- 班级信息的增删改查
- 年级筛选
- 班级人数统计

### 5. 成绩管理
- 成绩录入与修改
- 按学生/科目查询
- 成绩统计分析（ECharts 图表）
- 班级平均分、最高分、最低分统计

### 6. 公告管理
- 公告发布与管理
- 公告分类（系统公告、班级通知、活动通知）
- 公告详情查看

### 7. 个人中心
- 个人信息修改
- 密码修改

---

## 🔒 安全设计

1. **登录拦截**：所有业务页面需登录后访问，未登录自动跳转登录页
2. **角色权限**：按角色控制菜单显示，后端二次校验防止越权访问
3. **密码加密**：用户密码使用 MD5 加密存储，不保存明文
4. **参数校验**：前后端双重参数校验，防止非法输入

---

## 📸 项目截图

### 登录页
![登录页](doc/screenshots/login.png)

### 系统首页
![首页](doc/screenshots/index.png)

### 学生管理
![学生管理](doc/screenshots/student.png)

### 成绩统计
![成绩统计](doc/screenshots/score-stats.png)

> 注：截图请自行补充到 `doc/screenshots/` 目录。

---

## 📝 更新日志

详见 [CHANGELOG.md](CHANGELOG.md)

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建新分支：`git checkout -b feature/xxx`
3. 提交更改：`git commit -m 'Add some feature'`
4. 推送分支：`git push origin feature/xxx`
5. 提交 PR

---

## 📄 开源协议

本项目采用 [MIT License](LICENSE) 开源协议，可自由使用、修改、分发，但需保留版权声明。

---

## 💡 后续优化方向

- [ ] 集成 Swagger 接口文档
- [ ] 增加操作日志记录
- [ ] 集成 Redis 缓存
- [ ] 编写 Dockerfile 支持容器化部署
- [ ] 增加文件上传功能（头像、附件等）
- [ ] 接入 Spring Security 权限框架
- [ ] 前端改为 Vue 前后端分离版本

---

## 📧 联系方式

如有问题或建议，欢迎提交 Issue 交流！

如果本项目对你有帮助，欢迎 ⭐ Star 支持一下~
