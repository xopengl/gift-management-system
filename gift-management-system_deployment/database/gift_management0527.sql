/*
 Navicat Premium Data Transfer

 Source Server         : gift
 Source Server Type    : MySQL
 Source Server Version : 90700 (9.7.0)
 Source Host           : 172.16.253.24:3306
 Source Schema         : gift_management

 Target Server Type    : MySQL
 Target Server Version : 90700 (9.7.0)
 File Encoding         : 65001

 Date: 27/05/2026 18:49:36
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for expense
-- ----------------------------
DROP TABLE IF EXISTS `expense`;
CREATE TABLE `expense`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NULL DEFAULT NULL COMMENT '所属项目ID',
  `expense_time` datetime NOT NULL COMMENT '支出时间',
  `amount` decimal(12, 2) NOT NULL COMMENT '支出金额',
  `purpose` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用途说明',
  `category_id` bigint NULL DEFAULT NULL COMMENT '支出分类ID',
  `payee` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '领用人/收款人',
  `payment_method` tinyint NULL DEFAULT 1 COMMENT '支付方式：1-现金，2-转账，3-刷卡，4-其他',
  `supplier` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '供应商',
  `invoice_info` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发票信息',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人ID',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NULL DEFAULT 0 COMMENT '是否删除：1-是，0-否',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_expense_time`(`expense_time` ASC) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_payee`(`payee` ASC) USING BTREE,
  INDEX `idx_payment_method`(`payment_method` ASC) USING BTREE,
  INDEX `idx_project_id`(`project_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '办事支出表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of expense
-- ----------------------------
INSERT INTO `expense` VALUES (1, 1, '2026-05-26 12:03:40', 165.00, '买猪肉', 1, '采购员', 1, '县城南菜市猪肉摊', '2026052601', '80斤', 1, '2026-05-26 12:04:58', 1, '2026-05-27 11:06:56', 0);
INSERT INTO `expense` VALUES (2, 1, '2026-05-26 15:30:49', 240.00, '买烟', 8, '采购员', 2, '县烟酒店', '2026052602', '支付宝，2条烟', 1, '2026-05-26 15:32:31', 1, '2026-05-27 11:06:59', 0);
INSERT INTO `expense` VALUES (3, 1, '2026-05-27 11:24:31', 200.00, '买酒', 2, '采购员', 2, '县烟酒店', '2025052701', '50斤', 1, '2026-05-27 11:25:42', 1, '2026-05-27 11:25:42', 0);
INSERT INTO `expense` VALUES (4, 1, '2026-05-27 15:33:18', 4600.00, '一条龙服务厨师及餐服', 3, '一条龙老板', 2, '村一条龙', '20260527001', '', 1, '2026-05-27 15:34:55', 1, '2026-05-27 15:34:55', 0);
INSERT INTO `expense` VALUES (5, 1, '2026-05-27 15:36:05', 1200.00, '租车', 4, '租车人员', 3, '县租车公司', '20260527002', '', 1, '2026-05-27 15:36:52', 1, '2026-05-27 15:36:52', 0);
INSERT INTO `expense` VALUES (6, 1, '2026-05-27 15:36:54', 600.00, '摄影摄像', 6, '摄像摄像', 4, '摄像摄像', '20260527004', '', 1, '2026-05-27 15:37:46', 1, '2026-05-27 15:37:46', 0);
INSERT INTO `expense` VALUES (7, 1, '2026-05-27 15:37:48', 800.00, '化妆', 7, '化妆店老板', 3, '化妆', '20260527005', '', 1, '2026-05-27 15:38:28', 1, '2026-05-27 15:38:28', 0);
INSERT INTO `expense` VALUES (8, 1, '2026-05-27 15:38:42', 1000.00, '糖果礼品', 8, '糖果礼品老板', 1, '糖果礼品店', '20260527008', '', 1, '2026-05-27 15:39:21', 1, '2026-05-27 15:39:21', 0);
INSERT INTO `expense` VALUES (9, 1, '2026-05-27 15:39:38', 500.00, '烟花爆竹', 10, '烟花爆竹老板', 1, '烟花爆竹店', '20260527009', '', 1, '2026-05-27 15:40:11', 1, '2026-05-27 15:40:11', 0);
INSERT INTO `expense` VALUES (10, 1, '2026-05-27 15:40:13', 900.00, '烟花爆竹', 12, '招待员', 1, '县酒店', '20260527010', '', 1, '2026-05-27 15:41:11', 1, '2026-05-27 15:41:11', 0);
INSERT INTO `expense` VALUES (11, 1, '2026-05-27 15:41:11', 1500.00, '其他支出', 13, '办事员', 4, '其他支出', '20260527011', '', 1, '2026-05-27 15:41:47', 1, '2026-05-27 15:41:47', 0);

-- ----------------------------
-- Table structure for expense_category
-- ----------------------------
DROP TABLE IF EXISTS `expense_category`;
CREATE TABLE `expense_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类编码',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类描述',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序号',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NULL DEFAULT 0 COMMENT '是否删除：1-是，0-否',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `category_code`(`category_code` ASC) USING BTREE,
  INDEX `idx_sort_order`(`sort_order` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支出分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of expense_category
-- ----------------------------
INSERT INTO `expense_category` VALUES (1, 'FOOD', '食材采购', '肉类、蔬菜、调料等食材采购费用', 1, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (2, 'DRINK', '酒水饮料', '白酒、啤酒、饮料等采购费用', 2, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (3, 'YITIAOLONG', '一条龙服务', '农村红白事宴席承包服务，包含桌椅、餐具、厨师等', 3, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (4, 'VEHICLE', '车辆租赁', '婚车、大巴等车辆租赁费用', 4, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (5, 'DECORATION', '场地布置', '场地装饰、鲜花、气球等布置费用', 5, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (6, 'PHOTO', '摄影摄像', '婚礼摄影、摄像服务费用', 6, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (7, 'MAKEUP', '化妆造型', '新娘化妆、发型设计费用', 7, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (8, 'CANDY', '糖果礼品', '喜糖、回礼、伴手礼等费用', 8, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (9, 'INVITATION', '请柬印刷', '请柬、喜字、红包等印刷品费用', 9, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (10, 'FIREWORKS', '烟花爆竹', '鞭炮、烟花等喜庆用品费用', 10, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (11, 'ENTERTAINMENT', '演艺娱乐', '乐队、主持人、表演等娱乐费用', 11, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (12, 'ACCOMMODATION', '住宿费用', '外地亲友住宿费用', 12, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `expense_category` VALUES (13, 'OTHER', '其他支出', '其他未分类支出', 99, 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);

-- ----------------------------
-- Table structure for gift_income
-- ----------------------------
DROP TABLE IF EXISTS `gift_income`;
CREATE TABLE `gift_income`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NULL DEFAULT NULL COMMENT '所属项目ID',
  `record_time` datetime NOT NULL COMMENT '记录时间',
  `guest_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客人姓名',
  `relationship` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '与主人关系',
  `amount` decimal(12, 2) NOT NULL COMMENT '礼金金额',
  `payment_type` tinyint NULL DEFAULT 1 COMMENT '支付方式：1-现金，2-转账，3-其他',
  `receiver` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '经手人',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人ID',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NULL DEFAULT 0 COMMENT '是否删除：1-是，0-否',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_record_time`(`record_time` ASC) USING BTREE,
  INDEX `idx_guest_name`(`guest_name` ASC) USING BTREE,
  INDEX `idx_relationship`(`relationship` ASC) USING BTREE,
  INDEX `idx_payment_type`(`payment_type` ASC) USING BTREE,
  INDEX `idx_project_id`(`project_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '礼金收入表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gift_income
-- ----------------------------
INSERT INTO `gift_income` VALUES (1, 1, '2026-05-26 12:03:01', '女儿一', '亲戚', 500.00, 1, '收款员', '', 1, '2026-05-26 12:03:28', 1, '2026-05-27 11:06:28', 0);
INSERT INTO `gift_income` VALUES (2, 1, '2026-05-26 15:28:41', '外孙一', '亲戚', 200.00, 2, '收款员', '微信', 1, '2026-05-26 15:30:02', 1, '2026-05-27 11:06:31', 0);
INSERT INTO `gift_income` VALUES (3, 1, '2026-05-27 11:23:54', '邻居一', '邻居', 200.00, 1, '收款员', '', 1, '2026-05-27 11:24:16', 1, '2026-05-27 11:24:16', 0);
INSERT INTO `gift_income` VALUES (4, 1, '2026-05-27 15:26:11', '朋友一', '朋友', 200.00, 1, '收款员', '', 1, '2026-05-27 15:26:34', 1, '2026-05-27 15:26:34', 0);
INSERT INTO `gift_income` VALUES (5, 1, '2026-05-27 15:26:35', '朋友二', '朋友', 200.00, 2, '收款员', '支付宝', 1, '2026-05-27 15:26:53', 1, '2026-05-27 15:26:53', 0);
INSERT INTO `gift_income` VALUES (6, 1, '2026-05-27 15:26:54', '同事一', '同事', 200.00, 2, '收款员', '微信', 1, '2026-05-27 15:27:14', 1, '2026-05-27 15:27:14', 0);
INSERT INTO `gift_income` VALUES (7, 1, '2026-05-27 15:27:18', '领导一', '同事', 1000.00, 1, '收款员', '', 1, '2026-05-27 15:27:36', 1, '2026-05-27 15:27:36', 0);
INSERT INTO `gift_income` VALUES (8, 1, '2026-05-27 15:27:39', '客人一', '其他', 100.00, 1, '收款员', '邻村客人', 1, '2026-05-27 15:28:15', 1, '2026-05-27 15:28:15', 0);
INSERT INTO `gift_income` VALUES (9, 1, '2026-05-27 15:29:15', '领导二', '同事', 1000.00, 3, '收款员', '帮带', 1, '2026-05-27 15:29:38', 1, '2026-05-27 15:29:38', 0);

-- ----------------------------
-- Table structure for project
-- ----------------------------
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '项目编码',
  `project_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '项目名称',
  `project_type` tinyint NOT NULL DEFAULT 1 COMMENT '项目类型:1-红事,2-白事',
  `start_date` date NULL DEFAULT NULL COMMENT '开始日期',
  `end_date` date NULL DEFAULT NULL COMMENT '结束日期',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '项目描述',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态:0-已归档,1-进行中',
  `archive_time` datetime NULL DEFAULT NULL COMMENT '归档时间',
  `archive_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '归档人',
  `archive_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '归档原因',
  `created_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '创建人',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '更新人',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '删除标记:0-正常,1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_project_code`(`project_code` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_project_type`(`project_type` ASC) USING BTREE,
  INDEX `idx_created_time`(`created_time` ASC) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of project
-- ----------------------------
INSERT INTO `project` VALUES (1, 'XM20260526000', '默认项目', 1, NULL, NULL, '系统默认项目，用于兼容历史数据', 1, NULL, NULL, NULL, 'system', '2026-05-27 09:14:45', 'system', '2026-05-27 09:14:45', 0);
INSERT INTO `project` VALUES (2, 'XM20260527001', '张府婚礼', 1, '2026-05-29', '2026-05-29', '张府婚礼', 1, NULL, NULL, NULL, 'admin', '2026-05-27 11:50:52', 'admin', '2026-05-27 11:50:52', 0);
INSERT INTO `project` VALUES (3, 'XM20260527002', '文府白事', 2, '2026-05-28', '2026-05-30', '文府白事', 1, NULL, NULL, NULL, 'admin', '2026-05-27 12:16:25', 'admin', '2026-05-27 12:16:25', 0);

-- ----------------------------
-- Table structure for project_operation_log
-- ----------------------------
DROP TABLE IF EXISTS `project_operation_log`;
CREATE TABLE `project_operation_log`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `operation_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型:ARCHIVE-归档,UNARCHIVE-撤回归档',
  `operation_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作人',
  `operation_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `operation_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作IP',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作原因',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_project_id`(`project_id` ASC) USING BTREE,
  INDEX `idx_operation_time`(`operation_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of project_operation_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置键',
  `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '配置值',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '配置说明',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'system.name', '红白事资金收支出管理系统', '系统名称', '2026-05-25 12:52:14', '2026-05-25 12:52:14');
INSERT INTO `sys_config` VALUES (2, 'system.version', '1.0.0', '系统版本', '2026-05-25 12:52:14', '2026-05-25 12:52:14');
INSERT INTO `sys_config` VALUES (3, 'theme.default', 'general', '默认主题', '2026-05-25 12:52:14', '2026-05-25 12:52:14');
INSERT INTO `sys_config` VALUES (4, 'page.size.default', '20', '默认分页大小', '2026-05-25 12:52:14', '2026-05-25 12:52:14');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NULL DEFAULT 0 COMMENT '是否删除：1-是，0-否',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, 'admin', '系统管理员', '拥有所有权限', 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `sys_role` VALUES (2, 'operator', '操作员', '可管理收支数据', 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);
INSERT INTO `sys_role` VALUES (3, 'viewer', '查看员', '仅可查看数据', 1, '2026-05-25 12:52:14', '2026-05-25 12:52:14', 0);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码（加密存储）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `role_id` bigint NULL DEFAULT 1 COMMENT '角色ID',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `theme` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'general' COMMENT '主题：red-红事，white-白事，general-通用',
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人ID',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NULL DEFAULT 0 COMMENT '是否删除：1-是，0-否',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', 'admin123', '系统管理员', NULL, NULL, 1, 1, 'general', '2026-05-27 11:04:55', NULL, NULL, '2026-05-25 12:52:14', NULL, '2026-05-25 12:52:14', 0);

SET FOREIGN_KEY_CHECKS = 1;
