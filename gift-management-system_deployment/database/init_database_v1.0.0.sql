-- ==========================================
-- 红白事资金收支出管理系统 - 数据库初始化脚本 v1.0.0
-- 适用于MySQL 8.0+
-- ==========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS gift_management 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE gift_management;

-- ==========================================
-- 1. 用户表 (sys_user)
-- ==========================================
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role_id BIGINT DEFAULT 1 COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    theme VARCHAR(20) DEFAULT 'general' COMMENT '主题：red-红事，white-白事，general-通用',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人ID',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：1-是，0-否',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ==========================================
-- 2. 角色表 (sys_role)
-- ==========================================
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：1-是，0-否'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- ==========================================
-- 3. 礼金收入表 (gift_income)
-- ==========================================
CREATE TABLE IF NOT EXISTS gift_income (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    record_time DATETIME NOT NULL COMMENT '记录时间',
    guest_name VARCHAR(50) NOT NULL COMMENT '客人姓名',
    relationship VARCHAR(20) COMMENT '与主人关系',
    amount DECIMAL(12,2) NOT NULL COMMENT '礼金金额',
    payment_type TINYINT DEFAULT 1 COMMENT '支付方式：1-现金，2-转账，3-其他',
    receiver VARCHAR(50) COMMENT '经手人',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人ID',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：1-是，0-否',
    INDEX idx_record_time (record_time),
    INDEX idx_guest_name (guest_name),
    INDEX idx_relationship (relationship),
    INDEX idx_payment_type (payment_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='礼金收入表';

-- ==========================================
-- 4. 办事支出表 (expense)
-- ==========================================
CREATE TABLE IF NOT EXISTS expense (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    expense_time DATETIME NOT NULL COMMENT '支出时间',
    amount DECIMAL(12,2) NOT NULL COMMENT '支出金额',
    purpose VARCHAR(100) NOT NULL COMMENT '用途说明',
    category_id BIGINT COMMENT '支出分类ID',
    payee VARCHAR(50) COMMENT '领用人/收款人',
    payment_method TINYINT DEFAULT 1 COMMENT '支付方式：1-现金，2-转账，3-刷卡，4-其他',
    supplier VARCHAR(100) COMMENT '供应商',
    invoice_info VARCHAR(200) COMMENT '发票信息',
    remark VARCHAR(500) COMMENT '备注',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by BIGINT COMMENT '更新人ID',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：1-是，0-否',
    INDEX idx_expense_time (expense_time),
    INDEX idx_category_id (category_id),
    INDEX idx_payee (payee),
    INDEX idx_payment_method (payment_method)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='办事支出表';

-- ==========================================
-- 5. 支出分类表 (expense_category)
-- ==========================================
CREATE TABLE IF NOT EXISTS expense_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    category_code VARCHAR(50) NOT NULL UNIQUE COMMENT '分类编码',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：1-是，0-否',
    INDEX idx_sort_order (sort_order),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支出分类表';

-- ==========================================
-- 6. 用户项目关联表 (sys_user_project)
-- ==========================================
CREATE TABLE IF NOT EXISTS sys_user_project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    role_type VARCHAR(20) DEFAULT 'USER' COMMENT '角色类型：ADMIN-项目管理员，USER-项目操作员',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    grant_by BIGINT COMMENT '授权人ID',
    grant_time DATETIME COMMENT '授权时间',
    expire_time DATETIME COMMENT '过期时间(为空表示永久)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_project (user_id, project_id),
    INDEX idx_user_id (user_id),
    INDEX idx_project_id (project_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户项目关联表';

-- ==========================================
-- 7. 系统配置表 (sys_config)
-- ==========================================
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    description VARCHAR(200) COMMENT '配置说明',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ==========================================
-- 初始化数据
-- ==========================================

-- 初始化角色数据
INSERT INTO sys_role (id, role_code, role_name, description, status) VALUES
(1, 'admin', '系统管理员', '拥有所有权限', 1),
(2, 'operator', '操作员', '可管理收支数据', 1),
(3, 'viewer', '查看员', '仅可查看数据', 1)
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name);

-- 初始化管理员账号（密码：admin123，BCrypt加密）
INSERT INTO sys_user (id, username, password, real_name, role_id, status, theme) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '系统管理员', 1, 1, 'general')
ON DUPLICATE KEY UPDATE username = VALUES(username);

-- 初始化支出分类（包含农村办事场景）
INSERT INTO expense_category (id, category_code, category_name, description, sort_order, status) VALUES
(1, 'FOOD', '食材采购', '肉类、蔬菜、调料等食材采购费用', 1, 1),
(2, 'DRINK', '酒水饮料', '白酒、啤酒、饮料等采购费用', 2, 1),
(3, 'YITIAOLONG', '一条龙服务', '农村红白事宴席承包服务，包含桌椅、餐具、厨师等', 3, 1),
(4, 'VEHICLE', '车辆租赁', '婚车、大巴等车辆租赁费用', 4, 1),
(5, 'DECORATION', '场地布置', '场地装饰、鲜花、气球等布置费用', 5, 1),
(6, 'PHOTO', '摄影摄像', '婚礼摄影、摄像服务费用', 6, 1),
(7, 'MAKEUP', '化妆造型', '新娘化妆、发型设计费用', 7, 1),
(8, 'CANDY', '糖果礼品', '喜糖、回礼、伴手礼等费用', 8, 1),
(9, 'INVITATION', '请柬印刷', '请柬、喜字、红包等印刷品费用', 9, 1),
(10, 'FIREWORKS', '烟花爆竹', '鞭炮、烟花等喜庆用品费用', 10, 1),
(11, 'ENTERTAINMENT', '演艺娱乐', '乐队、主持人、表演等娱乐费用', 11, 1),
(12, 'ACCOMMODATION', '住宿费用', '外地亲友住宿费用', 12, 1),
(13, 'OTHER', '其他支出', '其他未分类支出', 99, 1)
ON DUPLICATE KEY UPDATE category_name = VALUES(category_name);

-- 初始化系统配置
INSERT INTO sys_config (config_key, config_value, description) VALUES
('system.name', '红白事资金收支出管理系统', '系统名称'),
('system.version', '1.0.0', '系统版本'),
('theme.default', 'general', '默认主题'),
('page.size.default', '20', '默认分页大小')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);

-- 提交事务
COMMIT;

-- 显示初始化结果
SELECT '数据库初始化完成' AS message;
SELECT CONCAT('用户表记录数: ', COUNT(*)) AS user_count FROM sys_user;
SELECT CONCAT('角色表记录数: ', COUNT(*)) AS role_count FROM sys_role;
SELECT CONCAT('支出分类表记录数: ', COUNT(*)) AS category_count FROM expense_category;
