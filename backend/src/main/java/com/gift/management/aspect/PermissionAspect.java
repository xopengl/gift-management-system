package com.gift.management.aspect;

import com.gift.management.annotation.RequirePermission;
import com.gift.management.annotation.RequireProjectPermission;
import com.gift.management.common.BizException;
import com.gift.management.service.PermissionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * 权限验证切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {

    private final PermissionService permissionService;

    /**
     * 权限验证拦截
     */
    @Before("@annotation(requirePermission)")
    public void checkPermission(JoinPoint joinPoint, RequirePermission requirePermission) {
        long startTime = System.currentTimeMillis();

        try {
            // 获取当前用户ID
            Long userId = getCurrentUserId();
            if (userId == null) {
                throw new BizException("未登录或登录已过期");
            }

            String[] permissions = requirePermission.value();
            if (permissions.length == 0) {
                return; // 没有指定权限要求，直接通过
            }

            boolean hasPermission;
            if (requirePermission.requireAll()) {
                // 需要所有权限
                hasPermission = permissionService.hasAllPermissions(userId, permissions);
            } else {
                // 只需满足一个权限
                hasPermission = permissionService.hasAnyPermission(userId, permissions);
            }

            if (!hasPermission) {
                String permStr = String.join(", ", permissions);
                log.warn("用户 {} 缺少权限: {}", userId, permStr);
                throw new BizException("权限不足，需要权限: " + permStr);
            }

            long costTime = System.currentTimeMillis() - startTime;
            log.debug("权限验证通过，用户: {}，权限: {}，耗时: {}ms", userId, permissions, costTime);

        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("权限验证异常", e);
            throw new BizException("权限验证失败: " + e.getMessage());
        }
    }

    /**
     * 项目权限验证拦截
     */
    @Before("@annotation(requireProjectPermission)")
    public void checkProjectPermission(JoinPoint joinPoint, RequireProjectPermission requireProjectPermission) {
        long startTime = System.currentTimeMillis();

        try {
            // 获取当前用户ID
            Long userId = getCurrentUserId();
            if (userId == null) {
                throw new BizException("未登录或登录已过期");
            }

            // 获取项目ID
            Long projectId = extractProjectId(joinPoint, requireProjectPermission.projectIdParam());
            if (projectId == null) {
                log.warn("无法获取项目ID，跳过项目权限验证");
                return;
            }

            boolean hasPermission;
            if (requireProjectPermission.requireAdmin()) {
                // 需要项目管理员权限
                hasPermission = permissionService.isProjectAdmin(userId, projectId);
                if (!hasPermission) {
                    log.warn("用户 {} 不是项目 {} 的管理员", userId, projectId);
                    throw new BizException("权限不足，需要项目管理员权限");
                }
            } else {
                // 只需项目访问权限
                hasPermission = permissionService.hasProjectPermission(userId, projectId);
                if (!hasPermission) {
                    log.warn("用户 {} 没有项目 {} 的访问权限", userId, projectId);
                    throw new BizException("权限不足，无法访问该项目");
                }
            }

            long costTime = System.currentTimeMillis() - startTime;
            log.debug("项目权限验证通过，用户: {}，项目: {}，耗时: {}ms", userId, projectId, costTime);

        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("项目权限验证异常", e);
            throw new BizException("项目权限验证失败: " + e.getMessage());
        }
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

            // 尝试从attribute获取
            Object userId = request.getAttribute("userId");
            if (userId != null) {
                return Long.valueOf(userId.toString());
            }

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
            log.error("获取当前用户ID失败", e);
            return null;
        }
    }

    /**
     * 从方法参数中提取项目ID
     */
    private Long extractProjectId(JoinPoint joinPoint, String paramName) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Parameter[] parameters = method.getParameters();
            Object[] args = joinPoint.getArgs();

            for (int i = 0; i < parameters.length; i++) {
                Parameter param = parameters[i];
                if (param.getName().equals(paramName) || param.getName().equals("id")) {
                    Object value = args[i];
                    if (value instanceof Long) {
                        return (Long) value;
                    } else if (value instanceof String) {
                        return Long.valueOf((String) value);
                    }
                }
            }

            // 尝试从请求参数获取
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String projectIdStr = request.getParameter(paramName);
                if (projectIdStr != null && !projectIdStr.isEmpty()) {
                    return Long.valueOf(projectIdStr);
                }
            }

            return null;
        } catch (Exception e) {
            log.error("提取项目ID失败", e);
            return null;
        }
    }
}
