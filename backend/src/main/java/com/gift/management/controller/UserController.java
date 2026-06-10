package com.gift.management.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gift.management.annotation.RequirePermission;
import com.gift.management.common.Result;
import com.gift.management.entity.SysUser;
import com.gift.management.entity.SysUserRole;
import com.gift.management.mapper.SysUserRoleMapper;
import com.gift.management.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表
     * 权限：系统管理员
     */
    @GetMapping
    @RequirePermission({"user:read"})
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<SysUser> page = new Page<>(current, size);
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "username", "real_name", "phone", "email", "status", "last_login_time", "create_time");
        queryWrapper.orderByDesc("create_time");

        Page<SysUser> userPage = userService.page(page, queryWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", userPage.getRecords());
        result.put("total", userPage.getTotal());
        result.put("size", userPage.getSize());
        result.put("current", userPage.getCurrent());

        return Result.success(result);
    }

    /**
     * 查询所有用户（简化版，用于下拉选择）
     * 权限：系统管理员
     */
    @GetMapping("/list")
    @RequirePermission({"user:read"})
    public Result<List<Map<String, Object>>> listAll() {
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "username", "real_name");
        queryWrapper.eq("status", 1);
        queryWrapper.orderByDesc("create_time");

        List<SysUser> users = userService.list(queryWrapper);
        List<Map<String, Object>> result = users.stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("realName", user.getRealName());
            return map;
        }).collect(Collectors.toList());

        return Result.success(result);
    }

    /**
     * 根据ID查询用户
     * 权限：系统管理员
     */
    @GetMapping("/{id}")
    @RequirePermission({"user:read"})
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user != null) {
            // 清除敏感信息
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 创建用户
     * 权限：系统管理员
     */
    @PostMapping
    @RequirePermission({"user:create"})
    @Transactional(rollbackFor = Exception.class)
    public Result<Long> create(@Valid @RequestBody SysUser user) {
        // 检查用户名是否已存在
        SysUser existingUser = userService.getByUsername(user.getUsername());
        if (existingUser != null) {
            return Result.error("用户名已存在");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        // 如果没有指定角色ID，默认设置为项目操作员(3)
        if (user.getRoleId() == null) {
            user.setRoleId(3L);
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        userService.save(user);

        // 关键修复：同步创建 sys_user_role 关联记录
        Long roleId = user.getRoleId();
        if (roleId != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(roleId);
            userRole.setCreateTime(LocalDateTime.now());
            userRole.setCreateBy(1L); // TODO: 从SecurityContext获取当前用户ID
            userRoleMapper.insert(userRole);
        }

        return Result.success("创建成功", user.getId());
    }

    /**
     * 更新用户
     * 权限：系统管理员
     */
    @PutMapping("/{id}")
    @RequirePermission({"user:update"})
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> update(@PathVariable Long id, @RequestBody SysUser user) {
        SysUser existingUser = userService.getById(id);
        if (existingUser == null) {
            return Result.error("用户不存在");
        }

        user.setId(id);
        user.setUsername(null); // 不允许修改用户名
        user.setPassword(null); // 不允许通过此接口修改密码
        user.setUpdateTime(LocalDateTime.now());

        userService.updateById(user);

        // 关键修复：如果更新了角色ID，同步更新 sys_user_role 关联记录
        if (user.getRoleId() != null && !user.getRoleId().equals(existingUser.getRoleId())) {
            // 删除旧的角色关联
            userRoleMapper.deleteByUserId(id);
            // 创建新的角色关联
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(id);
            userRole.setRoleId(user.getRoleId());
            userRole.setCreateTime(LocalDateTime.now());
            userRole.setCreateBy(1L); // TODO: 从SecurityContext获取当前用户ID
            userRoleMapper.insert(userRole);
        }

        return Result.success("更新成功", null);
    }

    /**
     * 删除用户
     * 权限：系统管理员
     */
    @DeleteMapping("/{id}")
    @RequirePermission({"user:delete"})
    public Result<Void> delete(@PathVariable Long id) {
        // 不允许删除管理员账号
        SysUser user = userService.getById(id);
        if (user != null && "admin".equals(user.getUsername())) {
            return Result.error("不能删除管理员账号");
        }

        userService.removeById(id);
        return Result.success("删除成功", null);
    }

    /**
     * 重置密码
     * 权限：系统管理员
     */
    @PutMapping("/{id}/password")
    @RequirePermission({"user:update"})
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String newPassword = params.get("newPassword");
        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error("新密码不能为空");
        }

        SysUser user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userService.updateById(user);

        return Result.success("密码重置成功", null);
    }
}
