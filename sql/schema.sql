-- =====================================================================
-- 大学成绩管理系统 数据库建表脚本
-- MySQL 8.x / utf8mb4
-- 数据库：grade_db
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS grade_db;
CREATE DATABASE grade_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE grade_db;

SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------
-- 1. 系统用户表 sys_user（管理员/教师/学生统一登录账号）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    username     VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password     VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
    real_name    VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    role         VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN-管理员，TEACHER-教师，STUDENT-学生',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='系统用户表';

-- ---------------------------------------------------------------------
-- 2. 专业表 major
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS major;
CREATE TABLE major (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    major_code  VARCHAR(20)  NOT NULL COMMENT '专业代码',
    major_name  VARCHAR(50)  NOT NULL COMMENT '专业名称',
    department  VARCHAR(50)  NOT NULL DEFAULT '信息工程学院' COMMENT '所属院系',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (major_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='专业表';

-- ---------------------------------------------------------------------
-- 3. 班级表 clazz
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS clazz;
CREATE TABLE clazz (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    class_name  VARCHAR(50)  NOT NULL COMMENT '班级名称',
    grade       VARCHAR(10)  NOT NULL COMMENT '年级，如 2024',
    major_id    BIGINT UNSIGNED NOT NULL COMMENT '所属专业ID',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_class_name (class_name),
    KEY idx_clazz_major (major_id),
    CONSTRAINT fk_clazz_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='班级表';

-- ---------------------------------------------------------------------
-- 4. 教师表 teacher
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS teacher;
CREATE TABLE teacher (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT UNSIGNED NOT NULL COMMENT '关联系统用户ID',
    teacher_no  VARCHAR(20)  NOT NULL COMMENT '工号',
    name        VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)   NOT NULL DEFAULT '男' COMMENT '性别',
    title       VARCHAR(20)  NOT NULL DEFAULT '讲师' COMMENT '职称：教授/副教授/讲师/助教',
    department  VARCHAR(50)  NOT NULL DEFAULT '信息工程学院' COMMENT '所属院系',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_no (teacher_no),
    UNIQUE KEY uk_teacher_user (user_id),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='教师信息表';

-- ---------------------------------------------------------------------
-- 5. 学生表 student
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS student;
CREATE TABLE student (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id         BIGINT UNSIGNED NOT NULL COMMENT '关联系统用户ID',
    student_no      VARCHAR(20)  NOT NULL COMMENT '学号',
    name            VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender          VARCHAR(4)   NOT NULL DEFAULT '男' COMMENT '性别',
    major_id        BIGINT UNSIGNED NOT NULL COMMENT '所属专业ID',
    class_id        BIGINT UNSIGNED NOT NULL COMMENT '所属班级ID',
    enrollment_year INT          NOT NULL COMMENT '入学年份',
    phone           VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    UNIQUE KEY uk_student_user (user_id),
    KEY idx_student_major (major_id),
    KEY idx_student_class (class_id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES major (id),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES clazz (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='学生信息表';

-- ---------------------------------------------------------------------
-- 6. 课程表 course
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS course;
CREATE TABLE course (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_no   VARCHAR(20)   NOT NULL COMMENT '课程编号',
    course_name VARCHAR(80)   NOT NULL COMMENT '课程名称',
    credit      DECIMAL(3,1)  NOT NULL DEFAULT 3.0 COMMENT '学分',
    hours       INT           NOT NULL DEFAULT 48 COMMENT '学时',
    course_type VARCHAR(10)   NOT NULL DEFAULT '必修' COMMENT '课程性质：必修/选修',
    major_id    BIGINT UNSIGNED DEFAULT NULL COMMENT '开课专业ID，NULL 表示公共课程',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_no (course_no),
    KEY idx_course_major (major_id),
    CONSTRAINT fk_course_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='课程表';

-- ---------------------------------------------------------------------
-- 7. 开课/授课安排表 teaching（某学期某教师对某班开设的一门课）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS teaching;
CREATE TABLE teaching (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_id     BIGINT UNSIGNED NOT NULL COMMENT '课程ID',
    teacher_id    BIGINT UNSIGNED NOT NULL COMMENT '授课教师ID',
    class_id      BIGINT UNSIGNED DEFAULT NULL COMMENT '上课班级ID；NULL 表示跨班公选课',
    semester      VARCHAR(20)  NOT NULL COMMENT '学期，如 2026-2027-1',
    classroom     VARCHAR(30)  DEFAULT NULL COMMENT '上课教室',
    schedule_time VARCHAR(50)  DEFAULT NULL COMMENT '上课时间，如 周一第1-2节',
    capacity      INT          NOT NULL DEFAULT 60 COMMENT '选课容量',
    usual_weight  INT          NOT NULL DEFAULT 30 COMMENT '平时成绩占比(%)',
    exam_weight   INT          NOT NULL DEFAULT 70 COMMENT '期末成绩占比(%)',
    score_status  TINYINT      NOT NULL DEFAULT 0 COMMENT '成绩状态：0-未提交，1-已提交锁定',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_teaching_course (course_id),
    KEY idx_teaching_teacher (teacher_id),
    KEY idx_teaching_class (class_id),
    KEY idx_teaching_semester (semester),
    CONSTRAINT fk_teaching_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_teaching_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_teaching_class FOREIGN KEY (class_id) REFERENCES clazz (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='开课授课安排表';

-- ---------------------------------------------------------------------
-- 8. 选课与成绩表 enrollment
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS enrollment;
CREATE TABLE enrollment (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    teaching_id  BIGINT UNSIGNED NOT NULL COMMENT '授课安排ID',
    student_id   BIGINT UNSIGNED NOT NULL COMMENT '学生ID',
    usual_score  DECIMAL(5,2) DEFAULT NULL COMMENT '平时成绩',
    exam_score   DECIMAL(5,2) DEFAULT NULL COMMENT '期末成绩',
    total_score  DECIMAL(5,2) DEFAULT NULL COMMENT '总评成绩',
    grade_point  DECIMAL(3,2) DEFAULT NULL COMMENT '绩点',
    grade_level  VARCHAR(10)  DEFAULT NULL COMMENT '等级：优秀/良好/中等/及格/不及格',
    select_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    score_time   DATETIME     DEFAULT NULL COMMENT '成绩录入时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teaching_student (teaching_id, student_id),
    KEY idx_enroll_student (student_id),
    CONSTRAINT fk_enroll_teaching FOREIGN KEY (teaching_id) REFERENCES teaching (id),
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='选课及成绩表';

SET FOREIGN_KEY_CHECKS = 1;
