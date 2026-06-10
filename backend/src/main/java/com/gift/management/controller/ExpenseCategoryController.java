package com.gift.management.controller;

import com.gift.management.common.Result;
import com.gift.management.entity.ExpenseCategory;
import com.gift.management.service.ExpenseCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 支出分类控制器
 */
@RestController
@RequestMapping("/expense-category")
@RequiredArgsConstructor
public class ExpenseCategoryController {

    private final ExpenseCategoryService categoryService;

    /**
     * 获取所有分类列表
     */
    @GetMapping("/list")
    public Result<List<ExpenseCategory>> list() {
        List<ExpenseCategory> list = categoryService.list();
        return Result.success(list);
    }

    /**
     * 获取启用的分类列表
     */
    @GetMapping("/active")
    public Result<List<ExpenseCategory>> getActiveCategories() {
        List<ExpenseCategory> list = categoryService.getActiveCategories();
        return Result.success(list);
    }
}

/**
 * 支出分类控制器 - 兼容前端路径
 */
@RestController
@RequestMapping("/expense")
@RequiredArgsConstructor
class ExpenseCategoryControllerV2 {

    private final ExpenseCategoryService categoryService;

    /**
     * 获取所有分类列表 - 兼容前端路径 /expense/categories
     */
    @GetMapping("/categories")
    public Result<List<ExpenseCategory>> getCategories() {
        List<ExpenseCategory> list = categoryService.list();
        return Result.success(list);
    }
}
