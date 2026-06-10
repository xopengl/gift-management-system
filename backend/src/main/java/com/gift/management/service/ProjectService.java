package com.gift.management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gift.management.entity.Project;
import com.gift.management.entity.ProjectOperationLog;

import java.util.List;

/**
 * 项目服务接口
 */
public interface ProjectService {

    /**
     * 创建项目
     */
    Project createProject(Project project, String username);

    /**
     * 更新项目
     */
    Project updateProject(Long id, Project project, String username);

    /**
     * 删除项目
     */
    void deleteProject(Long id, String username);

    /**
     * 根据ID查询项目
     */
    Project getProjectById(Long id);

    /**
     * 分页查询项目列表
     */
    IPage<Project> getProjectPage(Page<Project> page, Integer status, Integer projectType, String keyword);

    /**
     * 查询所有进行中项目
     */
    List<Project> getActiveProjects();

    /**
     * 归档项目
     */
    void archiveProject(Long id, String password, String reason, String username, String ip);

    /**
     * 撤回归档
     */
    void unarchiveProject(Long id, String password, String reason, String username, String ip);

    /**
     * 获取项目操作日志
     */
    List<ProjectOperationLog> getProjectOperationLogs(Long projectId);

    /**
     * 获取项目统计概览
     */
    ProjectOverviewVO getProjectOverview(Long projectId);

    /**
     * 验证项目是否可编辑
     */
    boolean isProjectEditable(Long projectId);

    /**
     * 项目概览VO
     */
    class ProjectOverviewVO {
        // 项目基本信息
        private Project project;
        // 礼金收入总额
        private java.math.BigDecimal totalIncome;
        // 礼金收入笔数
        private Long incomeCount;
        // 办事支出总额
        private java.math.BigDecimal totalExpense;
        // 办事支出笔数
        private Long expenseCount;
        // 收支结余
        private java.math.BigDecimal balance;
        // 最近收入记录
        private List<?> recentIncomes;
        // 最近支出记录
        private List<?> recentExpenses;

        // Getters and Setters
        public Project getProject() { return project; }
        public void setProject(Project project) { this.project = project; }
        public java.math.BigDecimal getTotalIncome() { return totalIncome; }
        public void setTotalIncome(java.math.BigDecimal totalIncome) { this.totalIncome = totalIncome; }
        public Long getIncomeCount() { return incomeCount; }
        public void setIncomeCount(Long incomeCount) { this.incomeCount = incomeCount; }
        public java.math.BigDecimal getTotalExpense() { return totalExpense; }
        public void setTotalExpense(java.math.BigDecimal totalExpense) { this.totalExpense = totalExpense; }
        public Long getExpenseCount() { return expenseCount; }
        public void setExpenseCount(Long expenseCount) { this.expenseCount = expenseCount; }
        public java.math.BigDecimal getBalance() { return balance; }
        public void setBalance(java.math.BigDecimal balance) { this.balance = balance; }
        public List<?> getRecentIncomes() { return recentIncomes; }
        public void setRecentIncomes(List<?> recentIncomes) { this.recentIncomes = recentIncomes; }
        public List<?> getRecentExpenses() { return recentExpenses; }
        public void setRecentExpenses(List<?> recentExpenses) { this.recentExpenses = recentExpenses; }
    }
}
