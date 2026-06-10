package com.gift.management.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 办事支出DTO
 */
@Data
public class ExpenseDTO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 所属项目ID
     */
    private Long projectId;

    /**
     * 支出时间
     */
    @NotNull(message = "支出时间不能为空")
    private LocalDateTime expenseTime;

    /**
     * 支出金额
     */
    @NotNull(message = "支出金额不能为空")
    @DecimalMin(value = "0.01", message = "支出金额必须大于0")
    @DecimalMax(value = "99999999.99", message = "支出金额不能超过99999999.99")
    private BigDecimal amount;

    /**
     * 支出用途
     */
    @NotBlank(message = "支出用途不能为空")
    @Size(max = 100, message = "支出用途长度不能超过100个字符")
    private String purpose;

    /**
     * 用途分类ID
     */
    private Long categoryId;

    /**
     * 领用人
     */
    @NotBlank(message = "领用人不能为空")
    @Size(max = 50, message = "领用人长度不能超过50个字符")
    private String payee;

    /**
     * 支付方式:1-现金,2-转账,3-刷卡,4-其他
     */
    @NotNull(message = "支付方式不能为空")
    @Min(value = 1, message = "支付方式不正确")
    @Max(value = 4, message = "支付方式不正确")
    private Integer paymentMethod;

    /**
     * 供应商
     */
    @Size(max = 100, message = "供应商长度不能超过100个字符")
    private String supplier;

    /**
     * 发票信息
     */
    @Size(max = 200, message = "发票信息长度不能超过200个字符")
    private String invoiceInfo;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
}
