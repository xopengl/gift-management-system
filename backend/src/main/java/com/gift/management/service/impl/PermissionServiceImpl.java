package com.gift.management.service.impl;

import com.gift.management.entity.*;
import com.gift.management.mapper.*;
import com.gift.management.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysUserProjectMapper userProjectMapper;
    private final SysPermissionLogMapper permissionLogMapper;
    private final SysUserMapper userMapper;

    @Override
    public List<SysRole> getUserRoles(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }

    @Override
    public Set<String> getUserPermissions(Long userId) {
        // 系统管理员拥有所有权限
        if (isAdmin(userId)) {
            Set<String> allPermissions = new HashSet<>();
            allPermissions.add("*");
            allPermissions.add("user:read");
            allPermissions.add("user:create");
            allPermissions.add("user:update");
            allPermissions.add("user:delete");
            allPermissions.add("role:read");
            allPermissions.add("role:create");
            allPermissions.add("role:update");
            allPermissions.add("role:delete");
            allPermissions.add("project:read");
            allPermissions.add("project:write");
            allPermissions.add("project:assign");
            return allPermissions;
        }

        // 查询用户通过角色关联的权限
        List<SysPermission> permissions = permissionMapper.selectPermissionsByUserId(userId);
        Set<String> permissionSet = permissions.stream()
                .map(SysPermission::getPermissionCode)
                .collect(Collectors.toSet());

        // 检查用户是否有项目关联
        List<Long> projectIds = userProjectMapper.selectProjectIdsByUserId(userId);
        if (!projectIds.isEmpty()) {
            // 检查用户是否为项目管理员（任意项目）
            boolean isProjectAdmin = userProjectMapper.isAnyProjectAdmin(userId);

            // 基础权限（所有项目关联用户都有）
            permissionSet.add("user:read");
            permissionSet.add("project:read");
            permissionSet.add("project:view");
            permissionSet.add("gift-income:read");
            permissionSet.add("gift-income:create");
            permissionSet.add("gift-income:update");
            permissionSet.add("expense:read");
            permissionSet.add("expense:create");
            permissionSet.add("expense:update");
            permissionSet.add("statistics:view");
            permissionSet.add("export:execute");

            // 项目管理员额外权限
            if (isProjectAdmin) {
                permissionSet.add("project:update");
                permissionSet.add("project:create");
                permissionSet.add("project:delete");
            }
        }

        return permissionSet;
    }

    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        // 系统管理员拥有所有权限
        if (isAdmin(userId)) {
            return true;
        }
        Set<String> permissions = getUserPermissions(userId);
        return permissions.contains(permissionCode);
    }

    @Override
    public boolean hasAnyPermission(Long userId, String... permissionCodes) {
        if (isAdmin(userId)) {
            return true;
        }
        Set<String> permissions = getUserPermissions(userId);
        for (String code : permissionCodes) {
            if (permissions.contains(code)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasAllPermissions(Long userId, String... permissionCodes) {
        if (isAdmin(userId)) {
            return true;
        }
        Set<String> permissions = getUserPermissions(userId);
        for (String code : permissionCodes) {
            if (!permissions.contains(code)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isAdmin(Long userId) {
        // 关键修复：从 sys_user_role 表查询用户的实际角色
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(userId);

        // 如果 sys_user_role 表有记录，使用实际角色判断
        if (!roleIds.isEmpty()) {
            return roleIds.contains(1L);
        }

        // 兼容旧数据：如果 sys_user_role 表没有记录，从用户表判断
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        Long roleId = user.getRoleId();
        return roleId != null && roleId == 1L;
    }

    @Override
    public List<Long> getUserProjectIds(Long userId) {
        // 系统管理员可以访问所有项目，返回空列表表示无限制
        if (isAdmin(userId)) {
            return List.of();
        }
        return userProjectMapper.selectProjectIdsByUserId(userId);
    }

    @Override
    public boolean hasProjectPermission(Long userId, Long projectId) {
        // 系统管理员拥有所有项目权限
        if (isAdmin(userId)) {
            return true;
        }
        return userProjectMapper.hasProjectPermission(userId, projectId);
    }

    @Override
    public boolean isProjectAdmin(Long userId, Long projectId) {
        // 系统管理员也是项目管理员
        if (isAdmin(userId)) {
            return true;
        }
        return userProjectMapper.isProjectAdmin(userId, projectId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRoleToUser(Long userId, Long roleId, Long operatorId) {
        try {
            // 检查是否已存在
            SysUserRole exist = userRoleMapper.selectByUserIdAndRoleId(userId, roleId);
            if (exist != null) {
                log.warn("用户 {} 已拥有角色 {}", userId, roleId);
                return true;
            }

            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRole.setCreateBy(operatorId);
            userRole.setCreateTime(LocalDateTime.now());
            userRoleMapper.insert(userRole);

            // 记录日志
            SysPermissionLog logEntry = new SysPermissionLog();
            logEntry.setOperationType(SysPermissionLog.OperationType.GRANT.getCode());
            logEntry.setOperatorId(operatorId);
            logEntry.setTargetUserId(userId);
            logEntry.setRoleId(roleId);
            logEntry.setResult(SysPermissionLog.Result.SUCCESS.getCode());
            logEntry.setOperationTime(LocalDateTime.now());
            permissionLogMapper.insert(logEntry);

            log.info("成功为用户 {} 分配角色 {}", userId, roleId);
            return true;
        } catch (Exception e) {
            log.error("为用户 {} 分配角色 {} 失败", userId, roleId, e);

            // 记录失败日志
            SysPermissionLog logEntry = new SysPermissionLog();
            logEntry.setOperationType(SysPermissionLog.OperationType.GRANT.getCode());
            logEntry.setOperatorId(operatorId);
            logEntry.setTargetUserId(userId);
            logEntry.setRoleId(roleId);
            logEntry.setResult(SysPermissionLog.Result.FAILED.getCode());
            logEntry.setErrorMsg(e.getMessage());
            logEntry.setOperationTime(LocalDateTime.now());
            permissionLogMapper.insert(logEntry);

            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean revokeRoleFromUser(Long userId, Long roleId, Long operatorId) {
        try {
            SysUserRole exist = userRoleMapper.selectByUserIdAndRoleId(userId, roleId);
            if (exist == null) {
                log.warn("用户 {} 没有角色 {}", userId, roleId);
                return true;
            }

            userRoleMapper.deleteById(exist.getId());

            // 记录日志
            SysPermissionLog logEntry = new SysPermissionLog();
            logEntry.setOperationType(SysPermissionLog.OperationType.REVOKE.getCode());
            logEntry.setOperatorId(operatorId);
            logEntry.setTargetUserId(userId);
            logEntry.setRoleId(roleId);
            logEntry.setResult(SysPermissionLog.Result.SUCCESS.getCode());
            logEntry.setOperationTime(LocalDateTime.now());
            permissionLogMapper.insert(logEntry);

            log.info("成功撤销用户 {} 的角色 {}", userId, roleId);
            return true;
        } catch (Exception e) {
            log.error("撤销用户 {} 的角色 {} 失败", userId, roleId, e);

            // 记录失败日志
            SysPermissionLog logEntry = new SysPermissionLog();
            logEntry.setOperationType(SysPermissionLog.OperationType.REVOKE.getCode());
            logEntry.setOperatorId(operatorId);
            logEntry.setTargetUserId(userId);
            logEntry.setRoleId(roleId);
            logEntry.setResult(SysPermissionLog.Result.FAILED.getCode());
            logEntry.setErrorMsg(e.getMessage());
            logEntry.setOperationTime(LocalDateTime.now());
            permissionLogMapper.insert(logEntry);

            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignProjectToUser(Long userId, Long projectId, String roleType, Long operatorId) {
        try {
            // 检查是否已存在
            SysUserProject exist = userProjectMapper.selectByUserIdAndProjectId(userId, projectId);
            if (exist != null) {
                // 更新角色类型
                exist.setRoleType(roleType);
                exist.setGrantBy(operatorId);
                exist.setGrantTime(LocalDateTime.now());
                userProjectMapper.updateById(exist);
            } else {
                SysUserProject userProject = new SysUserProject();
                userProject.setUserId(userId);
                userProject.setProjectId(projectId);
                userProject.setRoleType(roleType);
                userProject.setStatus(SysUserProject.Status.ENABLED.getCode());
                userProject.setGrantBy(operatorId);
                userProject.setGrantTime(LocalDateTime.now());
                userProject.setCreateTime(LocalDateTime.now());
                userProjectMapper.insert(userProject);
            }

            // 记录日志
            SysPermissionLog logEntry = new SysPermissionLog();
            logEntry.setOperationType(SysPermissionLog.OperationType.GRANT.getCode());
            logEntry.setOperatorId(operatorId);
            logEntry.setTargetUserId(userId);
            logEntry.setProjectId(projectId);
            logEntry.setResult(SysPermissionLog.Result.SUCCESS.getCode());
            logEntry.setOperationTime(LocalDateTime.now());
            permissionLogMapper.insert(logEntry);

            log.info("成功为用户 {} 分配项目 {} 权限，角色类型 {}", userId, projectId, roleType);
            return true;
        } catch (Exception e) {
            log.error("为用户 {} 分配项目 {} 权限失败", userId, projectId, e);

            // 记录失败日志
            SysPermissionLog logEntry = new SysPermissionLog();
            logEntry.setOperationType(SysPermissionLog.OperationType.GRANT.getCode());
            logEntry.setOperatorId(operatorId);
            logEntry.setTargetUserId(userId);
            logEntry.setProjectId(projectId);
            logEntry.setResult(SysPermissionLog.Result.FAILED.getCode());
            logEntry.setErrorMsg(e.getMessage());
            logEntry.setOperationTime(LocalDateTime.now());
            permissionLogMapper.insert(logEntry);

            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean revokeProjectFromUser(Long userId, Long projectId, Long operatorId) {
        try {
            SysUserProject exist = userProjectMapper.selectByUserIdAndProjectId(userId, projectId);
            if (exist == null) {
                log.warn("用户 {} 没有项目 {} 的权限", userId, projectId);
                return true;
            }

            // 逻辑删除，将状态设为禁用
            exist.setStatus(SysUserProject.Status.DISABLED.getCode());
            userProjectMapper.updateById(exist);

            // 记录日志
            SysPermissionLog logEntry = new SysPermissionLog();
            logEntry.setOperationType(SysPermissionLog.OperationType.REVOKE.getCode());
            logEntry.setOperatorId(operatorId);
            logEntry.setTargetUserId(userId);
            logEntry.setProjectId(projectId);
            logEntry.setResult(SysPermissionLog.Result.SUCCESS.getCode());
            logEntry.setOperationTime(LocalDateTime.now());
            permissionLogMapper.insert(logEntry);

            log.info("成功撤销用户 {} 的项目 {} 权限", userId, projectId);
            return true;
        } catch (Exception e) {
            log.error("撤销用户 {} 的项目 {} 权限失败", userId, projectId, e);

            // 记录失败日志
            SysPermissionLog logEntry = new SysPermissionLog();
            logEntry.setOperationType(SysPermissionLog.OperationType.REVOKE.getCode());
            logEntry.setOperatorId(operatorId);
            logEntry.setTargetUserId(userId);
            logEntry.setProjectId(projectId);
            logEntry.setResult(SysPermissionLog.Result.FAILED.getCode());
            logEntry.setErrorMsg(e.getMessage());
            logEntry.setOperationTime(LocalDateTime.now());
            permissionLogMapper.insert(logEntry);

            return false;
        }
    }

    @Override
    public void logPermissionOperation(SysPermissionLog logEntry) {
        permissionLogMapper.insert(logEntry);
    }
}
