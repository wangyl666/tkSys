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
