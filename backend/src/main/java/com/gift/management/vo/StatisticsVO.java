package com.gift.management.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 统计数据VO
 */
@Data
public class StatisticsVO {

    /**
     * 总收入金额
     */
    private BigDecimal totalIncome;

    /**
     * 总支出金额
     */
    private BigDecimal totalExpense;

    /**
     * 结余金额
     */
    private BigDecimal balance;

    /**
     * 收入笔数
     */
    private Long incomeCount;

    /**
     * 支出笔数
     */
    private Long expenseCount;

    /**
     * 今日收入
     */
    private BigDecimal todayIncome;

    /**
     * 今日支出
     */
    private BigDecimal todayExpense;

    /**
     * 今日收入笔数
     */
    private Long todayIncomeCount;

    /**
     * 今日支出笔数
     */
    private Long todayExpenseCount;

    /**
     * 按支付方式分类统计（收入）
     */
    private List<Map<String, Object>> incomeByPaymentType;

    /**
     * 按关系分类统计（收入）
     */
    private List<Map<String, Object>> incomeByRelationship;

    /**
     * 按用途分类统计（支出）
     */
    private List<Map<String, Object>> expenseByCategory;

    /**
     * 收支趋势（按日期）
     */
    private List<Map<String, Object>> trendByDate;
}
