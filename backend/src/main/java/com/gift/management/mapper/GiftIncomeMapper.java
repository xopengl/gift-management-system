package com.gift.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gift.management.entity.GiftIncome;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 礼金收入Mapper
 */
public interface GiftIncomeMapper extends BaseMapper<GiftIncome> {

    /**
     * 分页查询礼金收入列表
     */
    IPage<GiftIncome> selectGiftIncomePage(Page<GiftIncome> page,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("guestName") String guestName,
            @Param("relationship") String relationship,
            @Param("paymentType") Integer paymentType,
            @Param("receiver") String receiver,
            @Param("projectId") Long projectId);

    /**
     * 统计今日收入
     * @param projectId 项目ID（可选）
     */
    @Select("<script>SELECT COALESCE(SUM(amount), 0) FROM gift_income WHERE DATE(record_time) = CURDATE() AND is_deleted = 0 " +
            "<if test='projectId != null'>AND project_id = #{projectId}</if></script>")
    BigDecimal sumTodayIncome(@Param("projectId") Long projectId);

    /**
     * 统计今日收入笔数
     * @param projectId 项目ID（可选）
     */
    @Select("<script>SELECT COUNT(*) FROM gift_income WHERE DATE(record_time) = CURDATE() AND is_deleted = 0 " +
            "<if test='projectId != null'>AND project_id = #{projectId}</if></script>")
    Long countTodayIncome(@Param("projectId") Long projectId);

    /**
     * 统计总收入
     * @param projectId 项目ID（可选）
     */
    @Select("<script>SELECT COALESCE(SUM(amount), 0) FROM gift_income WHERE is_deleted = 0 " +
            "<if test='projectId != null'>AND project_id = #{projectId}</if></script>")
    BigDecimal sumTotalIncome(@Param("projectId") Long projectId);

    /**
     * 统计总收入笔数
     * @param projectId 项目ID（可选）
     */
    @Select("<script>SELECT COUNT(*) FROM gift_income WHERE is_deleted = 0 " +
            "<if test='projectId != null'>AND project_id = #{projectId}</if></script>")
    Long countTotalIncome(@Param("projectId") Long projectId);

    /**
     * 按支付方式统计收入
     */
    List<Map<String, Object>> statisticsByPaymentType(@Param("projectId") Long projectId);

    /**
     * 按关系统计收入
     */
    List<Map<String, Object>> statisticsByRelationship(@Param("projectId") Long projectId);

    /**
     * 按日期统计收入趋势
     */
    @Select("SELECT DATE(record_time) as date, COALESCE(SUM(amount), 0) as amount, COUNT(*) as count " +
            "FROM gift_income WHERE record_time >= #{startDate} AND record_time <= #{endDate} AND is_deleted = 0 " +
            "GROUP BY DATE(record_time) ORDER BY date")
    List<Map<String, Object>> statisticsByDate(@Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);

    /**
     * 查询导出数据（不分页）
     */
    List<GiftIncome> selectListForExport(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("guestName") String guestName,
            @Param("relationship") String relationship,
            @Param("paymentType") Integer paymentType,
            @Param("receiver") String receiver);

    /**
     * 根据项目ID统计收入总额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM gift_income WHERE project_id = #{projectId} AND is_deleted = 0")
    BigDecimal sumAmountByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据项目ID统计收入笔数
     */
    @Select("SELECT COUNT(*) FROM gift_income WHERE project_id = #{projectId} AND is_deleted = 0")
    Long countByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据项目ID查询最近记录
     */
    @Select("SELECT * FROM gift_income WHERE project_id = #{projectId} AND is_deleted = 0 " +
            "ORDER BY record_time DESC LIMIT #{limit}")
    List<GiftIncome> selectRecentByProjectId(@Param("projectId") Long projectId, @Param("limit") Integer limit);
}
