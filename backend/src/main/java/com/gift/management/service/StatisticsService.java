package com.gift.management.service;

import com.gift.management.vo.StatisticsVO;

import java.time.LocalDate;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取综合统计数据
     */
    StatisticsVO getStatistics();

    /**
     * 获取今日数据公示
     */
    StatisticsVO getTodayPublicData();

    /**
     * 获取历史数据公示
     */
    StatisticsVO getHistoryPublicData(LocalDate date);

    /**
     * 获取收支趋势数据
     */
    StatisticsVO getTrendData(LocalDate startDate, LocalDate endDate);
}
