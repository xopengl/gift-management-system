package com.gift.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gift.management.entity.ExpenseCategory;
import com.gift.management.mapper.ExpenseCategoryMapper;
import com.gift.management.service.ExpenseCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 支出分类服务实现类
 */
@Service
public class ExpenseCategoryServiceImpl extends ServiceImpl<ExpenseCategoryMapper, ExpenseCategory> implements ExpenseCategoryService {

    @Override
    public List<ExpenseCategory> getActiveCategories() {
        LambdaQueryWrapper<ExpenseCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpenseCategory::getStatus, 1)
               .orderByAsc(ExpenseCategory::getSortOrder);
        return list(wrapper);
    }
}
