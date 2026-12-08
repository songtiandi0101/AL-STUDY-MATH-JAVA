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

 Date: 09/12/2026 00:41:30
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for math_question_analysis
-- ----------------------------
DROP TABLE IF EXISTS `math_question_analysis`;
CREATE TABLE `math_question_analysis`  (
  `question_id` bigint NOT NULL COMMENT '关联的主表题目ID',
  `answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '标准答案',
  `analysis` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '答案解析步骤',
  `hints` json NULL COMMENT '解题思路(JSON数组)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`question_id`) USING BTREE,
  CONSTRAINT `fk_analysis_question` FOREIGN KEY (`question_id`) REFERENCES `math_question` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '题目答案解析表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of math_question_analysis
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
