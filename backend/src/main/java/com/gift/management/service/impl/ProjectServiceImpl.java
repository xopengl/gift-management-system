package com.gift.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gift.management.entity.Project;
import com.gift.management.entity.ProjectOperationLog;
import com.gift.management.common.BizException;
import com.gift.management.mapper.GiftIncomeMapper;
import com.gift.management.mapper.ExpenseMapper;
import com.gift.management.mapper.ProjectMapper;
import com.gift.management.mapper.ProjectOperationLogMapper;
import com.gift.management.mapper.SysUserMapper;
import com.gift.management.entity.SysUser;
import com.gift.management.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 项目服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;
    private final ProjectOperationLogMapper operationLogMapper;
    private final GiftIncomeMapper giftIncomeMapper;
    private final ExpenseMapper expenseMapper;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Project createProject(Project project, String username) {
        // 生成项目编码
        String projectCode = projectMapper.generateProjectCode();
        project.setProjectCode(projectCode);

        // 设置默认值
        project.setStatus(Project.Status.IN_PROGRESS.getCode());
        project.setCreatedBy(username);
        project.setUpdatedBy(username);
        // 设置创建时间和更新时间
        project.setCreatedTime(LocalDateTime.now());
        project.setUpdatedTime(LocalDateTime.now());
        // 设置删除标记
        project.setIsDeleted(0);

        projectMapper.insert(project);
        log.info("创建项目成功: {}", projectCode);
        return project;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Project updateProject(Long id, Project project, String username) {
        Project existingProject = projectMapper.selectById(id);
        if (existingProject == null || existingProject.getIsDeleted() == 1) {
            throw new BizException("项目不存在");
        }

        // 已归档项目不允许修改
        if (existingProject.getStatus() == Project.Status.ARCHIVED.getCode()) {
            throw new BizException("已归档项目不允许修改");
        }

        // 只允许修改部分字段
        existingProject.setProjectName(project.getProjectName());
        existingProject.setProjectType(project.getProjectType());
        existingProject.setStartDate(project.getStartDate());
        existingProject.setEndDate(project.getEndDate());
        existingProject.setDescription(project.getDescription());
        existingProject.setUpdatedBy(username);
        existingProject.setUpdatedTime(LocalDateTime.now());

        projectMapper.updateById(existingProject);
        log.info("更新项目成功: {}", id);
        return existingProject;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long id, String username) {
        Project project = projectMapper.selectById(id);
        if (project == null || project.getIsDeleted() == 1) {
            throw new BizException("项目不存在");
        }

        // 逻辑删除
        projectMapper.deleteById(id);
        log.info("删除项目成功: {}", id);
    }

    @Override
    public Project getProjectById(Long id) {
        return projectMapper.selectById(id);
    }

    @Override
    public IPage<Project> getProjectPage(Page<Project> page, Integer status, Integer projectType, String keyword) {
        return projectMapper.selectProjectPage(page, status, projectType, keyword);
    }

    @Override
    public List<Project> getActiveProjects() {
        return projectMapper.selectActiveProjects();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveProject(Long id, String password, String reason, String username, String ip) {
        // 验证密码 - 使用当前登录用户的密码进行验证
        if (!verifyAdminPassword(password, username)) {
            throw new BizException("密码验证失败");
        }

        Project project = projectMapper.selectById(id);
        if (project == null || project.getIsDeleted() == 1) {
            throw new BizException("项目不存在");
        }

        if (project.getStatus() == Project.Status.ARCHIVED.getCode()) {
            throw new BizException("项目已归档，无需重复操作");
        }

        // 更新项目状态
        project.setStatus(Project.Status.ARCHIVED.getCode());
        project.setArchiveTime(LocalDateTime.now());
        project.setArchiveBy(username);
        project.setArchiveReason(reason);
        project.setUpdatedBy(username);
        projectMapper.updateById(project);

        // 记录操作日志
        ProjectOperationLog operationLog = new ProjectOperationLog();
        operationLog.setProjectId(id);
        operationLog.setOperationType(ProjectOperationLog.OperationType.ARCHIVE.getCode());
        operationLog.setOperationBy(username);
        operationLog.setOperationIp(ip);
        operationLog.setReason(reason);
        operationLogMapper.insert(operationLog);

        log.info("归档项目成功: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unarchiveProject(Long id, String password, String reason, String username, String ip) {
        // 验证密码 - 使用当前登录用户的密码进行验证
        if (!verifyAdminPassword(password, username)) {
            throw new BizException("密码验证失败");
        }

        Project project = projectMapper.selectById(id);
        if (project == null || project.getIsDeleted() == 1) {
            throw new BizException("项目不存在");
        }

        if (project.getStatus() == Project.Status.IN_PROGRESS.getCode()) {
            throw new BizException("项目进行中，无需撤回归档");
        }

        // 更新项目状态
        project.setStatus(Project.Status.IN_PROGRESS.getCode());
        project.setArchiveTime(null);
        project.setArchiveBy(null);
        project.setArchiveReason(null);
        project.setUpdatedBy(username);
        projectMapper.updateById(project);

        // 记录操作日志
        ProjectOperationLog operationLog = new ProjectOperationLog();
        operationLog.setProjectId(id);
        operationLog.setOperationType(ProjectOperationLog.OperationType.UNARCHIVE.getCode());
        operationLog.setOperationBy(username);
        operationLog.setOperationIp(ip);
        operationLog.setReason(reason);
        operationLogMapper.insert(operationLog);

        log.info("撤回归档成功: {}", id);
    }

    @Override
    public List<ProjectOperationLog> getProjectOperationLogs(Long projectId) {
        return operationLogMapper.selectByProjectId(projectId);
    }

    @Override
    public ProjectOverviewVO getProjectOverview(Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null || project.getIsDeleted() == 1) {
            throw new BizException("项目不存在");
        }

        ProjectOverviewVO vo = new ProjectOverviewVO();
        vo.setProject(project);

        // 统计礼金收入
        BigDecimal totalIncome = giftIncomeMapper.sumAmountByProjectId(projectId);
        Long incomeCount = giftIncomeMapper.countByProjectId(projectId);
        vo.setTotalIncome(totalIncome != null ? totalIncome : BigDecimal.ZERO);
        vo.setIncomeCount(incomeCount != null ? incomeCount : 0L);

        // 统计办事支出
        BigDecimal totalExpense = expenseMapper.sumAmountByProjectId(projectId);
        Long expenseCount = expenseMapper.countByProjectId(projectId);
        vo.setTotalExpense(totalExpense != null ? totalExpense : BigDecimal.ZERO);
        vo.setExpenseCount(expenseCount != null ? expenseCount : 0L);

        // 计算结余
        vo.setBalance(vo.getTotalIncome().subtract(vo.getTotalExpense()));

        // 获取最近记录
        vo.setRecentIncomes(giftIncomeMapper.selectRecentByProjectId(projectId, 5));
        vo.setRecentExpenses(expenseMapper.selectRecentByProjectId(projectId, 5));

        return vo;
    }

    @Override
    public boolean isProjectEditable(Long projectId) {
        if (projectId == null) {
            return false;
        }
        Project project = projectMapper.selectById(projectId);
        if (project == null || project.getIsDeleted() == 1) {
            return false;
        }
        return project.getStatus() == Project.Status.IN_PROGRESS.getCode();
    }

    /**
     * 验证管理员密码
     * @param password 输入的密码
     * @param username 当前登录用户名
     * @return 验证结果
     */
    private boolean verifyAdminPassword(String password, String username) {
        // 从数据库查询用户密码进行验证
        SysUser user = userMapper.selectByUsername(username);
        if (user == null || user.getIsDeleted() == 1) {
            return false;
        }
        return passwordEncoder.matches(password, user.getPassword());
    }
}
