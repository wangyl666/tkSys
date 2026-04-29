-- 题库管理系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS question_bank DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE question_bank;

-- 科目表
DROP TABLE IF EXISTS `subject`;
CREATE TABLE `subject` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '科目名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '科目描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志（0:未删除，1:已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目表';

-- 题型表
DROP TABLE IF EXISTS `question_type`;
CREATE TABLE `question_type` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '题型名称',
  `code` VARCHAR(50) NOT NULL COMMENT '题型编码',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '题型描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志（0:未删除，1:已删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题型表';

-- 题目表
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `subject_id` BIGINT(20) NOT NULL COMMENT '科目ID',
  `question_type_id` BIGINT(20) NOT NULL COMMENT '题型ID',
  `content` TEXT NOT NULL COMMENT '题目内容',
  `options` TEXT DEFAULT NULL COMMENT '选项（JSON格式）',
  `correct_answer` TEXT DEFAULT NULL COMMENT '正确答案',
  `analysis` TEXT DEFAULT NULL COMMENT '解析',
  `score` INT DEFAULT 1 COMMENT '分值（选择题默认1分，填空题默认2分）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志（0:未删除，1:已删除）',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_question_type_id` (`question_type_id`),
  KEY `idx_content` (`content`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- 初始化题型数据
INSERT INTO `question_type` (`name`, `code`, `description`) VALUES
('单选题', 'SINGLE_CHOICE', '只有一个正确答案的选择题'),
('多选题', 'MULTIPLE_CHOICE', '有多个正确答案的选择题'),
('判断题', 'TRUE_FALSE', '只有对错两个选项的题目'),
('简答题', 'SHORT_ANSWER', '需要用户文字回答的题目'),
('填空题', 'FILL_BLANK', '需要用户填写空白内容的题目');

-- 初始化一些示例科目数据
INSERT INTO `subject` (`name`, `description`) VALUES
('Java', 'Java编程语言相关题目'),
('数学', '数学相关题目'),
('计算机基础', '计算机基础知识相关题目'),
('英语', '英语相关题目');

-- 角色表
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '角色描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(100) DEFAULT NULL COMMENT '昵称',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（0:禁用，1:启用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户角色关联表
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `role_id` BIGINT(20) NOT NULL COMMENT '角色ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 试卷表
DROP TABLE IF EXISTS `exam_paper`;
CREATE TABLE `exam_paper` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL COMMENT '试卷标题',
  `description` VARCHAR(1000) DEFAULT NULL COMMENT '试卷描述',
  `subject_id` BIGINT(20) DEFAULT NULL COMMENT '科目ID',
  `question_type_ids` VARCHAR(500) DEFAULT NULL COMMENT '题型ID（多个用逗号分隔）',
  `total_score` INT DEFAULT 100 COMMENT '总分',
  `duration` INT DEFAULT 60 COMMENT '考试时长（分钟）',
  `pass_score` INT DEFAULT 60 COMMENT '及格分数',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（0:禁用，1:启用）',
  `create_user_id` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_create_user_id` (`create_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷表';

-- 试卷题目关联表
DROP TABLE IF EXISTS `exam_paper_question`;
CREATE TABLE `exam_paper_question` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `exam_paper_id` BIGINT(20) NOT NULL COMMENT '试卷ID',
  `question_id` BIGINT(20) NOT NULL COMMENT '题目ID',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `score` INT DEFAULT 0 COMMENT '题目分数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_paper_question` (`exam_paper_id`, `question_id`),
  KEY `idx_exam_paper_id` (`exam_paper_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷题目关联表';

-- 练习记录表
DROP TABLE IF EXISTS `practice_record`;
CREATE TABLE `practice_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `practice_type` VARCHAR(20) NOT NULL COMMENT '练习类型（EXAM_PAPER:试卷练习，QUESTION_SET:自定义选题）',
  `exam_paper_id` BIGINT(20) DEFAULT NULL COMMENT '试卷ID（试卷练习时使用）',
  `subject_id` BIGINT(20) DEFAULT NULL COMMENT '科目ID（自定义练习时使用）',
  `question_type_id` BIGINT(20) DEFAULT NULL COMMENT '题型ID（自定义练习时使用）',
  `question_count` INT DEFAULT 0 COMMENT '题目总数',
  `correct_count` INT DEFAULT 0 COMMENT '正确数量',
  `score` INT DEFAULT 0 COMMENT '得分',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_exam_paper_id` (`exam_paper_id`),
  KEY `idx_subject_id` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练习记录表';

-- 练习详情表
DROP TABLE IF EXISTS `practice_detail`;
CREATE TABLE `practice_detail` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `practice_record_id` BIGINT(20) NOT NULL COMMENT '练习记录ID',
  `question_id` BIGINT(20) NOT NULL COMMENT '题目ID',
  `user_answer` TEXT DEFAULT NULL COMMENT '用户答案',
  `is_correct` TINYINT(1) DEFAULT 0 COMMENT '是否正确（0:错误，1:正确）',
  `score` INT DEFAULT 0 COMMENT '得分',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_practice_record_id` (`practice_record_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练习详情表';

-- 错题本表
DROP TABLE IF EXISTS `wrong_question`;
CREATE TABLE `wrong_question` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `question_id` BIGINT(20) NOT NULL COMMENT '题目ID',
  `subject_id` BIGINT(20) DEFAULT NULL COMMENT '科目ID',
  `question_type_id` BIGINT(20) DEFAULT NULL COMMENT '题型ID',
  `wrong_count` INT DEFAULT 1 COMMENT '错误次数',
  `last_wrong_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后一次错误时间',
  `is_mastered` TINYINT(1) DEFAULT 0 COMMENT '是否已掌握（0:未掌握，1:已掌握）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_question` (`user_id`, `question_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_is_mastered` (`is_mastered`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题本表';

-- 考试发布表
DROP TABLE IF EXISTS `exam_publish`;
CREATE TABLE `exam_publish` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `exam_paper_id` BIGINT(20) NOT NULL COMMENT '试卷ID',
  `title` VARCHAR(200) NOT NULL COMMENT '考试标题',
  `description` VARCHAR(1000) DEFAULT NULL COMMENT '考试描述',
  `start_time` DATETIME DEFAULT NULL COMMENT '考试开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '考试结束时间',
  `duration` INT DEFAULT 60 COMMENT '考试时长（分钟）',
  `status` TINYINT(1) DEFAULT 0 COMMENT '状态（0:未发布，1:已发布，2:已结束）',
  `publish_user_id` BIGINT(20) NOT NULL COMMENT '发布人ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标志',
  PRIMARY KEY (`id`),
  KEY `idx_exam_paper_id` (`exam_paper_id`),
  KEY `idx_publish_user_id` (`publish_user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试发布表';

-- 学生考试记录表
DROP TABLE IF EXISTS `student_exam_record`;
CREATE TABLE `student_exam_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `exam_publish_id` BIGINT(20) NOT NULL COMMENT '考试发布ID',
  `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
  `question_count` INT DEFAULT 0 COMMENT '题目总数',
  `correct_count` INT DEFAULT 0 COMMENT '正确数量',
  `score` INT DEFAULT 0 COMMENT '得分',
  `total_score` INT DEFAULT 100 COMMENT '总分',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `submit_time` DATETIME DEFAULT NULL COMMENT '提交时间',
  `status` TINYINT(1) DEFAULT 0 COMMENT '状态（0:未开始，1:进行中，2:已提交）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_student` (`exam_publish_id`, `student_id`),
  KEY `idx_exam_publish_id` (`exam_publish_id`),
  KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生考试记录表';

-- 学生考试答案表
DROP TABLE IF EXISTS `student_exam_answer`;
CREATE TABLE `student_exam_answer` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `student_exam_record_id` BIGINT(20) NOT NULL COMMENT '学生考试记录ID',
  `question_id` BIGINT(20) NOT NULL COMMENT '题目ID',
  `user_answer` TEXT DEFAULT NULL COMMENT '用户答案',
  `is_correct` TINYINT(1) DEFAULT 0 COMMENT '是否正确（0:错误，1:正确）',
  `score` INT DEFAULT 0 COMMENT '得分',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_exam_record_id` (`student_exam_record_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生考试答案表';

-- 初始化角色数据
INSERT INTO `role` (`name`, `code`, `description`) VALUES
('管理员', 'ADMIN', '拥有系统全部权限'),
('教师', 'TEACHER', '可以管理题库、创建试卷、发布考试'),
('学生', 'STUDENT', '只能进行答题练习和参加考试');

-- 初始化管理员用户（密码: 123456）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 'admin@example.com', 1);

-- 初始化教师用户（密码: 123456）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `status`) VALUES
('teacher', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张老师', 'teacher@example.com', 1);

-- 初始化学生用户（密码: 123456）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `status`) VALUES
('student', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张三', 'student@example.com', 1);

-- 分配角色
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3);
