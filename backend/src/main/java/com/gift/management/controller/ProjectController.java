package com.gift.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gift.management.annotation.RequirePermission;
import com.gift.management.common.BizException;
import com.gift.management.common.Result;
import com.gift.management.dto.ProjectArchiveDTO;
import com.gift.management.dto.ProjectCreateDTO;
import com.gift.management.dto.ProjectUpdateDTO;
import com.gift.management.entity.Project;
import com.gift.management.entity.ProjectOperationLog;
import com.gift.management.entity.SysUser;
import com.gift.management.service.PermissionService;
import com.gift.management.service.ProjectService;
import com.gift.management.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * 项目管理控制器
 */
@RestController
@RequestMapping("/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final UserService userService;
    private final PermissionService permissionService;

    /**
     * 创建项目
     */
    @PostMapping
    public Result<Project> createProject(@Valid @RequestBody ProjectCreateDTO dto) {
        // TODO: 从SecurityContext获取当前用户名
        String username = "admin";
        Project project = new Project();
        BeanUtils.copyProperties(dto, project);
        Project createdProject = projectService.createProject(project, username);
        return Result.success(createdProject);
    }

    /**
     * 更新项目
     * 只有系统管理员或项目绑定的管理员/操作员才能更新项目
     */
    @PutMapping("/{id}")
    @RequirePermission({"project:update"})
    public Result<Project> updateProject(@PathVariable Long id, @Valid @RequestBody ProjectUpdateDTO dto) {
        // 获取当前用户
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BizException("未登录或登录已过期");
        }
        
        // 检查是否为系统管理员
        boolean isAdmin = permissionService.isAdmin(userId);
        
        // 如果不是系统管理员，检查是否有项目权限
        if (!isAdmin) {
            boolean hasProjectPermission = permissionService.hasProjectPermission(userId, id);
            if (!hasProjectPermission) {
                throw new BizException("权限不足，您没有该项目的操作权限");
            }
        }
        
        // 获取用户名
        SysUser user = userService.getById(userId);
        String username = user != null ? user.getUsername() : "unknown";
        
        Project project = new Project();
        BeanUtils.copyProperties(dto, project);
        Project updatedProject = projectService.updateProject(id, project, username);
        return Result.success(updatedProject);
    }

    /**
     * 删除项目
     * 只有系统管理员或项目绑定的管理员才能删除项目
     */
    @DeleteMapping("/{id}")
    @RequirePermission({"project:delete"})
    public Result<Void> deleteProject(@PathVariable Long id) {
        // 获取当前用户
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BizException("未登录或登录已过期");
        }
        
        // 检查是否为系统管理员
        boolean isAdmin = permissionService.isAdmin(userId);
        
        // 如果不是系统管理员，检查是否是项目管理员
        if (!isAdmin) {
            boolean isProjectAdmin = permissionService.isProjectAdmin(userId, id);
            if (!isProjectAdmin) {
                throw new BizException("权限不足，只有系统管理员或项目管理员才能删除项目");
            }
        }
        
        // 获取用户名
        SysUser user = userService.getById(userId);
        String username = user != null ? user.getUsername() : "unknown";
        
        projectService.deleteProject(id, username);
        return Result.success();
    }

    /**
     * 根据ID查询项目
     */
    @GetMapping("/{id}")
    public Result<Project> getProjectById(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);
        return Result.success(project);
    }

    /**
     * 分页查询项目列表
     */
    @GetMapping("/page")
    public Result<IPage<Project>> getProjectPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer projectType,
            @RequestParam(required = false) String keyword) {
        Page<Project> page = new Page<>(current, size);
        IPage<Project> result = projectService.getProjectPage(page, status, projectType, keyword);
        return Result.success(result);
    }

    /**
     * 查询所有进行中项目
     */
    @GetMapping("/list/active")
    public Result<List<Project>> getActiveProjects() {
        List<Project> projects = projectService.getActiveProjects();
        return Result.success(projects);
    }

    /**
     * 归档项目
     * 只有系统管理员或项目绑定的管理员/操作员才能归档项目
     */
    @PostMapping("/{id}/archive")
    @RequirePermission({"project:update"})
    public Result<Void> archiveProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectArchiveDTO dto,
            HttpServletRequest request) {
        // 获取当前登录用户
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BizException("未登录或登录已过期");
        }

        // 检查是否为系统管理员
        boolean isAdmin = permissionService.isAdmin(userId);

        // 如果不是系统管理员，检查是否有项目权限
        if (!isAdmin) {
            boolean hasProjectPermission = permissionService.hasProjectPermission(userId, id);
            if (!hasProjectPermission) {
                throw new BizException("权限不足，您没有该项目的操作权限");
            }
        }

        SysUser user = userService.getById(userId);
        String username = user != null ? user.getUsername() : "unknown";
        String ip = getClientIp(request);
        projectService.archiveProject(id, dto.getPassword(), dto.getReason(), username, ip);
        return Result.success();
    }

    /**
     * 撤回归档
     * 只有系统管理员或项目绑定的管理员/操作员才能撤回归档
     */
    @PostMapping("/{id}/unarchive")
    @RequirePermission({"project:update"})
    public Result<Void> unarchiveProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectArchiveDTO dto,
            HttpServletRequest request) {
        // 获取当前登录用户
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BizException("未登录或登录已过期");
        }

        // 检查是否为系统管理员
        boolean isAdmin = permissionService.isAdmin(userId);

        // 如果不是系统管理员，检查是否有项目权限
        if (!isAdmin) {
            boolean hasProjectPermission = permissionService.hasProjectPermission(userId, id);
            if (!hasProjectPermission) {
                throw new BizException("权限不足，您没有该项目的操作权限");
            }
        }

        SysUser user = userService.getById(userId);
        String username = user != null ? user.getUsername() : "unknown";
        String ip = getClientIp(request);
        projectService.unarchiveProject(id, dto.getPassword(), dto.getReason(), username, ip);
        return Result.success();
    }

    /**
     * 获取项目操作日志
     */
    @GetMapping("/{id}/logs")
    public Result<List<ProjectOperationLog>> getProjectOperationLogs(@PathVariable Long id) {
        List<ProjectOperationLog> logs = projectService.getProjectOperationLogs(id);
        return Result.success(logs);
    }

    /**
     * 获取项目概览
     */
    @GetMapping("/{id}/overview")
    public Result<ProjectService.ProjectOverviewVO> getProjectOverview(@PathVariable Long id) {
        ProjectService.ProjectOverviewVO overview = projectService.getProjectOverview(id);
        return Result.success(overview);
    }

    /**
     * 检查项目是否可编辑
     */
    @GetMapping("/{id}/editable")
    public Result<Boolean> isProjectEditable(@PathVariable Long id) {
        boolean editable = projectService.isProjectEditable(id);
        return Result.success(editable);
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 从请求中获取当前用户ID
     * 从token中解析：token格式为 token_{userId}_{timestamp}
     */
    private Long getCurrentUserId() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return null;
            }
            HttpServletRequest request = attributes.getRequest();

            // 从token中解析
            String token = request.getHeader("Authorization");
            if (token == null || token.isEmpty()) {
                // 尝试从参数获取
                token = request.getParameter("token");
            }

            if (token != null && !token.isEmpty()) {
                // 移除Bearer前缀
                if (token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }

                // 解析token：token_{userId}_{timestamp}
                if (token.startsWith("token_")) {
                    String[] parts = token.split("_");
                    if (parts.length >= 2) {
                        return Long.valueOf(parts[1]);
                    }
                }
            }

            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
