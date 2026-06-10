package com.gift.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gift.management.entity.Expense;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 办事支出Mapper
 */
public interface ExpenseMapper extends BaseMapper<Expense> {

    /**
     * 分页查询支出列表
     */
    IPage<Expense> selectExpensePage(Page<Expense> page,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("purpose") String purpose,
            @Param("categoryId") Long categoryId,
            @Param("payee") String payee,
            @Param("paymentMethod") Integer paymentMethod,
            @Param("projectId") Long projectId);

    /**
     * 统计今日支出
     * @param projectId 项目ID（可选）
     */
    @Select("<script>SELECT COALESCE(SUM(amount), 0) FROM expense WHERE DATE(expense_time) = CURDATE() AND is_deleted = 0 " +
            "<if test='projectId != null'>AND project_id = #{projectId}</if></script>")
    BigDecimal sumTodayExpense(@Param("projectId") Long projectId);

    /**
     * 统计今日支出笔数
     * @param projectId 项目ID（可选）
     */
    @Select("<script>SELECT COUNT(*) FROM expense WHERE DATE(expense_time) = CURDATE() AND is_deleted = 0 " +
            "<if test='projectId != null'>AND project_id = #{projectId}</if></script>")
    Long countTodayExpense(@Param("projectId") Long projectId);

    /**
     * 统计总支出
     * @param projectId 项目ID（可选）
     */
    @Select("<script>SELECT COALESCE(SUM(amount), 0) FROM expense WHERE is_deleted = 0 " +
            "<if test='projectId != null'>AND project_id = #{projectId}</if></script>")
    BigDecimal sumTotalExpense(@Param("projectId") Long projectId);

    /**
     * 统计总支出笔数
     * @param projectId 项目ID（可选）
     */
    @Select("<script>SELECT COUNT(*) FROM expense WHERE is_deleted = 0 " +
            "<if test='projectId != null'>AND project_id = #{projectId}</if></script>")
    Long countTotalExpense(@Param("projectId") Long projectId);

    /**
     * 按用途分类统计支出
     */
    List<Map<String, Object>> statisticsByCategory(@Param("projectId") Long projectId);

    /**
     * 按日期统计支出趋势
     */
    @Select("SELECT DATE(expense_time) as date, COALESCE(SUM(amount), 0) as amount, COUNT(*) as count " +
            "FROM expense WHERE expense_time >= #{startDate} AND expense_time <= #{endDate} AND is_deleted = 0 " +
            "GROUP BY DATE(expense_time) ORDER BY date")
    List<Map<String, Object>> statisticsByDate(@Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);

    /**
     * 查询导出数据（不分页）
     */
    List<Expense> selectListForExport(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("purpose") String purpose,
            @Param("categoryId") Long categoryId,
            @Param("payee") String payee,
            @Param("paymentMethod") Integer paymentMethod);

    /**
     * 根据项目ID统计支出总额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM expense WHERE project_id = #{projectId} AND is_deleted = 0")
    BigDecimal sumAmountByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据项目ID统计支出笔数
     */
    @Select("SELECT COUNT(*) FROM expense WHERE project_id = #{projectId} AND is_deleted = 0")
    Long countByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据项目ID查询最近记录
     */
    @Select("SELECT * FROM expense WHERE project_id = #{projectId} AND is_deleted = 0 " +
            "ORDER BY expense_time DESC LIMIT #{limit}")
    List<Expense> selectRecentByProjectId(@Param("projectId") Long projectId, @Param("limit") Integer limit);
}
