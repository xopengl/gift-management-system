package com.gift.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gift.management.entity.ExpenseCategory;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 支出分类Mapper
 */
public interface ExpenseCategoryMapper extends BaseMapper<ExpenseCategory> {

    /**
     * 查询所有启用的分类
     */
    @Select("SELECT * FROM expense_category WHERE status = 1 ORDER BY sort_order")
    List<ExpenseCategory> selectAllActive();
}
