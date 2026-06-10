package com.gift.management.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 办事支出VO
 */
@Data
public class ExpenseVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 支出时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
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
     * 用途分类名称
     */
    private String categoryName;

    /**
     * 领用人
     */
    private String payee;

    /**
     * 支付方式:1-现金,2-转账,3-刷卡,4-其他
     */
    private Integer paymentMethod;

    /**
     * 支付方式名称
     */
    private String paymentMethodName;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
