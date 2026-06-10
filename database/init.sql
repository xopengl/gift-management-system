-- ========================================================
-- 红白事资金收支出管理系统 - 数据库初始化脚本
-- 版本: V1.0
-- 日期: 2026-05-24
-- ========================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS gift_management 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE gift_management;

-- ========================================================
-- 1. 礼金收入表 (gift_income)
-- ========================================================
DROP TABLE IF EXISTS `gift_income`;
CREATE TABLE `gift_income` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `record_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
  `guest_name` VARCHAR(50) NOT NULL COMMENT '客人姓名',
  `relationship` VARCHAR(50) NOT NULL COMMENT '与主人关系',
  `amount` DECIMAL(12,2) NOT NULL COMMENT '礼金金额',
  `payment_type` TINYINT NOT NULL DEFAULT 1 COMMENT '礼金形式:1-现金,2-微信,3-支付宝,4-其他',
  `receiver` VARCHAR(50) NOT NULL COMMENT '收礼人',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT NOT NULL COMMENT '创建人ID',
  `update_by` BIGINT NOT NULL COMMENT '更新人ID',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记:0-正常,1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_record_time` (`record_time`),
  KEY `idx_guest_name` (`guest_name`),
  KEY `idx_relationship` (`relationship`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_is_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼金收入表';

-- ========================================================
-- 2. 办事支出表 (expense)
-- ========================================================
DROP TABLE IF EXISTS `expense`;
CREATE TABLE `expense` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `expense_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '支出时间',
  `amount` DECIMAL(12,2) NOT NULL COMMENT '支出金额',
  `purpose` VARCHAR(100) NOT NULL COMMENT '支出用途',
  `category_id` BIGINT DEFAULT NULL COMMENT '用途分类ID',
  `payee` VARCHAR(50) NOT NULL COMMENT '领用人',
  `payment_method` TINYINT NOT NULL DEFAULT 1 COMMENT '支付方式:1-现金,2-转账,3-刷卡,4-其他',
  `supplier` VARCHAR(100) DEFAULT NULL COMMENT '供应商',
  `invoice_info` VARCHAR(200) DEFAULT NULL COMMENT '发票信息',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT NOT NULL COMMENT '创建人ID',
  `update_by` BIGINT NOT NULL COMMENT '更新人ID',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记:0-正常,1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_expense_time` (`expense_time`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_payee` (`payee`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_is_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='办事支出表';

-- ========================================================
-- 3. 用户表 (sys_user)
-- ========================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码(加密存储)',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记:0-正常,1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================================================
-- 4. 角色表 (sys_role)
-- ========================================================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  `permissions` JSON COMMENT '权限列表(JSON数组)',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ========================================================
-- 5. 支出分类表 (expense_category)
-- ========================================================
DROP TABLE IF EXISTS `expense_category`;
CREATE TABLE `expense_category` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_code` VARCHAR(50) NOT NULL COMMENT '分类编码',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_code` (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支出分类表';

-- ========================================================
-- 6. 系统配置表 (sys_config)
-- ========================================================
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '配置说明',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- ========================================================
-- 7. 操作日志表 (sys_log)
-- ========================================================
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
  `operation` VARCHAR(100) NOT NULL COMMENT '操作类型',
  `module` VARCHAR(50) NOT NULL COMMENT '操作模块',
  `content` TEXT COMMENT '操作内容',
  `old_value` TEXT COMMENT '变更前值',
  `new_value` TEXT COMMENT '变更后值',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '浏览器标识',
  `result` TINYINT DEFAULT 1 COMMENT '操作结果:0-失败,1-成功',
  `error_msg` TEXT COMMENT '错误信息',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_module` (`module`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ========================================================
-- 8. 数据字典表 (sys_dict)
-- ========================================================
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dict_type` VARCHAR(50) NOT NULL COMMENT '字典类型',
  `dict_code` VARCHAR(50) NOT NULL COMMENT '字典编码',
  `dict_name` VARCHAR(100) NOT NULL COMMENT '字典名称',
  `dict_value` VARCHAR(100) DEFAULT NULL COMMENT '字典值',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`dict_type`, `dict_code`),
  KEY `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典表';

-- ========================================================
-- 9. 备份记录表 (backup_record)
-- ========================================================
DROP TABLE IF EXISTS `backup_record`;
CREATE TABLE `backup_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `backup_name` VARCHAR(100) NOT NULL COMMENT '备份名称',
  `file_path` VARCHAR(500) NOT NULL COMMENT '备份文件路径',
  `file_size` BIGINT NOT NULL COMMENT '文件大小(字节)',
  `backup_type` TINYINT NOT NULL DEFAULT 1 COMMENT '备份类型:1-手动,2-自动',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-失败,1-成功',
  `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
  PRIMARY KEY (`id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备份记录表';

-- ========================================================
-- 初始化数据
-- ========================================================

-- 初始化角色数据
INSERT INTO `sys_role` (`role_code`, `role_name`, `description`, `permissions`) VALUES
('admin', '系统管理员', '拥有所有权限', '["*"]'),
('finance', '财务管理员', '管理收支记录', '["gift:*","expense:*","public:*","report:*"]'),
('operator', '普通操作员', '日常操作', '["gift:read","gift:create","expense:read","expense:create","public:read"]'),
('viewer', '查看者', '只读权限', '["gift:read","expense:read","public:read","report:read"]');

-- 初始化管理员账号(密码: admin123, BCrypt加密)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role_id`, `create_by`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '系统管理员', 1, 1);

-- 初始化支出分类-城市办事
INSERT INTO `expense_category` (`category_code`, `category_name`, `description`, `sort_order`) VALUES
('EC-001', '餐饮费用', '宴席、酒水等', 1),
('EC-002', '场地费用', '场地租赁、布置等', 2),
('EC-003', '礼仪服务', '司仪、乐队等', 3),
('EC-004', '交通费用', '车辆租赁、接送等', 4),
('EC-005', '住宿费用', '宾客住宿安排', 5),
('EC-006', '礼品费用', '回礼、纪念品等', 6),
('EC-007', '丧葬用品', '寿衣、骨灰盒等（白事）', 7),
('EC-008', '婚庆用品', '婚纱、装饰等（红事）', 8);

-- 初始化支出分类-农村办事
INSERT INTO `expense_category` (`category_code`, `category_name`, `description`, `sort_order`) VALUES
('EC-101', '食材采购', '肉类、蔬菜、调料、米面油等', 101),
('EC-102', '一条龙服务', '宴席承包、桌椅餐具租赁、厨师团队', 102),
('EC-103', '烟酒饮料', '香烟、白酒、啤酒、饮料等', 103),
('EC-104', '纸扎祭品', '纸钱、香烛、花圈、纸扎品等', 104),
('EC-105', '吹鼓手/戏班', '民间乐队、戏曲表演、唢呐班子', 105),
('EC-106', '厨灶用具', '灶台租赁、锅碗瓢盆、燃料等', 106),
('EC-107', '鞭炮烟花', '鞭炮、烟花、爆竹等', 107),
('EC-108', '孝布/红绸', '孝服、孝帽、红绸、喜字等', 108),
('EC-109', '挖墓/抬棺', '挖墓坑、抬棺人员费用', 109),
('EC-110', '风水先生', '选日子、看风水、主持仪式', 110),
('EC-999', '其他费用', '自定义输入', 999);

-- 初始化数据字典-关系
INSERT INTO `sys_dict` (`dict_type`, `dict_code`, `dict_name`, `sort_order`) VALUES
('relationship', 'relative', '亲戚', 1),
('relationship', 'friend', '朋友', 2),
('relationship', 'colleague', '同事', 3),
('relationship', 'neighbor', '邻居', 4),
('relationship', 'classmate', '同学', 5),
('relationship', 'other', '其他', 99);

-- 初始化数据字典-支付方式
INSERT INTO `sys_dict` (`dict_type`, `dict_code`, `dict_name`, `dict_value`, `sort_order`) VALUES
('payment_type', 'cash', '现金', '1', 1),
('payment_type', 'wechat', '微信', '2', 2),
('payment_type', 'alipay', '支付宝', '3', 3),
('payment_type', 'other', '其他', '4', 4);

-- 初始化系统配置-界面主题
INSERT INTO `sys_config` (`config_key`, `config_value`, `description`) VALUES
('system.theme', 'general', '系统界面主题: red-红事主题, white-白事主题, general-通用主题'),
('system.theme.red.primary', '#C41E3A', '红事主题主色调'),
('system.theme.red.secondary', '#FFD700', '红事主题辅助色'),
('system.theme.red.background', '#FFF5F5', '红事主题背景色'),
('system.theme.white.primary', '#4A5568', '白事主题主色调'),
('system.theme.white.secondary', '#A0AEC0', '白事主题辅助色'),
('system.theme.white.background', '#F7FAFC', '白事主题背景色'),
('system.theme.general.primary', '#2B6CB0', '通用主题主色调'),
('system.theme.general.secondary', '#38A169', '通用主题辅助色'),
('system.theme.general.background', '#FFFFFF', '通用主题背景色');

-- ========================================================
-- 数据库初始化完成
-- ========================================================
