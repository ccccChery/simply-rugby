/*
 Navicat Premium Dump SQL

 Source Server         : mysql-1
 Source Server Type    : MySQL
 Source Server Version : 80040 (8.0.40)
 Source Host           : localhost:3306
 Source Schema         : yf_db

 Target Server Type    : MySQL
 Target Server Version : 80040 (8.0.40)
 File Encoding         : 65001

 Date: 24/04/2026 17:47:08
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for assessment_items
-- ----------------------------
DROP TABLE IF EXISTS `assessment_items`;
CREATE TABLE `assessment_items`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL,
  `skill_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `skill_item` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `score` int NULL DEFAULT NULL,
  `comments` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_assessment_item`(`session_id` ASC, `skill_type` ASC, `skill_item` ASC) USING BTREE,
  CONSTRAINT `fk_assessment_items_session` FOREIGN KEY (`session_id`) REFERENCES `assessment_sessions` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 78 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of assessment_items
-- ----------------------------
INSERT INTO `assessment_items` VALUES (1, 2041190192891375618, 'PASSING', 'STANDARD', 4, '12');
INSERT INTO `assessment_items` VALUES (2, 9100000000000000001, 'PASSING', 'STANDARD', 4, NULL);
INSERT INTO `assessment_items` VALUES (3, 9100000000000000002, 'PASSING', 'STANDARD', 5, NULL);
INSERT INTO `assessment_items` VALUES (4, 9100000000000000003, 'PASSING', 'STANDARD', 3, NULL);
INSERT INTO `assessment_items` VALUES (5, 9100000000000000004, 'PASSING', 'STANDARD', 4, NULL);
INSERT INTO `assessment_items` VALUES (6, 9100000000000000005, 'PASSING', 'STANDARD', 3, NULL);
INSERT INTO `assessment_items` VALUES (7, 9100000000000000006, 'PASSING', 'STANDARD', 4, NULL);
INSERT INTO `assessment_items` VALUES (8, 2041190192891375618, 'PASSING', 'SPIN', 1, '12');
INSERT INTO `assessment_items` VALUES (9, 9100000000000000001, 'PASSING', 'SPIN', 5, NULL);
INSERT INTO `assessment_items` VALUES (10, 9100000000000000002, 'PASSING', 'SPIN', 5, NULL);
INSERT INTO `assessment_items` VALUES (11, 9100000000000000003, 'PASSING', 'SPIN', 3, NULL);
INSERT INTO `assessment_items` VALUES (12, 9100000000000000004, 'PASSING', 'SPIN', 4, NULL);
INSERT INTO `assessment_items` VALUES (13, 9100000000000000005, 'PASSING', 'SPIN', 4, NULL);
INSERT INTO `assessment_items` VALUES (14, 9100000000000000006, 'PASSING', 'SPIN', 4, NULL);
INSERT INTO `assessment_items` VALUES (15, 2041190192891375618, 'PASSING', 'POP', 2, '12');
INSERT INTO `assessment_items` VALUES (16, 9100000000000000001, 'PASSING', 'POP', 4, NULL);
INSERT INTO `assessment_items` VALUES (17, 9100000000000000002, 'PASSING', 'POP', 4, NULL);
INSERT INTO `assessment_items` VALUES (18, 9100000000000000003, 'PASSING', 'POP', 2, NULL);
INSERT INTO `assessment_items` VALUES (19, 9100000000000000004, 'PASSING', 'POP', 3, NULL);
INSERT INTO `assessment_items` VALUES (20, 9100000000000000005, 'PASSING', 'POP', 3, NULL);
INSERT INTO `assessment_items` VALUES (21, 9100000000000000006, 'PASSING', 'POP', 4, NULL);
INSERT INTO `assessment_items` VALUES (22, 2041190192891375618, 'TACKLING', 'FRONT', 2, '32');
INSERT INTO `assessment_items` VALUES (23, 9100000000000000001, 'TACKLING', 'FRONT', 4, NULL);
INSERT INTO `assessment_items` VALUES (24, 9100000000000000002, 'TACKLING', 'FRONT', 5, NULL);
INSERT INTO `assessment_items` VALUES (25, 9100000000000000003, 'TACKLING', 'FRONT', 3, NULL);
INSERT INTO `assessment_items` VALUES (26, 9100000000000000004, 'TACKLING', 'FRONT', 4, NULL);
INSERT INTO `assessment_items` VALUES (27, 9100000000000000005, 'TACKLING', 'FRONT', 3, NULL);
INSERT INTO `assessment_items` VALUES (28, 9100000000000000006, 'TACKLING', 'FRONT', 4, NULL);
INSERT INTO `assessment_items` VALUES (29, 2041190192891375618, 'TACKLING', 'REAR', 4, '32');
INSERT INTO `assessment_items` VALUES (30, 9100000000000000001, 'TACKLING', 'REAR', 3, NULL);
INSERT INTO `assessment_items` VALUES (31, 9100000000000000002, 'TACKLING', 'REAR', 4, NULL);
INSERT INTO `assessment_items` VALUES (32, 9100000000000000003, 'TACKLING', 'REAR', 2, NULL);
INSERT INTO `assessment_items` VALUES (33, 9100000000000000004, 'TACKLING', 'REAR', 3, NULL);
INSERT INTO `assessment_items` VALUES (34, 9100000000000000005, 'TACKLING', 'REAR', 3, NULL);
INSERT INTO `assessment_items` VALUES (35, 9100000000000000006, 'TACKLING', 'REAR', 3, NULL);
INSERT INTO `assessment_items` VALUES (36, 2041190192891375618, 'TACKLING', 'SIDE', 1, '32');
INSERT INTO `assessment_items` VALUES (37, 9100000000000000001, 'TACKLING', 'SIDE', 4, NULL);
INSERT INTO `assessment_items` VALUES (38, 9100000000000000002, 'TACKLING', 'SIDE', 4, NULL);
INSERT INTO `assessment_items` VALUES (39, 9100000000000000003, 'TACKLING', 'SIDE', 3, NULL);
INSERT INTO `assessment_items` VALUES (40, 9100000000000000004, 'TACKLING', 'SIDE', 3, NULL);
INSERT INTO `assessment_items` VALUES (41, 9100000000000000005, 'TACKLING', 'SIDE', 3, NULL);
INSERT INTO `assessment_items` VALUES (42, 9100000000000000006, 'TACKLING', 'SIDE', 4, NULL);
INSERT INTO `assessment_items` VALUES (43, 2041190192891375618, 'TACKLING', 'SCRABBLE', 3, '32');
INSERT INTO `assessment_items` VALUES (44, 9100000000000000001, 'TACKLING', 'SCRABBLE', 4, NULL);
INSERT INTO `assessment_items` VALUES (45, 9100000000000000002, 'TACKLING', 'SCRABBLE', 4, NULL);
INSERT INTO `assessment_items` VALUES (46, 9100000000000000003, 'TACKLING', 'SCRABBLE', 2, NULL);
INSERT INTO `assessment_items` VALUES (47, 9100000000000000004, 'TACKLING', 'SCRABBLE', 3, NULL);
INSERT INTO `assessment_items` VALUES (48, 9100000000000000005, 'TACKLING', 'SCRABBLE', 2, NULL);
INSERT INTO `assessment_items` VALUES (49, 9100000000000000006, 'TACKLING', 'SCRABBLE', 3, NULL);
INSERT INTO `assessment_items` VALUES (50, 2041190192891375618, 'KICKING', 'DROP', 5, '13');
INSERT INTO `assessment_items` VALUES (51, 9100000000000000001, 'KICKING', 'DROP', 3, NULL);
INSERT INTO `assessment_items` VALUES (52, 9100000000000000002, 'KICKING', 'DROP', 3, NULL);
INSERT INTO `assessment_items` VALUES (53, 9100000000000000003, 'KICKING', 'DROP', 2, NULL);
INSERT INTO `assessment_items` VALUES (54, 9100000000000000004, 'KICKING', 'DROP', 3, NULL);
INSERT INTO `assessment_items` VALUES (55, 9100000000000000005, 'KICKING', 'DROP', 2, NULL);
INSERT INTO `assessment_items` VALUES (56, 9100000000000000006, 'KICKING', 'DROP', 3, NULL);
INSERT INTO `assessment_items` VALUES (57, 2041190192891375618, 'KICKING', 'PUNT', 2, '13');
INSERT INTO `assessment_items` VALUES (58, 9100000000000000001, 'KICKING', 'PUNT', 4, NULL);
INSERT INTO `assessment_items` VALUES (59, 9100000000000000002, 'KICKING', 'PUNT', 4, NULL);
INSERT INTO `assessment_items` VALUES (60, 9100000000000000003, 'KICKING', 'PUNT', 2, NULL);
INSERT INTO `assessment_items` VALUES (61, 9100000000000000004, 'KICKING', 'PUNT', 3, NULL);
INSERT INTO `assessment_items` VALUES (62, 9100000000000000005, 'KICKING', 'PUNT', 3, NULL);
INSERT INTO `assessment_items` VALUES (63, 9100000000000000006, 'KICKING', 'PUNT', 3, NULL);
INSERT INTO `assessment_items` VALUES (64, 2041190192891375618, 'KICKING', 'GRUBBER', 1, '13');
INSERT INTO `assessment_items` VALUES (65, 9100000000000000001, 'KICKING', 'GRUBBER', 3, NULL);
INSERT INTO `assessment_items` VALUES (66, 9100000000000000002, 'KICKING', 'GRUBBER', 4, NULL);
INSERT INTO `assessment_items` VALUES (67, 9100000000000000003, 'KICKING', 'GRUBBER', 2, NULL);
INSERT INTO `assessment_items` VALUES (68, 9100000000000000004, 'KICKING', 'GRUBBER', 2, NULL);
INSERT INTO `assessment_items` VALUES (69, 9100000000000000005, 'KICKING', 'GRUBBER', 2, NULL);
INSERT INTO `assessment_items` VALUES (70, 9100000000000000006, 'KICKING', 'GRUBBER', 3, NULL);
INSERT INTO `assessment_items` VALUES (71, 2041190192891375618, 'KICKING', 'GOAL', 3, '13');
INSERT INTO `assessment_items` VALUES (72, 9100000000000000001, 'KICKING', 'GOAL', 4, NULL);
INSERT INTO `assessment_items` VALUES (73, 9100000000000000002, 'KICKING', 'GOAL', 4, NULL);
INSERT INTO `assessment_items` VALUES (74, 9100000000000000003, 'KICKING', 'GOAL', 3, NULL);
INSERT INTO `assessment_items` VALUES (75, 9100000000000000004, 'KICKING', 'GOAL', 3, NULL);
INSERT INTO `assessment_items` VALUES (76, 9100000000000000005, 'KICKING', 'GOAL', 2, NULL);
INSERT INTO `assessment_items` VALUES (77, 9100000000000000006, 'KICKING', 'GOAL', 2, NULL);

-- ----------------------------
-- Table structure for assessment_sessions
-- ----------------------------
DROP TABLE IF EXISTS `assessment_sessions`;
CREATE TABLE `assessment_sessions`  (
  `id` bigint NOT NULL,
  `player_id` bigint NOT NULL,
  `assessed_by` bigint NOT NULL,
  `assessment_date` date NOT NULL,
  `overall_comments` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_assessment_sessions_player`(`player_id` ASC, `assessment_date` ASC) USING BTREE,
  INDEX `idx_assessment_sessions_assessed_by`(`assessed_by` ASC) USING BTREE,
  CONSTRAINT `fk_assessment_sessions_assessed_by` FOREIGN KEY (`assessed_by`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_assessment_sessions_player` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of assessment_sessions
-- ----------------------------
INSERT INTO `assessment_sessions` VALUES (2041190192891375618, 2033184646938587138, 3030000000000000002, '2026-04-06', '1231', '2026-04-07 20:52:24', '2026-04-07 20:52:24');
INSERT INTO `assessment_sessions` VALUES (9100000000000000001, 2033184646938587138, 3030000000000000002, '2026-03-05', 'Strong distribution and good contact work. Decision making is improving steadily.', '2026-04-07 20:52:24', '2026-04-07 20:52:24');
INSERT INTO `assessment_sessions` VALUES (9100000000000000002, 2033184646938587138, 3030000000000000002, '2026-03-24', 'Latest assessment shows a sharper passing game and more consistent tackling angles.', '2026-04-07 20:52:24', '2026-04-07 20:52:24');
INSERT INTO `assessment_sessions` VALUES (9100000000000000003, 4030000000000000001, 3030000000000000002, '2026-03-08', 'Developing match confidence. Needs cleaner passing under pressure.', '2026-04-07 20:52:24', '2026-04-07 20:52:24');
INSERT INTO `assessment_sessions` VALUES (9100000000000000004, 4030000000000000001, 3030000000000000002, '2026-03-26', 'Noticeable progress in passing accuracy and front-on tackling technique.', '2026-04-07 20:52:24', '2026-04-07 20:52:24');
INSERT INTO `assessment_sessions` VALUES (9100000000000000005, 4030000000000000002, 3030000000000000002, '2026-03-10', 'Energetic runner with improving skill execution. Continue building confidence in kicking.', '2026-04-07 20:52:24', '2026-04-07 20:52:24');
INSERT INTO `assessment_sessions` VALUES (9100000000000000006, 4030000000000000002, 3030000000000000002, '2026-03-27', 'Latest review shows better all-round balance and more confident decision making.', '2026-04-07 20:52:24', '2026-04-07 20:52:24');

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner`  (
  `id` bigint NOT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Banner图别名',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Banner图地址',
  `sort` int NOT NULL COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner
-- ----------------------------
INSERT INTO `banner` VALUES (2042000000000000001, 'Matchday Energy', 'images/banner-rugby-1.png', 1);
INSERT INTO `banner` VALUES (2042000000000000002, 'Fixture Focus', 'images/banner-rugby-2.png', 2);
INSERT INTO `banner` VALUES (2042000000000000003, 'Clubhouse Flow', 'images/banner-rugby-3.png', 3);

-- ----------------------------
-- Table structure for fixture_period_records
-- ----------------------------
DROP TABLE IF EXISTS `fixture_period_records`;
CREATE TABLE `fixture_period_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `fixture_id` bigint NOT NULL,
  `period_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `our_score` int NULL DEFAULT NULL,
  `opponent_score` int NULL DEFAULT NULL,
  `comments` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_fixture_period_record`(`fixture_id` ASC, `period_type` ASC) USING BTREE,
  CONSTRAINT `fk_fixture_period_records_fixture` FOREIGN KEY (`fixture_id`) REFERENCES `fixtures` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fixture_period_records
-- ----------------------------
INSERT INTO `fixture_period_records` VALUES (1, 7000000000000000001, 'FIRST_HALF', 4, 1, '1');
INSERT INTO `fixture_period_records` VALUES (2, 7000000000000000001, 'SECOND_HALF', 7, 3, '1');

-- ----------------------------
-- Table structure for fixture_records
-- ----------------------------
DROP TABLE IF EXISTS `fixture_records`;
CREATE TABLE `fixture_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `fixture_id` bigint NOT NULL,
  `our_score` int NULL DEFAULT NULL,
  `opponent_score` int NULL DEFAULT NULL,
  `competition` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `referee` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `weather` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `recorded_by` bigint NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_fixture_record_fixture_id`(`fixture_id` ASC) USING BTREE,
  INDEX `idx_fixture_records_recorded_by`(`recorded_by` ASC) USING BTREE,
  CONSTRAINT `fk_fixture_records_fixture` FOREIGN KEY (`fixture_id`) REFERENCES `fixtures` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_fixture_records_recorded_by` FOREIGN KEY (`recorded_by`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2044022121365880835 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fixture_records
-- ----------------------------
INSERT INTO `fixture_records` VALUES (2, 2041139454202953729, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3030000000000000001, '2026-04-07 20:50:37', '2026-04-07 20:50:37');
INSERT INTO `fixture_records` VALUES (3, 7000000000000000001, 11, 4, 'cup', 'r', 'dry', '1', 'League match scheduled for next week.', 3030000000000000001, '2026-04-07 20:50:37', '2026-04-07 20:50:37');
INSERT INTO `fixture_records` VALUES (4, 7000000000000000002, 24, 19, NULL, NULL, NULL, NULL, 'Tough away fixture with strong second-half response.', 3030000000000000001, '2026-04-07 20:50:37', '2026-04-07 20:50:37');
INSERT INTO `fixture_records` VALUES (5, 7000000000000000003, NULL, NULL, NULL, NULL, NULL, NULL, 'Cancelled due to unsafe weather conditions.', NULL, '2026-04-07 20:50:37', '2026-04-07 20:50:37');
INSERT INTO `fixture_records` VALUES (2041513971261726721, 2041513902718410754, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3030000000000000001, '2026-04-07 21:50:34', '2026-04-07 21:50:34');
INSERT INTO `fixture_records` VALUES (2044022121365880834, 2044020724624900097, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3030000000000000001, '2026-04-14 19:57:04', '2026-04-14 19:57:04');

-- ----------------------------
-- Table structure for fixture_squad_members
-- ----------------------------
DROP TABLE IF EXISTS `fixture_squad_members`;
CREATE TABLE `fixture_squad_members`  (
  `id` bigint NOT NULL,
  `fixture_id` bigint NOT NULL,
  `player_id` bigint NOT NULL,
  `squad_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `position` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `minutes_played` int NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_fixture_player`(`fixture_id` ASC, `player_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fixture_squad_members
-- ----------------------------
INSERT INTO `fixture_squad_members` VALUES (2044023465258631170, 2044022270318198785, 2033184646938587138, 'DID_NOT_PLAY', '', 0, '2026-04-14 20:02:24', '2026-04-14 20:22:05');
INSERT INTO `fixture_squad_members` VALUES (2044023465258631171, 2044022270318198785, 4030000000000000001, 'STARTER', 'Full back', 434, '2026-04-14 20:02:24', '2026-04-14 20:02:24');
INSERT INTO `fixture_squad_members` VALUES (2044023710503780353, 7000000000000000002, 2033184646938587138, 'STARTER', 'Scrum half', 213, '2026-04-14 20:03:23', '2026-04-14 20:03:23');
INSERT INTO `fixture_squad_members` VALUES (2044023710570889217, 7000000000000000002, 4030000000000000001, 'STARTER', 'Full back', 123, '2026-04-14 20:03:23', '2026-04-14 20:03:23');

-- ----------------------------
-- Table structure for fixtures
-- ----------------------------
DROP TABLE IF EXISTS `fixtures`;
CREATE TABLE `fixtures`  (
  `id` bigint NOT NULL,
  `team_id` bigint NOT NULL,
  `opponent` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `match_date` datetime NOT NULL,
  `venue` varchar(160) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `home_away` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'HOME',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'SCHEDULED',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_fixtures_team_id`(`team_id` ASC) USING BTREE,
  CONSTRAINT `fk_fixtures_team` FOREIGN KEY (`team_id`) REFERENCES `teams` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fixtures
-- ----------------------------
INSERT INTO `fixtures` VALUES (2041139454202953729, 2040342345568550913, '121', '2026-04-07 23:02:00', '2', 'AWAY', 'SCHEDULED', '2026-04-06 21:02:23', '2026-04-06 21:02:23');
INSERT INTO `fixtures` VALUES (2041513902718410754, 2041511187917340673, 'asdasd', '2026-04-15 22:50:00', 'asd', 'AWAY', 'CANCELLED', '2026-04-07 21:50:18', '2026-04-07 21:50:34');
INSERT INTO `fixtures` VALUES (2041514024353226754, 2041511187917340673, 'asdasd', '2026-04-09 21:50:00', 'asd', 'AWAY', 'SCHEDULED', '2026-04-07 21:50:47', '2026-04-07 21:50:47');
INSERT INTO `fixtures` VALUES (2044020724624900097, 2041511187917340673, 'qwe', '2026-04-14 19:51:00', 'qwe', 'AWAY', 'CANCELLED', '2026-04-14 19:51:31', '2026-04-14 19:57:04');
INSERT INTO `fixtures` VALUES (2044022270318198785, 5000000000000000001, 'qwe', '2026-04-14 23:57:00', 'qwe', 'AWAY', 'SCHEDULED', '2026-04-14 19:57:40', '2026-04-14 19:57:40');
INSERT INTO `fixtures` VALUES (2044022946595192833, 2041511187917340673, '121', '2026-04-16 23:00:00', '啊我发', 'AWAY', 'SCHEDULED', '2026-04-14 20:00:21', '2026-04-14 20:00:21');
INSERT INTO `fixtures` VALUES (7000000000000000001, 5000000000000000001, 'Glasgow Harriers', '2026-04-12 15:00:00', 'Simply Rugby Main Pitch', 'HOME', 'SCHEDULED', '2026-04-04 17:20:16', '2026-04-07 21:49:22');
INSERT INTO `fixtures` VALUES (7000000000000000002, 5000000000000000001, 'Edinburgh Thistles', '2026-03-21 14:30:00', 'Edinburgh Community Ground', 'AWAY', 'COMPLETED', '2026-04-04 17:20:16', '2026-04-07 21:03:45');
INSERT INTO `fixtures` VALUES (7000000000000000003, 5000000000000000001, 'Borders RFC', '2026-02-28 13:00:00', 'Simply Rugby Main Pitch', 'HOME', 'CANCELLED', '2026-04-04 17:20:16', '2026-04-04 17:20:16');

-- ----------------------------
-- Table structure for funcs
-- ----------------------------
DROP TABLE IF EXISTS `funcs`;
CREATE TABLE `funcs`  (
  `id` bigint NOT NULL COMMENT '权限ID',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父权限ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '权限名称',
  `type` tinyint NOT NULL COMMENT '类型: 1目录 2菜单 3按钮 4接口',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '前端路径 (菜单使用)',
  `api` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '后端接口 (权限使用)',
  `method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '接口方法: GET/POST/PUT/DELETE',
  `func_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '权限标识, 如 user:view, user:add',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图标',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of funcs
-- ----------------------------
INSERT INTO `funcs` VALUES (100, 0, '系统管理', 1, '/system', NULL, NULL, 'system:main', 'setting', 1, '2025-12-12 13:49:35', '2025-12-12 13:49:35');
INSERT INTO `funcs` VALUES (101, 100, '用户管理', 2, 'pages/user-list.html', NULL, NULL, 'system:user', 'user', 1, '2025-12-12 13:49:35', '2025-12-12 13:49:35');
INSERT INTO `funcs` VALUES (102, 101, '用户查询', 3, NULL, '/api/users', 'GET', 'user:view', NULL, 1, '2025-12-12 13:49:35', '2025-12-12 13:49:35');
INSERT INTO `funcs` VALUES (103, 101, '新增用户', 3, NULL, '/api/users', 'POST', 'user:add', NULL, 2, '2025-12-12 13:49:35', '2025-12-12 13:49:35');
INSERT INTO `funcs` VALUES (104, 101, '修改用户', 3, NULL, '/api/users', 'PUT', 'user:edit', NULL, 3, '2025-12-12 13:49:35', '2025-12-12 13:49:35');
INSERT INTO `funcs` VALUES (105, 101, '删除用户', 3, NULL, '/api/users', 'DELETE', 'user:delete', NULL, 4, '2025-12-12 13:49:35', '2025-12-12 13:49:35');
INSERT INTO `funcs` VALUES (106, 100, 'My Profile', 2, 'pages/my-profile.html', NULL, NULL, 'user:profile', 'person-vcard', 0, '2026-03-30 17:50:52', '2026-03-30 17:50:52');
INSERT INTO `funcs` VALUES (107, 100, 'Team', 2, 'pages/team-list.html', NULL, NULL, 'system:team', 'shield-shaded', 2, '2026-04-02 18:23:24', '2026-04-02 18:23:24');
INSERT INTO `funcs` VALUES (108, 107, 'View Team', 3, NULL, '/team/list', 'GET', 'team:view', NULL, 1, '2026-04-02 18:23:24', '2026-04-02 18:23:24');
INSERT INTO `funcs` VALUES (109, 107, 'Save Team', 3, NULL, '/team/save', 'POST', 'team:save', NULL, 2, '2026-04-02 18:23:24', '2026-04-02 18:23:24');
INSERT INTO `funcs` VALUES (200, 0, 'Player Manage', 2, 'player_list.html', NULL, NULL, 'player:list', NULL, 0, '2026-03-19 10:23:04', '2026-03-19 10:23:04');
INSERT INTO `funcs` VALUES (201, 200, 'View Radar Map', 3, NULL, '/player/radar/{id}', 'GET', 'player:radar:view', NULL, 1, '2026-03-19 10:23:04', '2026-03-19 10:23:04');
INSERT INTO `funcs` VALUES (202, 200, 'Edit Player Profile', 3, NULL, '/player/update', 'PUT', 'player:edit', NULL, 2, '2026-03-19 10:23:04', '2026-03-19 10:23:04');
INSERT INTO `funcs` VALUES (3000001, 0, 'Content Management', 1, NULL, NULL, NULL, 'content:main', 'bi-collection', 30, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000101, 3000001, 'Banner Manage', 2, 'pages/banner-list.html', NULL, NULL, 'banner:menu', 'bi-images', 31, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000102, 3000101, 'Banner List', 3, NULL, '/banner/getList', 'GET', 'banner:list', NULL, 1, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000103, 3000101, 'Banner Add', 3, NULL, '/banner/add', 'POST', 'banner:add', NULL, 2, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000104, 3000101, 'Banner Edit', 3, NULL, '/banner/update', 'POST', 'banner:edit', NULL, 3, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000105, 3000101, 'Banner Delete', 3, NULL, '/banner/delete', 'POST', 'banner:delete', NULL, 4, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000201, 3000001, 'Product Manage', 2, 'pages/product-list.html', NULL, NULL, 'product:menu', 'bi-bag', 32, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000202, 3000201, 'Product List', 3, NULL, '/product/page', 'GET', 'product:list', NULL, 1, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000203, 3000201, 'Product Add', 3, NULL, '/product/add', 'POST', 'product:add', NULL, 2, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000204, 3000201, 'Product Edit', 3, NULL, '/product/update', 'POST', 'product:edit', NULL, 3, '2026-03-23 22:27:06', '2026-03-23 22:27:06');
INSERT INTO `funcs` VALUES (3000205, 3000201, 'Product Delete', 3, NULL, '/product/delete', 'POST', 'product:delete', NULL, 4, '2026-03-23 22:27:06', '2026-03-23 22:27:06');

-- ----------------------------
-- Table structure for home_player_cards
-- ----------------------------
DROP TABLE IF EXISTS `home_player_cards`;
CREATE TABLE `home_player_cards`  (
  `id` bigint NOT NULL,
  `player_id` bigint NOT NULL,
  `tagline` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `sort` int NOT NULL,
  `active` tinyint NOT NULL DEFAULT 1,
  `create_user` bigint NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_home_player_cards_player`(`player_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of home_player_cards
-- ----------------------------
INSERT INTO `home_player_cards` VALUES (2041154272490242050, 4030000000000000007, NULL, 4, 1, 2034180837687955458);
INSERT INTO `home_player_cards` VALUES (2043995582700003330, 2033184646938587138, NULL, 5, 1, 2034180837687955458);
INSERT INTO `home_player_cards` VALUES (9100000000000000001, 4030000000000000001, 'First-team playmaker shaping the back line every week.', 1, 1, 1131577466);
INSERT INTO `home_player_cards` VALUES (9100000000000000002, 4030000000000000002, 'Junior prospect bringing pace and confidence on the wing.', 2, 1, 1131577466);

-- ----------------------------
-- Table structure for match_player_performances
-- ----------------------------
DROP TABLE IF EXISTS `match_player_performances`;
CREATE TABLE `match_player_performances`  (
  `id` bigint NOT NULL,
  `fixture_id` bigint NOT NULL,
  `player_id` bigint NOT NULL,
  `coach_id` bigint NOT NULL,
  `position` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `starter` tinyint(1) NOT NULL DEFAULT 0,
  `minutes_played` int NOT NULL DEFAULT 0,
  `tries` int NOT NULL DEFAULT 0,
  `assists` int NOT NULL DEFAULT 0,
  `tackles_made` int NOT NULL DEFAULT 0,
  `kicks` int NOT NULL DEFAULT 0,
  `yellow_cards` int NOT NULL DEFAULT 0,
  `red_cards` int NOT NULL DEFAULT 0,
  `penalties_conceded` int NOT NULL DEFAULT 0,
  `line_breaks` int NOT NULL DEFAULT 0,
  `turnovers_won` int NOT NULL DEFAULT 0,
  `comments` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_fixture_player`(`fixture_id` ASC, `player_id` ASC) USING BTREE,
  INDEX `idx_match_performance_player`(`player_id` ASC) USING BTREE,
  INDEX `idx_match_performance_coach`(`coach_id` ASC) USING BTREE,
  CONSTRAINT `fk_match_performance_coach` FOREIGN KEY (`coach_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_match_performance_fixture` FOREIGN KEY (`fixture_id`) REFERENCES `fixtures` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_match_performance_player` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of match_player_performances
-- ----------------------------
INSERT INTO `match_player_performances` VALUES (2044028415103533058, 2044022270318198785, 2033184646938587138, 3030000000000000002, '', 0, 0, 7, 5, 8, 4, 5, 8, 5, 4, 8, NULL, '2026-04-14 20:22:05', '2026-04-14 20:22:05');
INSERT INTO `match_player_performances` VALUES (7100000000000000001, 7000000000000000002, 4030000000000000001, 3030000000000000002, 'Full back', 1, 123, 2, 1, 6, 0, 0, 0, 0, 0, 0, 'Sharp attacking support lines and composed finish under pressure.', '2026-04-04 17:20:16', '2026-04-14 20:03:23');
INSERT INTO `match_player_performances` VALUES (7100000000000000002, 7000000000000000002, 4030000000000000002, 3030000000000000002, 'Scrum half', 1, 65, 0, 2, 8, 5, 0, 0, 0, 0, 0, 'Managed tempo well and improved defensive communication.', '2026-04-04 17:20:16', '2026-04-04 17:20:16');
INSERT INTO `match_player_performances` VALUES (7100000000000000003, 7000000000000000002, 2033184646938587138, 3030000000000000002, 'Scrum half', 1, 213, 1, 0, 10, 1, 0, 0, 0, 0, 0, 'Strong defensive reads and reliable contact work through the middle.', '2026-04-04 17:20:16', '2026-04-14 20:03:23');

-- ----------------------------
-- Table structure for membership_change_requests
-- ----------------------------
DROP TABLE IF EXISTS `membership_change_requests`;
CREATE TABLE `membership_change_requests`  (
  `id` bigint NOT NULL COMMENT 'Primary key',
  `user_id` bigint NOT NULL COMMENT 'Applicant user id',
  `current_role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Current member category',
  `target_role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Requested member category',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Applicant note',
  `request_payload` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Reserved payload for role-specific fields',
  `review_note` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Reviewer note',
  `reviewed_by` bigint NULL DEFAULT NULL COMMENT 'Reviewer user id',
  `requested_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_membership_change_user_status`(`user_id` ASC, `status` ASC) USING BTREE,
  INDEX `idx_membership_change_status_requested`(`status` ASC, `requested_at` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Member category change requests' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of membership_change_requests
-- ----------------------------
INSERT INTO `membership_change_requests` VALUES (2038617377159864321, 3030000000000000004, 'Junior Player', 'Player', 'APPROVED', '已成年', '{\"position\":\"Wing\",\"squadGroup\":\"U16\",\"medicalConditions\":\"Asthma - inhaler required pitch-side\",\"doctorName\":\"Dr. Fraser\",\"doctorTel\":\"01418880002\",\"doctorAddress\":\"9 Youth Clinic Road, Glasgow\",\"nextOfKinName\":\"Sarah Junior\",\"nextOfKinTel\":\"07222222222\"}', NULL, 2034180837687955458, '2026-03-30 22:00:33', '2026-03-30 22:01:24');
INSERT INTO `membership_change_requests` VALUES (2038617719763197954, 3030000000000000004, 'Player', 'Junior Player', 'APPROVED', '1', '{\"position\":\"Wing\",\"squadGroup\":\"U16\",\"medicalConditions\":\"Asthma - inhaler required pitch-side\",\"doctorName\":\"Dr. Fraser\",\"doctorTel\":\"01418880002\",\"doctorAddress\":\"9 Youth Clinic Road, Glasgow\",\"nextOfKinName\":\"Sarah Junior\",\"nextOfKinTel\":\"07222222222\",\"guardianName1\":\"Helen Junior\",\"guardianRelationship1\":\"Mother\",\"guardianAddress1\":\"31 Junior Court, Glasgow\",\"guardianTel1\":\"07333333333\",\"guardianName2\":\"Mark Junior\",\"guardianRelationship2\":\"Father\",\"guardianAddress2\":\"31 Junior Court, Glasgow\",\"guardianTel2\":\"07444444444\"}', NULL, 2034180837687955458, '2026-03-30 22:01:55', '2026-03-30 22:03:26');
INSERT INTO `membership_change_requests` VALUES (2038783980254343169, 3030000000000000002, 'Non-player', 'Junior Player', 'APPROVED', '1', '{\"position\":\"1\",\"squadGroup\":\"1\",\"medicalConditions\":\"1\",\"doctorName\":\"1\",\"doctorTel\":\"1\",\"doctorAddress\":\"1\",\"nextOfKinName\":\"1\",\"nextOfKinTel\":\"1\",\"guardianName1\":\"1\",\"guardianRelationship1\":\"1\",\"guardianAddress1\":\"1\",\"guardianTel1\":\"1\",\"guardianName2\":\"1\",\"guardianRelationship2\":\"1\",\"guardianAddress2\":\"1\",\"guardianTel2\":\"1\"}', NULL, 2034180837687955458, '2026-03-31 09:02:34', '2026-03-31 09:04:13');
INSERT INTO `membership_change_requests` VALUES (2038784661551919106, 3030000000000000002, 'Junior Player', 'Non-player', 'APPROVED', '1', NULL, NULL, 2034180837687955458, '2026-03-31 09:05:17', '2026-03-31 09:06:16');
INSERT INTO `membership_change_requests` VALUES (2038809809407217666, 3030000000000000004, 'Junior Player', 'Player', 'REJECTED', '1', '{\"position\":\"Wing\",\"squadGroup\":\"U16\",\"medicalConditions\":\"Asthma - inhaler required pitch-side\",\"doctorName\":\"Dr. Fraser\",\"doctorTel\":\"01418880002\",\"doctorAddress\":\"9 Youth Clinic Road, Glasgow\",\"nextOfKinName\":\"Sarah Junior\",\"nextOfKinTel\":\"07222222222\"}', NULL, 2034180837687955458, '2026-03-31 10:45:12', '2026-03-31 16:34:10');
INSERT INTO `membership_change_requests` VALUES (2038897999535267841, 3030000000000000004, 'Junior Player', 'Player', 'REJECTED', '1', '{\"position\":\"Wing\",\"squadGroup\":\"U16\",\"medicalConditions\":\"Asthma - inhaler required pitch-side\",\"doctorName\":\"Dr. Fraser\",\"doctorTel\":\"01418880002\",\"doctorAddress\":\"9 Youth Clinic Road, Glasgow\",\"nextOfKinName\":\"Sarah Junior\",\"nextOfKinTel\":\"07222222222\"}', NULL, 2034180837687955458, '2026-03-31 16:35:39', '2026-03-31 16:37:15');
INSERT INTO `membership_change_requests` VALUES (2038899161462333441, 3030000000000000002, 'Non-player', 'Player', 'REJECTED', '1', '{\"position\":\"1\",\"squadGroup\":\"1\",\"medicalConditions\":\"1\",\"doctorName\":\"1\",\"doctorTel\":\"1\",\"doctorAddress\":\"1\",\"nextOfKinName\":\"1\",\"nextOfKinTel\":\"1\"}', NULL, 2034180837687955458, '2026-03-31 16:40:16', '2026-03-31 17:12:48');
INSERT INTO `membership_change_requests` VALUES (2038907911715794945, 3030000000000000003, 'Player', 'Non-player', 'APPROVED', '1', NULL, NULL, 2034180837687955458, '2026-03-31 17:15:02', '2026-03-31 17:15:24');
INSERT INTO `membership_change_requests` VALUES (2038918079874637826, 3030000000000000003, 'Non-player', 'Player', 'APPROVED', '1', '{\"position\":\"1\",\"squadGroup\":\"1\",\"medicalConditions\":\"1\",\"doctorName\":\"1\",\"doctorTel\":\"1\",\"doctorAddress\":\"1\",\"nextOfKinName\":\"1\",\"nextOfKinTel\":\"1\"}', NULL, 2034180837687955458, '2026-03-31 17:55:26', '2026-03-31 17:55:35');
INSERT INTO `membership_change_requests` VALUES (2044013599152480257, 2042060363415793665, 'Non-player', 'Player', 'REJECTED', '1', '{\"position\":\"Wing\",\"medicalConditions\":\"1\",\"doctorName\":\"1\",\"doctorTel\":\"1\",\"doctorAddress\":\"1\",\"nextOfKinName\":\"1\",\"nextOfKinTel\":\"1\"}', NULL, 2034180837687955458, '2026-04-14 19:23:13', '2026-04-14 19:23:58');
INSERT INTO `membership_change_requests` VALUES (2044331408986320898, 2042060363415793665, 'Non-player', 'Player', 'APPROVED', '1', '{\"position\":\"Centre\",\"medicalConditions\":\"1\",\"doctorName\":\"1\",\"doctorTel\":\"1\",\"doctorAddress\":\"1\",\"nextOfKinName\":\"1\",\"nextOfKinTel\":\"1\"}', NULL, 2034180837687955458, '2026-04-15 16:26:04', '2026-04-15 16:26:32');
INSERT INTO `membership_change_requests` VALUES (2044336067419373570, 2042060363415793665, 'Player', 'Non-player', 'APPROVED', '1', NULL, NULL, 2034180837687955458, '2026-04-15 16:44:35', '2026-04-15 16:44:45');

-- ----------------------------
-- Table structure for message_recipients
-- ----------------------------
DROP TABLE IF EXISTS `message_recipients`;
CREATE TABLE `message_recipients`  (
  `id` bigint NOT NULL,
  `message_id` bigint NOT NULL,
  `recipient_user_id` bigint NOT NULL,
  `read_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'UNREAD',
  `read_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_message_recipients_message`(`message_id` ASC) USING BTREE,
  INDEX `idx_message_recipients_recipient`(`recipient_user_id` ASC) USING BTREE,
  INDEX `idx_message_recipients_read_status`(`read_status` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message_recipients
-- ----------------------------
INSERT INTO `message_recipients` VALUES (940000000000000001, 930000000000000001, 3030000000000000005, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (940000000000000002, 930000000000000002, 3030000000000000003, 'READ', '2026-04-06 18:18:54');
INSERT INTO `message_recipients` VALUES (940000000000000003, 930000000000000002, 3030000000000000004, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (940000000000000004, 930000000000000003, 3030000000000000003, 'READ', '2026-04-06 18:18:36');
INSERT INTO `message_recipients` VALUES (940000000000000005, 930000000000000004, 3030000000000000005, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (940000000000000006, 930000000000000003, 2034180837687955458, 'READ', '2026-04-05 19:10:00');
INSERT INTO `message_recipients` VALUES (2040889484002463745, 2040889483901800449, 3030000000000000012, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2040889484048601090, 2040889483901800449, 3030000000000000010, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2040889484048601091, 2040889483901800449, 3030000000000000006, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2040889484061184001, 2040889483901800449, 3030000000000000013, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2040889795937046530, 2040889795920269313, 2034180837687955458, 'READ', '2026-04-06 18:19:12');
INSERT INTO `message_recipients` VALUES (2040889823355211778, 2040889823338434561, 2034180837687955458, 'READ', '2026-04-06 18:19:13');
INSERT INTO `message_recipients` VALUES (2041068932563730434, 2041068932391763969, 3030000000000000005, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2041068932580507649, 2041068932391763969, 3030000000000000003, 'READ', '2026-04-06 18:18:52');
INSERT INTO `message_recipients` VALUES (2041072987423936513, 2041072987411353602, 3030000000000000002, 'READ', '2026-04-06 18:18:05');
INSERT INTO `message_recipients` VALUES (2041072987423936514, 2041072987411353602, 3030000000000000004, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2041072987444908034, 2041072987411353602, 3030000000000000003, 'READ', '2026-04-06 18:18:53');
INSERT INTO `message_recipients` VALUES (2041077394676973569, 2041077394660196354, 3030000000000000003, 'READ', '2026-04-06 18:18:51');
INSERT INTO `message_recipients` VALUES (2041077394676973570, 2041077394660196354, 2031975596573855746, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2041077520103440387, 2041077520103440386, 3030000000000000002, 'READ', '2026-04-06 18:18:03');
INSERT INTO `message_recipients` VALUES (2041077520103440388, 2041077520103440386, 3030000000000000003, 'READ', '2026-04-06 18:18:51');
INSERT INTO `message_recipients` VALUES (2041081232486113281, 2041081232368672769, 3030000000000000003, 'READ', '2026-04-06 18:18:50');
INSERT INTO `message_recipients` VALUES (2041081232502890497, 2041081232368672769, 3030000000000000004, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2041082555092742145, 2041082555042410498, 3030000000000000003, 'READ', '2026-04-06 18:18:49');
INSERT INTO `message_recipients` VALUES (2041082555092742146, 2041082555042410498, 3030000000000000004, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2041082622621036545, 2041082622604259329, 3030000000000000003, 'READ', '2026-04-06 18:18:48');
INSERT INTO `message_recipients` VALUES (2041082622621036546, 2041082622604259329, 2031975596573855746, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2041082815525466114, 2041082815508688898, 3030000000000000003, 'READ', '2026-04-06 18:18:48');
INSERT INTO `message_recipients` VALUES (2041082815525466115, 2041082815508688898, 2031975596573855746, 'UNREAD', NULL);
INSERT INTO `message_recipients` VALUES (2041098179487481858, 2041098179474898946, 3030000000000000003, 'READ', '2026-04-06 18:18:46');
INSERT INTO `message_recipients` VALUES (2044029264018079746, 2044029264018079745, 3030000000000000002, 'READ', '2026-04-14 20:25:40');
INSERT INTO `message_recipients` VALUES (2044336289247723522, 2044336289230946306, 3030000000000000002, 'READ', '2026-04-15 16:45:39');
INSERT INTO `message_recipients` VALUES (2045430451233734657, 2045430451216957441, 2042061713339953153, 'UNREAD', NULL);

-- ----------------------------
-- Table structure for messages
-- ----------------------------
DROP TABLE IF EXISTS `messages`;
CREATE TABLE `messages`  (
  `id` bigint NOT NULL,
  `sender_user_id` bigint NOT NULL,
  `message_type` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'GENERAL_NOTICE',
  `title` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_messages_sender`(`sender_user_id` ASC) USING BTREE,
  INDEX `idx_messages_created_time`(`created_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of messages
-- ----------------------------
INSERT INTO `messages` VALUES (930000000000000001, 2034180837687955458, 'GENERAL_NOTICE', 'Welcome to the Simply Rugby portal', 'Your club profile is now active. Please review your profile details and keep your contact information up to date.', '2026-04-05 09:00:00');
INSERT INTO `messages` VALUES (930000000000000002, 3030000000000000002, 'TRAINING_REMINDER', 'Training reminder for Senior Development Squad', 'A full-team field session is scheduled for Wednesday evening. Please review the session details and confirm your availability with the coaching staff if needed.', '2026-04-05 15:30:00');
INSERT INTO `messages` VALUES (930000000000000003, 3030000000000000001, 'FIXTURE_REMINDER', 'Fixture update for Glasgow Harriers', 'The upcoming fixture against Glasgow Harriers remains on schedule. Please check the fixture page for the latest venue and kick-off details.', '2026-04-05 18:45:00');
INSERT INTO `messages` VALUES (930000000000000004, 2034180837687955458, 'PAYMENT_REMINDER', 'Season subscription reminder', 'This is a friendly reminder to confirm that your current season subscription has been recorded by the club office. Contact the member secretary if anything looks incorrect.', '2026-04-06 08:20:00');
INSERT INTO `messages` VALUES (2040889483901800449, 3030000000000000002, 'TRAINING_REMINDER', '4.7training', '4.7training', '2026-04-06 04:29:06');
INSERT INTO `messages` VALUES (2040889795920269313, 3030000000000000002, 'GENERAL_NOTICE', '1', '1', '2026-04-06 04:30:20');
INSERT INTO `messages` VALUES (2040889823338434561, 3030000000000000002, 'GENERAL_NOTICE', '2', '2', '2026-04-06 04:30:26');
INSERT INTO `messages` VALUES (2041068932391763969, 2034180837687955458, 'GENERAL_NOTICE', '1', '121', '2026-04-06 16:22:09');
INSERT INTO `messages` VALUES (2041072987411353602, 2034180837687955458, 'GENERAL_NOTICE', '111', '111', '2026-04-06 16:38:16');
INSERT INTO `messages` VALUES (2041077394660196354, 3030000000000000002, 'TRAINING_REMINDER', 'come', 'come', '2026-04-06 16:55:47');
INSERT INTO `messages` VALUES (2041077520103440386, 2034180837687955458, 'GENERAL_NOTICE', '1', '1', '2026-04-06 16:56:17');
INSERT INTO `messages` VALUES (2041081232368672769, 2034180837687955458, 'GENERAL_NOTICE', 'CodexTest', 'hello', '2026-04-06 17:11:02');
INSERT INTO `messages` VALUES (2041082555042410498, 2034180837687955458, 'GENERAL_NOTICE', 'CodexTest2', 'hello2', '2026-04-06 17:16:17');
INSERT INTO `messages` VALUES (2041082622604259329, 3030000000000000002, 'TRAINING_REMINDER', 'CoachTest', 'train', '2026-04-06 17:16:33');
INSERT INTO `messages` VALUES (2041082815508688898, 3030000000000000002, 'TRAINING_REMINDER', 'CoachFlow2', 'train2', '2026-04-06 17:17:19');
INSERT INTO `messages` VALUES (2041098179474898946, 3030000000000000002, 'TRAINING_REMINDER', '1', '1', '2026-04-06 18:18:22');
INSERT INTO `messages` VALUES (2044029264018079745, 2034180837687955458, 'GENERAL_NOTICE', 'qweewq', 'qweewq', '2026-04-14 20:25:27');
INSERT INTO `messages` VALUES (2044336289230946306, 2034180837687955458, 'GENERAL_NOTICE', '111', '111', '2026-04-15 16:45:28');
INSERT INTO `messages` VALUES (2045430451216957441, 2034180837687955458, 'GENERAL_NOTICE', '123321', '123321', '2026-04-18 17:13:16');

-- ----------------------------
-- Table structure for players
-- ----------------------------
DROP TABLE IF EXISTS `players`;
CREATE TABLE `players`  (
  `id` bigint NOT NULL COMMENT '球员表专属主键ID',
  `user_id` bigint NOT NULL COMMENT '外键：关联 users 表的 id (证明这个球员是哪个会员)',
  `position` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '场上位置 (如: Prop, Scrum-half, Fly-half等)',
  `squad_group` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属梯队 (如: Senior, U18, U16)',
  `medical_conditions` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'None' COMMENT '既往病史/医疗状况 (橄榄球是高危运动，此项必填)',
  `doctor_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '私人医生姓名',
  `doctor_tel` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '医生联系电话',
  `doctor_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Doctor address',
  `next_of_kin_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '紧急联系人姓名 (家属)',
  `next_of_kin_tel` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '紧急联系人电话',
  `guardian_tel2` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '监护人2电话 (可选)',
  `guardian_name1` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '监护人1姓名 (青少年专属)',
  `guardian_relationship1` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Guardian 1 relationship',
  `guardian_address1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Guardian 1 address',
  `guardian_tel1` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '监护人1电话',
  `guardian_name2` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '监护人2姓名 (可选)',
  `guardian_relationship2` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Guardian 2 relationship',
  `guardian_address2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Guardian 2 address',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Simply Rugby 球员专属档案表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of players
-- ----------------------------
INSERT INTO `players` VALUES (2033184646938587138, 2031975596573855746, 'Fly-half', 'Senior', '右肩习惯性脱臼 (2025年)', 'Dr. House', '13800138000', NULL, 'Mary', '13900139000', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `players` VALUES (2038784396119584769, 3030000000000000002, '1', '1', '1', '1', '1', '1', '1', '1', '1', '1', '1', '1', '1', '1', '1', '1');
INSERT INTO `players` VALUES (2044331522853285889, 2042060363415793665, 'Centre', NULL, '1', '1', '1', '1', '1', '1', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `players` VALUES (4030000000000000001, 3030000000000000003, 'Full back', '1', '1', '1', '1', '1', '1', '1', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `players` VALUES (4030000000000000002, 3030000000000000004, 'Wing', 'U16', 'Asthma - inhaler required pitch-side', 'Dr. Fraser', '01418880002', '9 Youth Clinic Road, Glasgow', 'Sarah Junior', '07222222222', '07444444444', 'Helen Junior', 'Mother', '31 Junior Court, Glasgow', '07333333333', 'Mark Junior', 'Father', '31 Junior Court, Glasgow');
INSERT INTO `players` VALUES (4030000000000000004, 3030000000000000014, 'Centre', NULL, 'None', 'Dr Team One', '0133000101', 'Clinic 1', 'Kin Team One A', '07300000101', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `players` VALUES (4030000000000000005, 3030000000000000015, 'Prop', NULL, 'None', 'Dr Team One', '0133000102', 'Clinic 1', 'Kin Team One B', '07300000102', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `players` VALUES (4030000000000000006, 3030000000000000016, 'Wing', NULL, 'None', 'Dr Team One', '0133000103', 'Clinic 1', 'Kin Team One C', '07300000103', '07400000102', 'Guardian Team One', 'Parent', 'Guardian Address 1', '07400000101', 'Guardian Backup One', 'Parent', 'Guardian Address 1B');
INSERT INTO `players` VALUES (4030000000000000007, 3030000000000000017, 'Fly half', NULL, 'None', 'Dr Team Two', '0133000201', 'Clinic 2', 'Kin Team Two A', '07300000201', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `players` VALUES (4030000000000000008, 3030000000000000018, 'Hooker', NULL, 'None', 'Dr Team Two', '0133000202', 'Clinic 2', 'Kin Team Two B', '07300000202', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `players` VALUES (4030000000000000009, 3030000000000000019, 'Full back', NULL, 'None', 'Dr Team Two', '0133000203', 'Clinic 2', 'Kin Team Two C', '07300000203', '07400000202', 'Guardian Team Two', 'Parent', 'Guardian Address 2', '07400000201', 'Guardian Backup Two', 'Parent', 'Guardian Address 2B');

-- ----------------------------
-- Table structure for products
-- ----------------------------
DROP TABLE IF EXISTS `products`;
CREATE TABLE `products`  (
  `id` bigint NOT NULL,
  `p_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `image_Url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `price` decimal(10, 2) NOT NULL,
  `intro` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `create_user` bigint NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of products
-- ----------------------------
INSERT INTO `products` VALUES (1, 'asd', 'https://p5.music.126.net/obj/wonDlsKUwrLClGjCm8Kx/63140429932/9ef7/052f/7e1d/179240ee6034b74a936a0700f2b35c49.jpg?imageView&quality=89', 99.00, '1', 0);
INSERT INTO `products` VALUES (2, 'qwe', 'https://p5.music.126.net/obj/wonDlsKUwrLClGjCm8Kx/76784263619/0dae/a494/2d2c/237b372d5a04f4a46178a04d92da16d1.jpg?imageView&quality=89', 121.00, '2', 0);
INSERT INTO `products` VALUES (3, '棍母', 'images/gunmu.jpg', 0.00, '3', 0);

-- ----------------------------
-- Table structure for roles
-- ----------------------------
DROP TABLE IF EXISTS `roles`;
CREATE TABLE `roles`  (
  `id` bigint NOT NULL COMMENT '角色ID',
  `view_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '角色名称，如 管理员',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '角色标识',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 1正常',
  `data_scope` tinyint NULL DEFAULT 1 COMMENT '数据权限: 1全部 2部门 3部门及子部门 4仅本人 5自定义',
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `view_name`(`view_name` ASC) USING BTREE,
  UNIQUE INDEX `name`(`name` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of roles
-- ----------------------------
INSERT INTO `roles` VALUES (1, 'membership secretary', 'ROLE_MEMBERSHIP_SECRETARY', 1, 1, '2026-03-26 11:34:19', '2026-03-26 11:34:19');
INSERT INTO `roles` VALUES (2, 'coach', 'ROLE_COACH', 1, 1, '2026-03-26 11:34:19', '2026-03-26 11:34:19');
INSERT INTO `roles` VALUES (4, 'schedule assistant', 'ROLE_SCHEDULE_ASSISTANT', 1, 1, '2026-03-26 11:34:19', '2026-03-26 11:34:19');
INSERT INTO `roles` VALUES (5, 'member', 'ROLE_MEMBER', 1, 1, '2026-03-26 11:34:19', '2026-03-26 11:34:19');

-- ----------------------------
-- Table structure for roles_funcs
-- ----------------------------
DROP TABLE IF EXISTS `roles_funcs`;
CREATE TABLE `roles_funcs`  (
  `roles_id` bigint NOT NULL COMMENT 'roles.id',
  `funcs_id` bigint NOT NULL COMMENT 'funcs.id',
  PRIMARY KEY (`roles_id`, `funcs_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of roles_funcs
-- ----------------------------
INSERT INTO `roles_funcs` VALUES (1, 100);
INSERT INTO `roles_funcs` VALUES (1, 101);
INSERT INTO `roles_funcs` VALUES (1, 102);
INSERT INTO `roles_funcs` VALUES (1, 103);
INSERT INTO `roles_funcs` VALUES (1, 104);
INSERT INTO `roles_funcs` VALUES (1, 105);
INSERT INTO `roles_funcs` VALUES (1, 106);
INSERT INTO `roles_funcs` VALUES (1, 107);
INSERT INTO `roles_funcs` VALUES (1, 108);
INSERT INTO `roles_funcs` VALUES (1, 109);
INSERT INTO `roles_funcs` VALUES (1, 200);
INSERT INTO `roles_funcs` VALUES (1, 201);
INSERT INTO `roles_funcs` VALUES (1, 202);
INSERT INTO `roles_funcs` VALUES (1, 3000001);
INSERT INTO `roles_funcs` VALUES (1, 3000101);
INSERT INTO `roles_funcs` VALUES (1, 3000102);
INSERT INTO `roles_funcs` VALUES (1, 3000103);
INSERT INTO `roles_funcs` VALUES (1, 3000104);
INSERT INTO `roles_funcs` VALUES (1, 3000105);
INSERT INTO `roles_funcs` VALUES (1, 3000201);
INSERT INTO `roles_funcs` VALUES (1, 3000202);
INSERT INTO `roles_funcs` VALUES (1, 3000203);
INSERT INTO `roles_funcs` VALUES (1, 3000204);
INSERT INTO `roles_funcs` VALUES (1, 3000205);
INSERT INTO `roles_funcs` VALUES (2, 100);
INSERT INTO `roles_funcs` VALUES (2, 106);
INSERT INTO `roles_funcs` VALUES (2, 107);
INSERT INTO `roles_funcs` VALUES (2, 108);
INSERT INTO `roles_funcs` VALUES (2, 200);
INSERT INTO `roles_funcs` VALUES (2, 201);
INSERT INTO `roles_funcs` VALUES (2, 202);
INSERT INTO `roles_funcs` VALUES (4, 100);
INSERT INTO `roles_funcs` VALUES (4, 106);
INSERT INTO `roles_funcs` VALUES (5, 100);
INSERT INTO `roles_funcs` VALUES (5, 106);

-- ----------------------------
-- Table structure for sections
-- ----------------------------
DROP TABLE IF EXISTS `sections`;
CREATE TABLE `sections`  (
  `id` bigint NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `section_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_section_type`(`section_type` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sections
-- ----------------------------
INSERT INTO `sections` VALUES (7000000000000000001, 'Senior Section', 'SENIOR', 'Senior club section and senior teams.');
INSERT INTO `sections` VALUES (7000000000000000002, 'Junior Section', 'JUNIOR', 'Junior club section and junior age-group teams.');

-- ----------------------------
-- Table structure for system_role_change_requests
-- ----------------------------
DROP TABLE IF EXISTS `system_role_change_requests`;
CREATE TABLE `system_role_change_requests`  (
  `id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `current_role_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `target_role_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `member_category_context` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `review_note` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `reviewed_by` bigint NULL DEFAULT NULL,
  `requested_at` datetime NOT NULL,
  `reviewed_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_system_role_change_user_status`(`user_id` ASC, `status` ASC) USING BTREE,
  INDEX `idx_system_role_change_status_requested_at`(`status` ASC, `requested_at` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of system_role_change_requests
-- ----------------------------
INSERT INTO `system_role_change_requests` VALUES (2038898497629839361, 3030000000000000002, 'coach', 'member', 'Non-player', 'REJECTED', '1', NULL, 2034180837687955458, '2026-03-31 16:37:37', '2026-03-31 16:38:20');
INSERT INTO `system_role_change_requests` VALUES (2038898755596312578, 3030000000000000002, 'coach', 'member', 'Non-player', 'APPROVED', '1', NULL, 2034180837687955458, '2026-03-31 16:38:39', '2026-03-31 16:43:42');
INSERT INTO `system_role_change_requests` VALUES (2038907441521733634, 3030000000000000002, 'member', 'coach', 'Non-player', 'APPROVED', '1', NULL, 2034180837687955458, '2026-03-31 17:13:10', '2026-03-31 17:13:30');
INSERT INTO `system_role_change_requests` VALUES (2038908065894215681, 3030000000000000003, 'member', 'member secretary', 'Non-player', 'REJECTED', '1', NULL, 2034180837687955458, '2026-03-31 17:15:39', '2026-03-31 17:16:15');
INSERT INTO `system_role_change_requests` VALUES (2038908591700553730, 3030000000000000003, 'member', 'schedule assistant', 'Non-player', 'APPROVED', 'z', NULL, 2034180837687955458, '2026-03-31 17:17:44', '2026-03-31 17:17:54');
INSERT INTO `system_role_change_requests` VALUES (2038908713616388098, 3030000000000000003, 'schedule assistant', 'member', 'Non-player', 'APPROVED', '1', NULL, 2034180837687955458, '2026-03-31 17:18:13', '2026-03-31 17:18:27');
INSERT INTO `system_role_change_requests` VALUES (2042063178028666882, 2042060363415793665, 'member', 'coach', 'Non-player', 'REJECTED', '2132', NULL, 2034180837687955458, '2026-04-09 10:12:56', '2026-04-09 10:13:31');
INSERT INTO `system_role_change_requests` VALUES (2042063393267765249, 2042060363415793665, 'member', 'coach', 'Non-player', 'APPROVED', '1', NULL, 2034180837687955458, '2026-04-09 10:13:47', '2026-04-09 10:20:17');
INSERT INTO `system_role_change_requests` VALUES (2042065132523999233, 2042060363415793665, 'coach', 'schedule assistant', 'Non-player', 'REJECTED', '45364', NULL, 2034180837687955458, '2026-04-09 10:20:42', '2026-04-09 10:23:55');
INSERT INTO `system_role_change_requests` VALUES (2042066021838082049, 2042060363415793665, 'coach', 'schedule assistant', 'Non-player', 'APPROVED', '5\n4', NULL, 2034180837687955458, '2026-04-09 10:24:14', '2026-04-11 07:13:06');
INSERT INTO `system_role_change_requests` VALUES (2042743074824503298, 2042060363415793665, 'schedule assistant', 'coach', 'Non-player', 'REJECTED', 'test', NULL, 2034180837687955458, '2026-04-11 07:14:36', '2026-04-11 08:56:52');
INSERT INTO `system_role_change_requests` VALUES (2042768853176172546, 2042060363415793665, 'schedule assistant', 'coach', 'Non-player', 'REJECTED', '1', NULL, 2034180837687955458, '2026-04-11 08:57:02', '2026-04-11 08:57:24');
INSERT INTO `system_role_change_requests` VALUES (2042769038157561857, 2042060363415793665, 'schedule assistant', 'coach', 'Non-player', 'REJECTED', '1', NULL, 2034180837687955458, '2026-04-11 08:57:46', '2026-04-11 09:21:27');
INSERT INTO `system_role_change_requests` VALUES (2042775065565347841, 2042060363415793665, 'schedule assistant', 'coach', 'Non-player', 'APPROVED', 'p', NULL, 2034180837687955458, '2026-04-11 09:21:43', '2026-04-11 09:21:57');
INSERT INTO `system_role_change_requests` VALUES (2042775175066042369, 2042060363415793665, 'coach', 'member secretary', 'Non-player', 'REJECTED', 'k', NULL, 2034180837687955458, '2026-04-11 09:22:09', '2026-04-11 09:22:23');
INSERT INTO `system_role_change_requests` VALUES (2042778506995974146, 2042060363415793665, 'coach', 'schedule assistant', 'Non-player', 'REJECTED', ';', NULL, 2034180837687955458, '2026-04-11 09:35:24', '2026-04-11 09:35:43');
INSERT INTO `system_role_change_requests` VALUES (2043952301207298049, 2042060363415793665, 'coach', 'member', 'Non-player', 'APPROVED', '1', NULL, 2034180837687955458, '2026-04-14 15:19:38', '2026-04-14 15:19:46');
INSERT INTO `system_role_change_requests` VALUES (2044013306889183233, 2042060363415793665, 'member', 'coach', 'Non-player', 'REJECTED', '1', NULL, 2034180837687955458, '2026-04-14 19:22:03', '2026-04-14 19:22:37');
INSERT INTO `system_role_change_requests` VALUES (2044013846415089666, 2042060363415793665, 'member', 'coach', 'Non-player', 'REJECTED', '1', NULL, 2034180837687955458, '2026-04-14 19:24:12', '2026-04-14 19:24:41');

-- ----------------------------
-- Table structure for team_coaches
-- ----------------------------
DROP TABLE IF EXISTS `team_coaches`;
CREATE TABLE `team_coaches`  (
  `id` bigint NOT NULL,
  `team_id` bigint NOT NULL,
  `coach_user_id` bigint NOT NULL,
  `coach_role` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_team_coach`(`team_id` ASC, `coach_user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of team_coaches
-- ----------------------------
INSERT INTO `team_coaches` VALUES (2041203303711092738, 2040342345568550913, 3030000000000000012, 'ASSISTANT_COACH');
INSERT INTO `team_coaches` VALUES (2041203303711092739, 2040342345568550913, 3030000000000000013, 'ASSISTANT_COACH');
INSERT INTO `team_coaches` VALUES (2041203303711092740, 2040342345568550913, 3030000000000000011, 'HEAD_COACH');
INSERT INTO `team_coaches` VALUES (2044019856437526530, 5000000000000000001, 3030000000000000006, 'ASSISTANT_COACH');
INSERT INTO `team_coaches` VALUES (2044019856437526531, 5000000000000000001, 3030000000000000007, 'ASSISTANT_COACH');
INSERT INTO `team_coaches` VALUES (2044019856437526532, 5000000000000000001, 3030000000000000002, 'HEAD_COACH');
INSERT INTO `team_coaches` VALUES (2046858575074930689, 2041511187917340673, 3030000000000000010, 'ASSISTANT_COACH');
INSERT INTO `team_coaches` VALUES (2046858575074930690, 2041511187917340673, 3030000000000000009, 'ASSISTANT_COACH');
INSERT INTO `team_coaches` VALUES (2046858575074930691, 2041511187917340673, 3030000000000000008, 'HEAD_COACH');

-- ----------------------------
-- Table structure for team_players
-- ----------------------------
DROP TABLE IF EXISTS `team_players`;
CREATE TABLE `team_players`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `team_id` bigint NOT NULL,
  `player_id` bigint NOT NULL,
  `assigned_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `released_at` datetime NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_team_player_assignment`(`team_id` ASC, `player_id` ASC, `assigned_at` ASC) USING BTREE,
  INDEX `idx_team_players_team_status`(`team_id` ASC, `status` ASC, `released_at` ASC) USING BTREE,
  INDEX `idx_team_players_player_status`(`player_id` ASC, `status` ASC, `released_at` ASC) USING BTREE,
  CONSTRAINT `fk_team_players_player` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_team_players_team` FOREIGN KEY (`team_id`) REFERENCES `teams` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2046859312093835267 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of team_players
-- ----------------------------
INSERT INTO `team_players` VALUES (1, 5000000000000000001, 2033184646938587138, '2026-04-07 20:50:37', NULL, 'ACTIVE');
INSERT INTO `team_players` VALUES (2, 5000000000000000001, 4030000000000000001, '2026-04-07 20:50:37', NULL, 'ACTIVE');
INSERT INTO `team_players` VALUES (4, 2040342345568550913, 4030000000000000006, '2026-04-07 20:50:37', NULL, 'ACTIVE');
INSERT INTO `team_players` VALUES (5, 2040342345568550913, 4030000000000000009, '2026-04-07 20:50:37', NULL, 'ACTIVE');
INSERT INTO `team_players` VALUES (2041511187946700801, 2041511187917340673, 4030000000000000002, '2026-04-07 21:39:31', NULL, 'ACTIVE');
INSERT INTO `team_players` VALUES (2046859312093835265, 5000000000000000001, 4030000000000000007, '2026-04-22 15:51:03', NULL, 'ACTIVE');
INSERT INTO `team_players` VALUES (2046859312093835266, 5000000000000000001, 4030000000000000004, '2026-04-22 15:51:03', NULL, 'ACTIVE');

-- ----------------------------
-- Table structure for teams
-- ----------------------------
DROP TABLE IF EXISTS `teams`;
CREATE TABLE `teams`  (
  `id` bigint NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `section_id` bigint NULL DEFAULT NULL,
  `age_group` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_team_name`(`name` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teams
-- ----------------------------
INSERT INTO `teams` VALUES (2040342345568550913, '2', 7000000000000000002, '2', '', 'ACTIVE');
INSERT INTO `teams` VALUES (2041511187917340673, '1', 7000000000000000002, '1', '', 'ACTIVE');
INSERT INTO `teams` VALUES (5000000000000000001, 'Senior Development Squad', 7000000000000000001, 'Senior / Mixed', 'Core demonstration team with a complete coaching group and current player roster.', 'ACTIVE');

-- ----------------------------
-- Table structure for training_attendances
-- ----------------------------
DROP TABLE IF EXISTS `training_attendances`;
CREATE TABLE `training_attendances`  (
  `id` bigint NOT NULL,
  `training_id` bigint NOT NULL,
  `player_id` bigint NOT NULL,
  `attendance_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'PLANNED',
  `attendance_minutes` int NOT NULL DEFAULT 0,
  `remarks` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_training_player`(`training_id` ASC, `player_id` ASC) USING BTREE,
  INDEX `idx_training_attendances_training_id`(`training_id` ASC) USING BTREE,
  INDEX `idx_training_attendances_player_id`(`player_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of training_attendances
-- ----------------------------
INSERT INTO `training_attendances` VALUES (2040842812572655618, 2040842812522323970, 4030000000000000001, 'PRESENT', 9999, NULL, '2026-04-06 01:23:38', '2026-04-06 01:50:50');
INSERT INTO `training_attendances` VALUES (2040842812572655619, 2040842812522323970, 4030000000000000002, 'PRESENT', 0, NULL, '2026-04-06 01:23:38', '2026-04-06 01:25:31');
INSERT INTO `training_attendances` VALUES (2040849618770419713, 2040842812522323970, 2033184646938587138, 'PRESENT', 0, NULL, '2026-04-06 01:50:40', '2026-04-06 01:50:59');
INSERT INTO `training_attendances` VALUES (2040851682858635265, 700000000000000001, 2033184646938587138, 'PRESENT', 0, NULL, '2026-04-06 01:58:53', '2026-04-06 02:08:26');
INSERT INTO `training_attendances` VALUES (2040851682858635266, 700000000000000001, 4030000000000000001, 'PRESENT', 0, NULL, '2026-04-06 01:58:53', '2026-04-06 02:08:26');
INSERT INTO `training_attendances` VALUES (2040851682858635267, 700000000000000001, 4030000000000000002, 'PRESENT', 0, NULL, '2026-04-06 01:58:53', '2026-04-06 02:08:26');
INSERT INTO `training_attendances` VALUES (2041077299378192385, 2041077299256557570, 2033184646938587138, 'PLANNED', 0, NULL, '2026-04-06 16:55:24', '2026-04-06 16:55:24');
INSERT INTO `training_attendances` VALUES (2041077299394969601, 2041077299256557570, 4030000000000000001, 'PLANNED', 0, NULL, '2026-04-06 16:55:24', '2026-04-06 16:55:24');
INSERT INTO `training_attendances` VALUES (2041514799481577476, 2041514799481577474, 4030000000000000001, 'PLANNED', 0, 'a\'s\'da\'s\'d', '2026-04-07 21:53:52', '2026-04-07 21:54:29');
INSERT INTO `training_attendances` VALUES (2044028715520557057, 2044028715487002626, 4030000000000000001, 'LATE', 11, '1', '2026-04-14 20:23:16', '2026-04-14 20:24:08');
INSERT INTO `training_attendances` VALUES (2044028715520557058, 2044028715487002626, 2033184646938587138, 'PRESENT', 52, '1', '2026-04-14 20:23:16', '2026-04-14 20:24:08');

-- ----------------------------
-- Table structure for training_records
-- ----------------------------
DROP TABLE IF EXISTS `training_records`;
CREATE TABLE `training_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `training_id` bigint NOT NULL,
  `focus` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `activities` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `accidents_injuries` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_training_record_training_id`(`training_id` ASC) USING BTREE,
  CONSTRAINT `fk_training_records_training` FOREIGN KEY (`training_id`) REFERENCES `trainings` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2044028715503779843 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of training_records
-- ----------------------------
INSERT INTO `training_records` VALUES (1, 700000000000000001, 'Defensive line shape and kick chase timing', 'Full-team field session with team-first selection and individual adjustments.', NULL, NULL, '2026-04-07 20:50:37', '2026-04-07 20:50:37');
INSERT INTO `training_records` VALUES (2, 700000000000000002, 'Contact detail, ruck speed, and recovery habits', 'Completed training used for attendance demonstration.', NULL, NULL, '2026-04-07 20:50:37', '2026-04-07 20:50:37');
INSERT INTO `training_records` VALUES (3, 2040842812522323970, 's', NULL, NULL, NULL, '2026-04-07 20:50:37', '2026-04-07 20:50:37');
INSERT INTO `training_records` VALUES (4, 2041077299256557570, 'a', 'a', '12321', '111222', '2026-04-07 20:50:37', '2026-04-07 20:50:37');
INSERT INTO `training_records` VALUES (2041514799481577475, 2041514799481577474, 'a\'s\'da\'s\'d', 'a\'s\'da\'s\'d', 'a\'s\'da\'s\'d', 'a\'s\'da\'s\'d', '2026-04-07 21:53:52', '2026-04-07 21:53:52');
INSERT INTO `training_records` VALUES (2044028715503779842, 2044028715487002626, '1', NULL, '1', NULL, '2026-04-14 20:23:16', '2026-04-14 20:23:16');

-- ----------------------------
-- Table structure for trainings
-- ----------------------------
DROP TABLE IF EXISTS `trainings`;
CREATE TABLE `trainings`  (
  `id` bigint NOT NULL,
  `team_id` bigint NOT NULL,
  `coach_user_id` bigint NOT NULL DEFAULT 0,
  `title` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `training_date` datetime NOT NULL,
  `end_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `venue` varchar(160) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'SCHEDULED',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_trainings_team_id`(`team_id` ASC) USING BTREE,
  INDEX `idx_trainings_training_date`(`training_date` ASC) USING BTREE,
  INDEX `idx_trainings_coach_user_id`(`coach_user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of trainings
-- ----------------------------
INSERT INTO `trainings` VALUES (700000000000000001, 5000000000000000001, 3030000000000000002, 'Unit Shape and Kick Chase', '2026-04-08 19:00:00', '2026-04-08 21:00:00', 'Main Club Pitch', 'CANCELLED', '2026-04-05 23:15:50', '2026-04-06 02:08:50');
INSERT INTO `trainings` VALUES (700000000000000002, 5000000000000000001, 3030000000000000002, 'Contact and Breakdown Review', '2026-04-02 18:30:00', '2026-04-06 01:43:17', 'Indoor Contact Hall', 'COMPLETED', '2026-04-05 23:15:50', '2026-04-05 23:37:05');
INSERT INTO `trainings` VALUES (2040842812522323970, 5000000000000000001, 3030000000000000002, 's', '2026-04-06 01:23:00', '2026-04-06 01:43:00', 'wt3', 'COMPLETED', '2026-04-06 01:23:38', '2026-04-06 01:56:42');
INSERT INTO `trainings` VALUES (2041077299256557570, 5000000000000000001, 3030000000000000002, 'a', '2026-04-06 16:55:00', '2026-04-06 22:55:00', 'wt3', 'COMPLETED', '2026-04-06 16:55:24', '2026-04-09 09:21:32');
INSERT INTO `trainings` VALUES (2041514799481577474, 5000000000000000001, 3030000000000000002, 'a\'s\'da\'s\'d', '2026-04-24 21:53:00', '2026-04-25 21:53:00', 'a\'s\'d\'da\'s\'d', 'CANCELLED', '2026-04-07 21:53:52', '2026-04-09 09:21:58');
INSERT INTO `trainings` VALUES (2044028715487002626, 5000000000000000001, 3030000000000000002, '3321', '2026-04-14 20:22:00', '2026-04-14 23:23:00', 'qweqwe', 'SCHEDULED', '2026-04-14 20:23:16', '2026-04-14 20:23:16');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint NOT NULL COMMENT '主键ID (雪花算法)',
  `sru_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'SRU号码 (系统的唯一登录凭证)',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '电子邮箱',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码 (完美兼容32位MD5密文)',
  `salt` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '密码加密盐',
  `member_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'Non-player',
  `nick_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '会员姓名/昵称',
  `dob` date NOT NULL COMMENT '出生日期',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '详细地址',
  `postcode` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '邮政编码',
  `tel_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '座机号码',
  `mobile_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '手机号码',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'images/default-avatar.png' COMMENT '用户头像',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sru_number`(`sru_number` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Simply Rugby 会员基础表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (2031975596573855746, '12321', 'abc@123.com', '255411fc0569d036b9289eb0a385a4a6', '1481320', 'Player', 'zzz-final', '2005-01-26', 'updated addr', '9999', '1234321', '999999', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (2034180837687955458, '111111', '2379141671@qq.com', '981add705b0638e8caaa1be0705edf4b', 'demo2026', 'Non-player', 'zhw', '2005-01-26', 'aaa', '315000', '0167', '0167', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (2042060363415793665, '1232312312', 'test@test.com', 'afa97c3a2ab22dae253fa86ae69e603f', '1005140', 'Non-player', 'test', '2004-06-09', '123123123', '1231231231', '1231231231', '6453733657', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (2042061713339953153, '12312312312', 'test2@test.com', '843dd74828ad862aad1ea4d098165623', '6806690', 'Non-player', 'test2', '2006-03-11', '123123123', '1231231', '1231231', '123123123', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (2042062316019494914, 'SRU-CODEX-1775700570', 'codex.menu.1775700570@simply-rugby.local', '2160d33f512ebb80c6520a23731f44fb', '7947840', 'Non-player', 'codex_menu_test', '1998-01-02', '1 Test Street', 'G1 1AA', '01410000000', '07100000000', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (2042062707201265666, 'SRU-CODEX-FIX-1775700662', 'codex.menu.fix.1775700662@simply-rugby.local', '5acff17aceaeb3f105fd018cc1487daa', '2340270', 'Non-player', 'codex_menu_fix', '1998-01-02', '2 Test Street', 'G1 1AB', '01410000001', '07100000001', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (2044366453008605185, '12321122', '1@1.com', 'ded4a1c435f12cac8d25010dfc0103ef', '9978420', 'Non-player', 'test2', '2026-04-15', '12321', '12321', '1', '1', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (2044652522836852738, '12321aa', '12123@1.com', '832567774abe4c5bfaddbcf3c8207397', '9079230', 'Non-player', 'test3', '2026-04-15', '12321', '12321', '1打完', '瑟夫', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000001, 'SA-001', 'schedule.assistant.demo@simply-rugby.local', '981add705b0638e8caaa1be0705edf4b', 'demo2026', 'Non-player', 'schedule_assistant_demo', '1988-06-15', '12 Fixture Lane, Glasgow', 'G11 1AA', '01410000001', '07100000001', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000002, 'CO-001', 'coach.demo@simply-rugby.local', '981add705b0638e8caaa1be0705edf4b', 'demo2026', 'Non-player', 'coach_demo', '1985-03-09', '8 Coach Street, Glasgow', 'G12 2BB', '01410000002', '07100000002', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000003, 'PL-001', 'player.demo@simply-rugby.local', '981add705b0638e8caaa1be0705edf4b', 'demo2026', 'Player', 'player_demo', '2003-10-01', '22 Player Road, Glasgow', 'G13 3CC', '01410000003', '07100000003', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000004, 'JP-001', 'junior.demo@simply-rugby.local', '981add705b0638e8caaa1be0705edf4b', 'demo2026', 'Junior Player', 'junior_player_demo', '2005-01-04', '31 Junior Court, Glasgow', 'G14 4DD', '01410000004', '07100000004', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000005, 'NP-001', 'member.demo@simply-rugby.local', '981add705b0638e8caaa1be0705edf4b', 'demo2026', 'Non-player', 'non_player_demo', '1994-11-30', '44 Member Avenue, Glasgow', 'G15 5EE', '01410000005', '07100000005', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000006, 'SRU-COACH-002', 'coach.assistant.one@simply-rugby.local', '4882b8036fdeaeb398cf11c677ae9c75', '1000006', 'Non-player', 'coach_assistant_one', '1990-04-16', 'Coach Lane 2', 'EH1 2CD', '0131000002', '07100000002', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000007, 'SRU-COACH-003', 'coach.assistant.two@simply-rugby.local', '83f705aa0a7a434d28e615ca38044618', '1000007', 'Non-player', 'coach_assistant_two', '1988-09-08', 'Coach Lane 3', 'EH1 3CD', '0131000003', '07100000003', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000008, 'SRU-COACH-004', 'coach.head.one@simply-rugby.local', '6eff68fb061ddcaf7f1edafe0af0b4d6', '1000008', 'Non-player', 'coach_head_one', '1985-03-15', 'Head Coach Lane 1', 'EH2 1AA', '0131000101', '07100000101', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000009, 'SRU-COACH-005', 'coach.assistant.three@simply-rugby.local', '9e670cc5173e640282468577b31ab7bb', '1000009', 'Non-player', 'coach_assistant_three', '1989-06-11', 'Assistant Lane 3', 'EH2 1AB', '0131000102', '07100000102', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000010, 'SRU-COACH-006', 'coach.assistant.four@simply-rugby.local', '2c51256f849da56a04aa8250f9a4e000', '1000010', 'Non-player', 'coach_assistant_four', '1991-02-18', 'Assistant Lane 4', 'EH2 1AC', '0131000103', '07100000103', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000011, 'SRU-COACH-007', 'coach.head.two@simply-rugby.local', 'de91c4bfd85502ef156810395437f017', '1000011', 'Non-player', 'coach_head_two', '1984-09-22', 'Head Coach Lane 2', 'EH2 2AA', '0131000201', '07100000201', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000012, 'SRU-COACH-008', 'coach.assistant.five@simply-rugby.local', 'c25df14e50cccab263c2002c1e2cfe3c', '1000012', 'Non-player', 'coach_assistant_five', '1990-07-09', 'Assistant Lane 5', 'EH2 2AB', '0131000202', '07100000202', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000013, 'SRU-COACH-009', 'coach.assistant.six@simply-rugby.local', '946daee6ff48e0624f851d6d12064b30', '1000013', 'Non-player', 'coach_assistant_six', '1992-11-03', 'Assistant Lane 6', 'EH2 2AC', '0131000203', '07100000203', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000014, 'SRU-PLY-004', 'player.teamone.one@simply-rugby.local', '6d9ad42d0a9a28b3387bec1c2a4409a2', '1000014', 'Player', 'player_teamone_one', '2001-01-15', 'Player Street 1', 'EH3 1AA', '0132000101', '07200000101', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000015, 'SRU-PLY-005', 'player.teamone.two@simply-rugby.local', '880dd205aa09f7410f111953d18d7388', '1000015', 'Player', 'player_teamone_two', '2002-05-20', 'Player Street 2', 'EH3 1AB', '0132000102', '07200000102', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000016, 'SRU-JR-002', 'junior.teamone.one@simply-rugby.local', '9888e957bf258ac89907a104b061f960', '1000016', 'Junior Player', 'junior_teamone_one', '2011-03-12', 'Junior Street 1', 'EH3 1AC', '0132000103', '07200000103', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000017, 'SRU-PLY-006', 'player.teamtwo.one@simply-rugby.local', '47bb73898c889abce4c23affac581c71', '1000017', 'Player', 'player_teamtwo_one', '2000-08-08', 'Player Street 3', 'EH3 2AA', '0132000201', '07200000201', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000018, 'SRU-PLY-007', 'player.teamtwo.two@simply-rugby.local', '15cee6e43bd22a2e1826ac3c1fbf5559', '1000018', 'Player', 'player_teamtwo_two', '2003-04-14', 'Player Street 4', 'EH3 2AB', '0132000202', '07200000202', 'images/default-avatar.png', 'ACTIVE');
INSERT INTO `users` VALUES (3030000000000000019, 'SRU-JR-003', 'junior.teamtwo.one@simply-rugby.local', 'db3239b673cdfeb18a875db63c696567', '1000019', 'Junior Player', 'junior_teamtwo_one', '2010-10-28', 'Junior Street 2', 'EH3 2AC', '0132000203', '07200000203', 'images/default-avatar.png', 'ACTIVE');

-- ----------------------------
-- Table structure for users_roles
-- ----------------------------
DROP TABLE IF EXISTS `users_roles`;
CREATE TABLE `users_roles`  (
  `users_id` bigint NOT NULL COMMENT 'users.id',
  `roles_id` bigint NOT NULL COMMENT 'roles.id',
  PRIMARY KEY (`users_id`, `roles_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users_roles
-- ----------------------------
INSERT INTO `users_roles` VALUES (2031975596573855746, 5);
INSERT INTO `users_roles` VALUES (2034180837687955458, 1);
INSERT INTO `users_roles` VALUES (2042060363415793665, 5);
INSERT INTO `users_roles` VALUES (2042061713339953153, 5);
INSERT INTO `users_roles` VALUES (2042062316019494914, 5);
INSERT INTO `users_roles` VALUES (2042062707201265666, 5);
INSERT INTO `users_roles` VALUES (2044366453008605185, 5);
INSERT INTO `users_roles` VALUES (2044652522836852738, 5);
INSERT INTO `users_roles` VALUES (3030000000000000001, 4);
INSERT INTO `users_roles` VALUES (3030000000000000002, 2);
INSERT INTO `users_roles` VALUES (3030000000000000003, 5);
INSERT INTO `users_roles` VALUES (3030000000000000004, 5);
INSERT INTO `users_roles` VALUES (3030000000000000005, 5);
INSERT INTO `users_roles` VALUES (3030000000000000006, 2);
INSERT INTO `users_roles` VALUES (3030000000000000007, 2);
INSERT INTO `users_roles` VALUES (3030000000000000008, 2);
INSERT INTO `users_roles` VALUES (3030000000000000009, 2);
INSERT INTO `users_roles` VALUES (3030000000000000010, 2);
INSERT INTO `users_roles` VALUES (3030000000000000011, 2);
INSERT INTO `users_roles` VALUES (3030000000000000012, 2);
INSERT INTO `users_roles` VALUES (3030000000000000013, 2);
INSERT INTO `users_roles` VALUES (3030000000000000014, 5);
INSERT INTO `users_roles` VALUES (3030000000000000015, 5);
INSERT INTO `users_roles` VALUES (3030000000000000016, 5);
INSERT INTO `users_roles` VALUES (3030000000000000017, 5);
INSERT INTO `users_roles` VALUES (3030000000000000018, 5);
INSERT INTO `users_roles` VALUES (3030000000000000019, 5);

SET FOREIGN_KEY_CHECKS = 1;
