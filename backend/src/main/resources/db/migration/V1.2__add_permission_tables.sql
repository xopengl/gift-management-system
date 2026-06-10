-- V1.2 权限隔离功能数据库迁移脚本
-- 创建权限相关表并初始化基础数据

-- 1. 修改角色表，移除JSON权限字段，使用关联表
-- 注意：如果已有数据，请先备份
ALTER TABLE sys_role DROP COLUMN permissions;
ALTER TABLE sys_role ADD COLUMN create_by BIGINT DEFAULT NULL COMMENT '创建人ID';

-- 2. 创建权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    permission_type VARCHAR(20) NOT NULL COMMENT '权限类型:MENU-菜单,BUTTON-按钮,API-接口',
    parent_id BIGINT DEFAULT NULL COMMENT '父权限ID',
    path VARCHAR(200) DEFAULT NULL COMMENT '权限路径/URL',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序序号',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_permission_code (permission_code),
    KEY idx_parent_id (parent_id),
    KEY idx_permission_type (permission_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 3. 创建用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by BIGINT DEFAULT NULL COMMENT '创建人ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 4. 创建角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    KEY idx_role_id (role_id),
    KEY idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 5. 创建用户项目关联表
CREATE TABLE IF NOT EXISTS sys_user_project (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    role_type VARCHAR(20) NOT NULL COMMENT '角色类型:ADMIN-项目管理员,USER-项目操作员',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    grant_by BIGINT DEFAULT NULL COMMENT '授权人ID',
    grant_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '授权时间',
    expire_time DATETIME DEFAULT NULL COMMENT '过期时间(为空表示永久)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_project (user_id, project_id),
    KEY idx_user_id (user_id),
    KEY idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户项目关联表';

-- 6. 创建权限操作日志表
CREATE TABLE IF NOT EXISTS sys_permission_log (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型:GRANT-授权,REVOKE-撤销,MODIFY-修改',
    operator_id BIGINT NOT NULL COMMENT '操作用户ID',
    target_user_id BIGINT NOT NULL COMMENT '目标用户ID',
    project_id BIGINT DEFAULT NULL COMMENT '项目ID',
    role_id BIGINT DEFAULT NULL COMMENT '角色ID',
    reason VARCHAR(500) DEFAULT NULL COMMENT '操作原因',
    operation_ip VARCHAR(50) DEFAULT NULL COMMENT '操作IP',
    operation_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    result TINYINT NOT NULL DEFAULT 1 COMMENT '操作结果:0-失败,1-成功',
    error_msg TEXT COMMENT '错误信息',
    PRIMARY KEY (id),
    KEY idx_operator_id (operator_id),
    KEY idx_target_user_id (target_user_id),
    KEY idx_project_id (project_id),
    KEY idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限操作日志表';

-- 7. 初始化角色数据
INSERT INTO sys_role (id, role_code, role_name, description, status, create_time) VALUES
(1, 'ADMIN', '系统管理员', '系统最高权限管理者，拥有所有功能和项目的访问权限', 1, NOW()),
(2, 'PROJECT_ADMIN', '项目管理员', '项目管理权限，可以管理指定项目的所有操作', 1, NOW()),
(3, 'PROJECT_USER', '项目操作员', '项目操作权限，可以在指定项目中执行基础操作', 1, NOW())
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), description = VALUES(description);

-- 8. 初始化权限数据
INSERT INTO sys_permission (permission_code, permission_name, permission_type, sort_order, status, create_time) VALUES
-- 用户管理权限
('user:read', '查看用户', 'API', 0, 1, NOW()),
('user:create', '创建用户', 'API', 1, 1, NOW()),
('user:edit', '编辑用户', 'API', 2, 1, NOW()),
('user:delete', '删除用户', 'API', 3, 1, NOW()),
('user:assign-role', '分配角色', 'API', 4, 1, NOW()),
-- 角色管理权限
('role:create', '创建角色', 'API', 5, 1, NOW()),
('role:edit', '编辑角色', 'API', 6, 1, NOW()),
('role:delete', '删除角色', 'API', 7, 1, NOW()),
('role:assign-perm', '分配权限', 'API', 8, 1, NOW()),
-- 项目管理权限
('project:create', '创建项目', 'API', 9, 1, NOW()),
('project:edit', '编辑项目', 'API', 10, 1, NOW()),
('project:delete', '删除项目', 'API', 11, 1, NOW()),
('project:archive', '归档项目', 'API', 12, 1, NOW()),
('project:unarchive', '撤回归档', 'API', 13, 1, NOW()),
('project:manage-user', '管理项目用户', 'API', 14, 1, NOW()),
('project:view', '查看项目', 'API', 15, 1, NOW()),
-- 收入管理权限
('income:create', '新增收入', 'API', 16, 1, NOW()),
('income:edit', '编辑收入', 'API', 17, 1, NOW()),
('income:delete', '删除收入', 'API', 18, 1, NOW()),
-- 支出管理权限
('expense:create', '新增支出', 'API', 19, 1, NOW()),
('expense:edit', '编辑支出', 'API', 20, 1, NOW()),
('expense:delete', '删除支出', 'API', 21, 1, NOW()),
-- 统计和导出权限
('statistics:view', '查看统计', 'API', 22, 1, NOW()),
('export:execute', '导出数据', 'API', 23, 1, NOW())
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name);

-- 9. 为系统管理员角色分配所有权限
INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 1, id, NOW() FROM sys_permission WHERE status = 1
ON DUPLICATE KEY UPDATE role_id = role_id;

-- 10. 为项目管理员角色分配项目相关权限
INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 2, id, NOW() FROM sys_permission 
WHERE permission_code IN (
    'user:read',
    'project:edit', 'project:view', 'project:manage-user',
    'income:create', 'income:edit', 'income:delete',
    'expense:create', 'expense:edit', 'expense:delete',
    'statistics:view', 'export:execute'
) AND status = 1
ON DUPLICATE KEY UPDATE role_id = role_id;

-- 11. 为项目操作员角色分配基础操作权限
INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 3, id, NOW() FROM sys_permission 
WHERE permission_code IN (
    'user:read',
    'project:view',
    'income:create', 'income:edit', 'income:delete',
    'expense:create', 'expense:edit', 'expense:delete',
    'statistics:view', 'export:execute'
) AND status = 1
ON DUPLICATE KEY UPDATE role_id = role_id;

-- 12. 将现有admin用户关联到ADMIN角色
INSERT INTO sys_user_role (user_id, role_id, create_time)
SELECT id, 1, NOW() FROM sys_user WHERE username = 'admin' AND is_deleted = 0
ON DUPLICATE KEY UPDATE user_id = user_id;

-- 13. 为admin用户分配所有项目的管理员权限
INSERT INTO sys_user_project (user_id, project_id, role_type, status, grant_time, create_time)
SELECT u.id, p.id, 'ADMIN', 1, NOW(), NOW()
FROM sys_user u, project p
WHERE u.username = 'admin' AND u.is_deleted = 0 AND p.is_deleted = 0
ON DUPLICATE KEY UPDATE user_id = user_id;
