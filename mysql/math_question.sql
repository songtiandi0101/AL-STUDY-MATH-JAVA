/*
 Navicat Premium Data Transfer

 Source Server         : test
 Source Server Type    : MySQL
 Source Server Version : 80046
 Source Host           : localhost:3306
 Source Schema         : al_study_math

 Target Server Type    : MySQL
 Target Server Version : 80046
 File Encoding         : 65001

 Date: 09/12/2026 00:41:22
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for math_question
-- ----------------------------
DROP TABLE IF EXISTS `math_question`;
CREATE TABLE `math_question`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `question_type` tinyint NOT NULL COMMENT '题型:1单选,2多选,3填空,4解答,5判断',
  `grade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学段年级',
  `difficulty` tinyint NULL DEFAULT NULL COMMENT '难度: 1-5星',
  `has_image` tinyint NOT NULL DEFAULT 0 COMMENT '是否有图: 0无图, 1有图',
  `image_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'MinIO对象路径',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '题干内容(支持Markdown/LaTeX)',
  `options` json NULL COMMENT '选项数据(JSON数组，如[{\"label\":\"A\",\"content\":\"...\",\"isCorrect\":1}])',
  `source` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '题目来源',
  `is_published` tinyint NOT NULL DEFAULT 0 COMMENT '发布状态: 0草稿, 1已发布',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '题目主表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
