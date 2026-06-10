package com.gift.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 办事支出实体类
 */
@Data
@TableName("expense")
public class Expense implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属项目ID
     */
    private Long projectId;

    /**
     * 支出时间
     */
    private LocalDateTime expenseTime;

    /**
     * 支出金额
     */
    private BigDecimal amount;

    /**
     * 支出用途
     */
    private String purpose;

    /**
     * 用途分类ID
     */
    private Long categoryId;

    /**
     * 领用人
     */
    private String payee;

    /**
     * 支付方式:1-现金,2-转账,3-刷卡,4-其他
     */
    private Integer paymentMethod;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 发票信息
     */
    private String invoiceInfo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 创建人ID
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;

    /**
     * 更新人ID
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;

    /**
     * 删除标记:0-正常,1-已删除
     */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}
