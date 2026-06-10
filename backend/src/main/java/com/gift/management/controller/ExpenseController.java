package com.gift.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gift.management.common.Result;
import com.gift.management.dto.ExpenseDTO;
import com.gift.management.service.ExpenseService;
import com.gift.management.vo.ExpenseVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 办事支出管理控制器
 */
@RestController
@RequestMapping("/expense")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    /**
     * 新增支出记录
     */
    @PostMapping
    public Result<ExpenseVO> add(@Valid @RequestBody ExpenseDTO dto) {
        ExpenseVO vo = expenseService.addExpense(dto);
        return Result.success("保存成功", vo);
    }

    /**
     * 修改支出记录
     */
    @PutMapping("/{id}")
    public Result<ExpenseVO> update(@PathVariable Long id, @Valid @RequestBody ExpenseDTO dto) {
        ExpenseVO vo = expenseService.updateExpense(id, dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除支出记录
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return Result.success("删除成功", null);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<ExpenseVO> getById(@PathVariable Long id) {
        ExpenseVO vo = expenseService.getExpenseById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询支出记录列表
     */
    @GetMapping("/page")
    public Result<IPage<ExpenseVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String purpose,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String payee,
            @RequestParam(required = false) Integer paymentMethod,
            @RequestParam(required = false) Long projectId) {
        IPage<ExpenseVO> page = expenseService.getExpensePage(current, size,
                startDate, endDate, purpose, categoryId, payee, paymentMethod, projectId);
        return Result.success(page);
    }

    /**
     * 获取今日支出统计
     */
    @GetMapping("/statistics/today")
    public Result<Map<String, Object>> getTodayStatistics(
            @RequestParam(required = false) Long projectId) {
        Map<String, Object> statistics = expenseService.getTodayStatistics(projectId);
        return Result.success(statistics);
    }

    /**
     * 获取总支出统计
     */
    @GetMapping("/statistics/total")
    public Result<Map<String, Object>> getTotalStatistics(
            @RequestParam(required = false) Long projectId) {
        Map<String, Object> statistics = expenseService.getTotalStatistics(projectId);
        return Result.success(statistics);
    }

    /**
     * 按用途分类统计
     */
    @GetMapping("/statistics/by-category")
    public Result<List<Map<String, Object>>> statisticsByCategory(
            @RequestParam(required = false) Long projectId) {
        List<Map<String, Object>> list = expenseService.statisticsByCategory(projectId);
        return Result.success(list);
    }

    /**
     * 导出办事支出Excel
     */
    @GetMapping("/export")
    public void exportExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String purpose,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String payee,
            @RequestParam(required = false) Integer paymentMethod,
            HttpServletResponse response) throws IOException {
        expenseService.exportExcel(startDate, endDate, purpose, categoryId, payee, paymentMethod, response);
    }
}
