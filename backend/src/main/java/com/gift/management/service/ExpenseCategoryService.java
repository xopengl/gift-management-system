package com.gift.management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gift.management.entity.ExpenseCategory;

import java.util.List;

/**
 * 支出分类服务接口
 */
public interface ExpenseCategoryService extends IService<ExpenseCategory> {

    /**
     * 获取启用的分类列表
     */
    List<ExpenseCategory> getActiveCategories();
}
