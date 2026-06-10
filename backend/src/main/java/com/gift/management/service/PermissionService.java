package com.gift.management.service;

import com.gift.management.entity.*;

import java.util.List;
import java.util.Set;

/**
 * 权限服务接口
 */
public interface PermissionService {

    /**
     * 获取用户的所有角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> getUserRoles(Long userId);

    /**
     * 获取用户的所有权限编码
     *
     * @param userId 用户ID
     * @return 权限编码集合
     */
    Set<String> getUserPermissions(Long userId);

    /**
     * 检查用户是否有指定权限
     *
     * @param userId 用户ID
     * @param permissionCode 权限编码
     * @return 是否有权限
     */
    boolean hasPermission(Long userId, String permissionCode);

    /**
     * 检查用户是否有任意一个权限
     *
     * @param userId 用户ID
     * @param permissionCodes 权限编码数组
     * @return 是否有任意一个权限
     */
    boolean hasAnyPermission(Long userId, String... permissionCodes);

    /**
     * 检查用户是否拥有所有指定权限
     *
     * @param userId 用户ID
     * @param permissionCodes 权限编码数组
     * @return 是否拥有所有权限
     */
    boolean hasAllPermissions(Long userId, String... permissionCodes);

    /**
     * 检查用户是否为系统管理员
     *
     * @param userId 用户ID
     * @return 是否为管理员
     */
    boolean isAdmin(Long userId);

    /**
     * 获取用户有权限的项目ID列表
     *
     * @param userId 用户ID
     * @return 项目ID列表
     */
    List<Long> getUserProjectIds(Long userId);

    /**
     * 检查用户是否有项目权限
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 是否有权限
     */
    boolean hasProjectPermission(Long userId, Long projectId);

    /**
     * 检查用户是否为项目管理员
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 是否为项目管理员
     */
    boolean isProjectAdmin(Long userId, Long projectId);

    /**
     * 分配角色给用户
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @param operatorId 操作人ID
     * @return 是否成功
     */
    boolean assignRoleToUser(Long userId, Long roleId, Long operatorId);

    /**
     * 撤销用户的角色
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @param operatorId 操作人ID
     * @return 是否成功
     */
    boolean revokeRoleFromUser(Long userId, Long roleId, Long operatorId);

    /**
     * 分配项目权限给用户
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param roleType 角色类型(ADMIN/USER)
     * @param operatorId 操作人ID
     * @return 是否成功
     */
    boolean assignProjectToUser(Long userId, Long projectId, String roleType, Long operatorId);

    /**
     * 撤销用户的项目权限
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @param operatorId 操作人ID
     * @return 是否成功
     */
    boolean revokeProjectFromUser(Long userId, Long projectId, Long operatorId);

    /**
     * 记录权限操作日志
     *
     * @param log 日志信息
     */
    void logPermissionOperation(SysPermissionLog log);
}
