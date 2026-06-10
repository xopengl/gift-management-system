package com.gift.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gift.management.common.Result;
import com.gift.management.dto.GiftIncomeDTO;
import com.gift.management.service.GiftIncomeService;
import com.gift.management.service.PermissionService;
import com.gift.management.vo.GiftIncomeVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 礼金收入管理控制器
 */
@RestController
@RequestMapping("/gift-income")
@RequiredArgsConstructor
public class GiftIncomeController {

    private final GiftIncomeService giftIncomeService;
    private final PermissionService permissionService;

    /**
     * 新增礼金记录
     */
    @PostMapping
    public Result<GiftIncomeVO> add(@Valid @RequestBody GiftIncomeDTO dto) {
        GiftIncomeVO vo = giftIncomeService.addGiftIncome(dto);
        return Result.success("保存成功", vo);
    }

    /**
     * 修改礼金记录
     */
    @PutMapping("/{id}")
    public Result<GiftIncomeVO> update(@PathVariable Long id, @Valid @RequestBody GiftIncomeDTO dto) {
        GiftIncomeVO vo = giftIncomeService.updateGiftIncome(id, dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除礼金记录
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        giftIncomeService.deleteGiftIncome(id);
        return Result.success("删除成功", null);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<GiftIncomeVO> getById(@PathVariable Long id) {
        GiftIncomeVO vo = giftIncomeService.getGiftIncomeById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询礼金记录列表
     */
    @GetMapping("/page")
    public Result<IPage<GiftIncomeVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String guestName,
            @RequestParam(required = false) String relationship,
            @RequestParam(required = false) Integer paymentType,
            @RequestParam(required = false) String receiver,
            @RequestParam(required = false) Long projectId) {
        IPage<GiftIncomeVO> page = giftIncomeService.getGiftIncomePage(current, size,
                startDate, endDate, guestName, relationship, paymentType, receiver, projectId);
        return Result.success(page);
    }

    /**
     * 获取今日收入统计
     */
    @GetMapping("/statistics/today")
    public Result<Map<String, Object>> getTodayStatistics(
            @RequestParam(required = false) Long projectId) {
        Map<String, Object> statistics = giftIncomeService.getTodayStatistics(projectId);
        return Result.success(statistics);
    }

    /**
     * 获取总收入统计
     */
    @GetMapping("/statistics/total")
    public Result<Map<String, Object>> getTotalStatistics(
            @RequestParam(required = false) Long projectId) {
        Map<String, Object> statistics = giftIncomeService.getTotalStatistics(projectId);
        return Result.success(statistics);
    }

    /**
     * 按支付方式统计
     */
    @GetMapping("/statistics/by-payment-type")
    public Result<List<Map<String, Object>>> statisticsByPaymentType(
            @RequestParam(required = false) Long projectId) {
        List<Map<String, Object>> list = giftIncomeService.statisticsByPaymentType(projectId);
        return Result.success(list);
    }

    /**
     * 按关系统计
     */
    @GetMapping("/statistics/by-relationship")
    public Result<List<Map<String, Object>>> statisticsByRelationship(
            @RequestParam(required = false) Long projectId) {
        List<Map<String, Object>> list = giftIncomeService.statisticsByRelationship(projectId);
        return Result.success(list);
    }

    /**
     * 导出礼金收入Excel
     */
    @GetMapping("/export")
    public void exportExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String guestName,
            @RequestParam(required = false) String relationship,
            @RequestParam(required = false) Integer paymentType,
            @RequestParam(required = false) String receiver,
            HttpServletResponse response) throws IOException {
        giftIncomeService.exportExcel(startDate, endDate, guestName, relationship, paymentType, receiver, response);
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
            return null;
        }
    }
}
