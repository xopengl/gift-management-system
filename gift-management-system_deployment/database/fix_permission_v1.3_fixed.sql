-- ========================================================
-- 权限隔离修复脚本 V1.3
-- 补全 sys_user_role 关联记录，修复权限查询问题
-- 执行时间: 2026-05-29
-- ========================================================

USE gift_management;

-- 1. 确保基础权限数据完整
-- 添加 user:read 权限（如果不存在）
INSERT INTO sys_permission (permission_code, permission_name, permission_type, sort_order, status, create_time)
SELECT 'user:read', '查看用户', 'API', 0, 1, NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'user:read');

-- 添加 project:read 权限（如果不存在）
INSERT INTO sys_permission (permission_code, permission_name, permission_type, sort_order, status, create_time)
SELECT 'project:read', '查看项目', 'API', 15, 1, NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'project:read');

-- 2. 为所有角色分配 user:read 权限（基础权限）
INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 1, id, NOW() FROM sys_permission WHERE permission_code = 'user:read'
ON DUPLICATE KEY UPDATE role_id = role_id;

INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 2, id, NOW() FROM sys_permission WHERE permission_code = 'user:read'
ON DUPLICATE KEY UPDATE role_id = role_id;

INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 3, id, NOW() FROM sys_permission WHERE permission_code = 'user:read'
ON DUPLICATE KEY UPDATE role_id = role_id;

-- 3. 为所有角色分配 project:read 权限
INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 1, id, NOW() FROM sys_permission WHERE permission_code = 'project:read'
ON DUPLICATE KEY UPDATE role_id = role_id;

INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 2, id, NOW() FROM sys_permission WHERE permission_code = 'project:read'
ON DUPLICATE KEY UPDATE role_id = role_id;

INSERT INTO sys_role_permission (role_id, permission_id, create_time)
SELECT 3, id, NOW() FROM sys_permission WHERE permission_code = 'project:read'
ON DUPLICATE KEY UPDATE role_id = role_id;

-- 4. 关键修复：为所有用户补全 sys_user_role 关联记录
-- 系统管理员（role_id=1）关联到 ADMIN 角色
INSERT INTO sys_user_role (user_id, role_id, create_time, create_by)
SELECT u.id, 1, NOW(), 1
FROM sys_user u
WHERE u.role_id = 1 AND u.is_deleted = 0
ON DUPLICATE KEY UPDATE user_id = user_id;

-- 项目管理员（role_id=2）关联到 PROJECT_ADMIN 角色
INSERT INTO sys_user_role (user_id, role_id, create_time, create_by)
SELECT u.id, 2, NOW(), 1
FROM sys_user u
WHERE u.role_id = 2 AND u.is_deleted = 0
ON DUPLICATE KEY UPDATE user_id = user_id;

-- 项目操作员（role_id=3）关联到 PROJECT_USER 角色
INSERT INTO sys_user_role (user_id, role_id, create_time, create_by)
SELECT u.id, 3, NOW(), 1
FROM sys_user u
WHERE u.role_id = 3 AND u.is_deleted = 0
ON DUPLICATE KEY UPDATE user_id = user_id;

-- 5. 确保所有有项目关联的用户都有 sys_user_role 记录
-- 项目管理员（role_type='ADMIN'）
INSERT INTO sys_user_role (user_id, role_id, create_time, create_by)
SELECT DISTINCT up.user_id, 2, NOW(), 1
FROM sys_user_project up
WHERE up.role_type = 'ADMIN' AND up.status = 1
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

-- 项目操作员（role_type='USER'）
INSERT INTO sys_user_role (user_id, role_id, create_time, create_by)
SELECT DISTINCT up.user_id, 3, NOW(), 1
FROM sys_user_project up
WHERE up.role_type = 'USER' AND up.status = 1
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

-- 6. 验证修复结果
SELECT '========== 权限修复完成 ==========' as message;

SELECT '角色权限分配情况：' as info;
SELECT r.role_name, COUNT(rp.permission_id) as permission_count
FROM sys_role r
LEFT JOIN sys_role_permission rp ON r.id = rp.role_id
GROUP BY r.id, r.role_name;

SELECT '用户角色关联情况：' as info;
SELECT r.role_name, COUNT(ur.user_id) as user_count
FROM sys_role r
LEFT JOIN sys_user_role ur ON r.id = ur.role_id
GROUP BY r.id, r.role_name;

SELECT '具体用户角色分配：' as info;
SELECT u.username, u.real_name, r.role_name
FROM sys_user u
JOIN sys_user_role ur ON u.id = ur.user_id
JOIN sys_role r ON ur.role_id = r.id
WHERE u.is_deleted = 0
ORDER BY r.id, u.id;
