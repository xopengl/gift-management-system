package com.gift.management.aspect;

import com.gift.management.annotation.ProjectEditable;
import com.gift.management.entity.Project;
import com.gift.management.common.BizException;
import com.gift.management.mapper.ProjectMapper;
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

/**
 * 项目可编辑性检查切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class ProjectEditableAspect {

    private final ProjectMapper projectMapper;

    @Before("@annotation(com.gift.management.annotation.ProjectEditable)")
    public void checkProjectEditable(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        ProjectEditable annotation = method.getAnnotation(ProjectEditable.class);

        // 获取项目ID
        Long projectId = extractProjectId(joinPoint, annotation);

        if (projectId == null) {
            return; // 没有项目ID，不检查
        }

        // 检查项目是否可编辑
        Project project = projectMapper.selectById(projectId);
        if (project == null || project.getIsDeleted() == 1) {
            throw new BizException("项目不存在");
        }

        if (project.getStatus() == Project.Status.ARCHIVED.getCode()) {
            throw new BizException("项目已归档，不允许修改数据");
        }

        log.debug("项目可编辑性检查通过: projectId={}", projectId);
    }

    /**
     * 从方法参数中提取项目ID
     */
    private Long extractProjectId(JoinPoint joinPoint, ProjectEditable annotation) {
        Object[] args = joinPoint.getArgs();
        String paramName = annotation.projectIdParam();

        // 从请求参数中获取
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String projectIdStr = request.getParameter(paramName);
            if (projectIdStr != null && !projectIdStr.isEmpty()) {
                try {
                    return Long.parseLong(projectIdStr);
                } catch (NumberFormatException e) {
                    log.warn("项目ID格式错误: {}", projectIdStr);
                }
            }
        }

        // 从方法参数中获取
        for (Object arg : args) {
            if (arg instanceof Long) {
                return (Long) arg;
            }
            if (arg instanceof String) {
                try {
                    return Long.parseLong((String) arg);
                } catch (NumberFormatException e) {
                    // 继续下一个参数
                }
            }
        }

        return null;
    }
}
