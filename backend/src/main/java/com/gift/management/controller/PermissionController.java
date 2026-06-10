package com.gift.management.controller;

import com.gift.management.annotation.RequirePermission;
import com.gift.management.common.Result;
import com.gift.management.entity.SysPermission;
import com.gift.management.entity.SysPermissionLog;
import com.gift.management.entity.SysRole;
import com.gift.management.entity.SysUserProject;
import com.gift.management.mapper.SysPermissionLogMapper;
import com.gift.management.mapper.SysPermissionMapper;
import com.gift.management.mapper.SysRoleMapper;
import com.gift.management.mapper.SysUserProjectMapper;
import com.gift.management.service.PermissionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 权限管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysUserProjectMapper userProjectMapper;
    private final SysPermissionLogMapper permissionLogMapper;

    /**
     * 获取当前用户的角色列表
     */
    @GetMapping("/user/roles/{userId}")
    public Result<List<SysRole>> getUserRoles(@PathVariable Long userId) {
        List<SysRole> roles = permissionService.getUserRoles(userId);
        return Result.success(roles);
    }

    /**
     * 获取当前用户的权限列表
     */
    @GetMapping("/user/permissions/{userId}")
    public Result<Set<String>> getUserPermissions(@PathVariable Long userId) {
        Set<String> permissions = permissionService.getUserPermissions(userId);
        return Result.success(permissions);
    }

    /**
     * 检查用户是否有指定权限
     */
    @GetMapping("/check")
    public Result<Boolean> checkPermission(
            @RequestParam Long userId,
            @RequestParam String permissionCode) {
        boolean hasPermission = permissionService.hasPermission(userId, permissionCode);
        return Result.success(hasPermission);
    }

    /**
     * 检查用户是否为管理员
     */
    @GetMapping("/check/admin/{userId}")
    public Result<Boolean> checkAdmin(@PathVariable Long userId) {
        boolean isAdmin = permissionService.isAdmin(userId);
        return Result.success(isAdmin);
    }

    /**
     * 获取用户有权限的项目列表
     */
    @GetMapping("/user/projects/{userId}")
    public Result<List<Long>> getUserProjects(@PathVariable Long userId) {
        List<Long> projectIds = permissionService.getUserProjectIds(userId);
        return Result.success(projectIds);
    }

    /**
     * 获取用户的项目关联详情列表
     */
    @GetMapping("/user/project-details/{userId}")
    public Result<List<SysUserProject>> getUserProjectDetails(@PathVariable Long userId) {
        List<SysUserProject> userProjects = userProjectMapper.selectByUserId(userId);
        return Result.success(userProjects);
    }

    /**
     * 检查用户是否有项目权限
     */
    @GetMapping("/check/project")
    public Result<Boolean> checkProjectPermission(
            @RequestParam Long userId,
            @RequestParam Long projectId) {
        boolean hasPermission = permissionService.hasProjectPermission(userId, projectId);
        return Result.success(hasPermission);
    }

    /**
     * 检查用户是否为项目管理员
     */
    @GetMapping("/check/project-admin")
    public Result<Boolean> checkProjectAdmin(
            @RequestParam Long userId,
            @RequestParam Long projectId) {
        boolean isAdmin = permissionService.isProjectAdmin(userId, projectId);
        return Result.success(isAdmin);
    }

    /**
     * 获取所有角色列表
     */
    @GetMapping("/roles")
    public Result<List<SysRole>> getAllRoles() {
        List<SysRole> roles = roleMapper.selectAllEnabledRoles();
        return Result.success(roles);
    }

    /**
     * 创建角色
     * 权限：系统管理员
     */
    @PostMapping("/roles")
    @RequirePermission({"role:create"})
    public Result<Long> createRole(@RequestBody SysRole role, HttpServletRequest request) {
        role.setStatus(SysRole.Status.ENABLED.getCode());
        role.setCreateTime(LocalDateTime.now());
        roleMapper.insert(role);
        log.info("创建角色成功: {}", role.getRoleName());
        return Result.success(role.getId());
    }

    /**
     * 更新角色
     * 权限：系统管理员
     */
    @PutMapping("/roles/{id}")
    @RequirePermission({"role:update"})
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        role.setUpdateTime(LocalDateTime.now());
        roleMapper.updateById(role);
        log.info("更新角色成功: {}", id);
        return Result.success();
    }

    /**
     * 删除角色
     * 权限：系统管理员
     */
    @DeleteMapping("/roles/{id}")
    @RequirePermission({"role:delete"})
    public Result<Void> deleteRole(@PathVariable Long id) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setStatus(SysRole.Status.DISABLED.getCode());
        role.setUpdateTime(LocalDateTime.now());
        roleMapper.updateById(role);
        log.info("删除角色成功: {}", id);
        return Result.success();
    }

    /**
     * 获取所有权限列表
     */
    @GetMapping("/permissions")
    public Result<List<SysPermission>> getAllPermissions() {
        List<SysPermission> permissions = permissionMapper.selectList(null);
        return Result.success(permissions);
    }

    /**
     * 创建权限
     */
    @PostMapping("/permissions")
    public Result<Long> createPermission(@RequestBody SysPermission permission) {
        permission.setStatus(SysPermission.Status.ENABLED.getCode());
        permission.setCreateTime(LocalDateTime.now());
        permissionMapper.insert(permission);
        log.info("创建权限成功: {}", permission.getPermissionName());
        return Result.success(permission.getId());
    }

    /**
     * 分配角色给用户
     * 权限：系统管理员
     */
    @PostMapping("/assign-role")
    @RequirePermission({"role:assign"})
    public Result<Boolean> assignRoleToUser(
            @RequestParam Long userId,
            @RequestParam Long roleId,
            @RequestParam Long operatorId) {
        boolean result = permissionService.assignRoleToUser(userId, roleId, operatorId);
        return Result.success(result);
    }

    /**
     * 撤销用户角色
     * 权限：系统管理员
     */
    @PostMapping("/revoke-role")
    @RequirePermission({"role:revoke"})
    public Result<Boolean> revokeRoleFromUser(
            @RequestParam Long userId,
            @RequestParam Long roleId,
            @RequestParam Long operatorId) {
        boolean result = permissionService.revokeRoleFromUser(userId, roleId, operatorId);
        return Result.success(result);
    }

    /**
     * 分配项目给用户
     * 权限：系统管理员
     */
    @PostMapping("/assign-project")
    @RequirePermission({"project:assign"})
    public Result<Boolean> assignProjectToUser(
            @RequestParam Long userId,
            @RequestParam Long projectId,
            @RequestParam String roleType,
            @RequestParam Long operatorId) {
        boolean result = permissionService.assignProjectToUser(userId, projectId, roleType, operatorId);
        return Result.success(result);
    }

    /**
     * 撤销用户项目权限
     * 权限：系统管理员
     */
    @PostMapping("/revoke-project")
    @RequirePermission({"project:revoke"})
    public Result<Boolean> revokeProjectFromUser(
            @RequestParam Long userId,
            @RequestParam Long projectId,
            @RequestParam Long operatorId) {
        boolean result = permissionService.revokeProjectFromUser(userId, projectId, operatorId);
        return Result.success(result);
    }

    /**
     * 获取项目的用户列表
     */
    @GetMapping("/project/users/{projectId}")
    public Result<List<SysUserProject>> getProjectUsers(@PathVariable Long projectId) {
        List<SysUserProject> userProjects = userProjectMapper.selectByProjectId(projectId);
        return Result.success(userProjects);
    }

    /**
     * 获取权限操作日志
     */
    @GetMapping("/logs")
    public Result<List<SysPermissionLog>> getPermissionLogs(
            @RequestParam(required = false) Long operatorId,
            @RequestParam(required = false) Long targetUserId,
            @RequestParam(required = false) Long projectId) {
        List<SysPermissionLog> logs;
        if (operatorId != null) {
            logs = permissionLogMapper.selectByOperatorId(operatorId);
        } else if (targetUserId != null) {
            logs = permissionLogMapper.selectByTargetUserId(targetUserId);
        } else if (projectId != null) {
            logs = permissionLogMapper.selectByProjectId(projectId);
        } else {
            logs = permissionLogMapper.selectList(null);
        }
        return Result.success(logs);
    }

    /**
     * 获取当前用户权限信息（用于前端初始化）
     */
    @GetMapping("/current/{userId}")
    public Result<Map<String, Object>> getCurrentUserPermission(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("isAdmin", permissionService.isAdmin(userId));
        result.put("roles", permissionService.getUserRoles(userId));
        result.put("permissions", permissionService.getUserPermissions(userId));
        result.put("projectIds", permissionService.getUserProjectIds(userId));
        return Result.success(result);
    }
}
