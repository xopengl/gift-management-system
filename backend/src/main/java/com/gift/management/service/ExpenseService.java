package com.gift.management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gift.management.dto.ExpenseDTO;
import com.gift.management.entity.Expense;
import com.gift.management.vo.ExpenseVO;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 办事支出服务接口
 */
public interface ExpenseService extends IService<Expense> {

    /**
     * 新增支出记录
     */
    ExpenseVO addExpense(ExpenseDTO dto);

    /**
     * 修改支出记录
     */
    ExpenseVO updateExpense(Long id, ExpenseDTO dto);

    /**
     * 删除支出记录
     */
    void deleteExpense(Long id);

    /**
     * 根据ID查询支出记录
     */
    ExpenseVO getExpenseById(Long id);

    /**
     * 分页查询支出记录列表
     */
    IPage<ExpenseVO> getExpensePage(Integer current, Integer size,
            LocalDate startDate, LocalDate endDate,
            String purpose, Long categoryId,
            String payee, Integer paymentMethod,
            Long projectId);

    /**
     * 获取今日支出统计
     * @param projectId 项目ID（可选，用于过滤特定项目的数据）
     */
    Map<String, Object> getTodayStatistics(Long projectId);

    /**
     * 获取总支出统计
     * @param projectId 项目ID（可选，用于过滤特定项目的数据）
     */
    Map<String, Object> getTotalStatistics(Long projectId);

    /**
     * 按用途分类统计
     * @param projectId 项目ID
     */
    List<Map<String, Object>> statisticsByCategory(Long projectId);

    /**
     * 导出办事支出Excel
     */
    void exportExcel(LocalDate startDate, LocalDate endDate,
            String purpose, Long categoryId,
            String payee, Integer paymentMethod,
            HttpServletResponse response) throws IOException;
}
