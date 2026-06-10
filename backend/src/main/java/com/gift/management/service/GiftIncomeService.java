package com.gift.management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gift.management.dto.GiftIncomeDTO;
import com.gift.management.entity.GiftIncome;
import com.gift.management.vo.GiftIncomeVO;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 礼金收入服务接口
 */
public interface GiftIncomeService extends IService<GiftIncome> {

    /**
     * 新增礼金记录
     */
    GiftIncomeVO addGiftIncome(GiftIncomeDTO dto);

    /**
     * 修改礼金记录
     */
    GiftIncomeVO updateGiftIncome(Long id, GiftIncomeDTO dto);

    /**
     * 删除礼金记录
     */
    void deleteGiftIncome(Long id);

    /**
     * 根据ID查询礼金记录
     */
    GiftIncomeVO getGiftIncomeById(Long id);

    /**
     * 分页查询礼金记录列表
     */
    IPage<GiftIncomeVO> getGiftIncomePage(Integer current, Integer size,
            LocalDate startDate, LocalDate endDate,
            String guestName, String relationship,
            Integer paymentType, String receiver,
            Long projectId);

    /**
     * 获取今日收入统计
     * @param projectId 项目ID（可选，用于过滤特定项目的数据）
     */
    Map<String, Object> getTodayStatistics(Long projectId);

    /**
     * 获取总收入统计
     * @param projectId 项目ID（可选，用于过滤特定项目的数据）
     */
    Map<String, Object> getTotalStatistics(Long projectId);

    /**
     * 按支付方式统计
     * @param projectId 项目ID
     */
    List<Map<String, Object>> statisticsByPaymentType(Long projectId);

    /**
     * 按关系统计
     * @param projectId 项目ID
     */
    List<Map<String, Object>> statisticsByRelationship(Long projectId);

    /**
     * 导出礼金收入Excel
     */
    void exportExcel(LocalDate startDate, LocalDate endDate,
            String guestName, String relationship,
            Integer paymentType, String receiver,
            HttpServletResponse response) throws IOException;
}
