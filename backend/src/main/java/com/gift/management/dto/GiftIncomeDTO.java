package com.gift.management.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 礼金收入DTO
 */
@Data
public class GiftIncomeDTO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 所属项目ID
     */
    private Long projectId;

    /**
     * 记录时间
     */
    @NotNull(message = "记录时间不能为空")
    private LocalDateTime recordTime;

    /**
     * 客人姓名
     */
    @NotBlank(message = "客人姓名不能为空")
    @Size(max = 50, message = "客人姓名长度不能超过50个字符")
    private String guestName;

    /**
     * 与主人关系
     */
    @NotBlank(message = "与主人关系不能为空")
    @Size(max = 50, message = "关系长度不能超过50个字符")
    private String relationship;

    /**
     * 礼金金额
     */
    @NotNull(message = "礼金金额不能为空")
    @DecimalMin(value = "0.01", message = "礼金金额必须大于0")
    @DecimalMax(value = "99999999.99", message = "礼金金额不能超过99999999.99")
    private BigDecimal amount;

    /**
     * 礼金形式:1-现金,2-微信,3-支付宝,4-其他
     */
    @NotNull(message = "礼金形式不能为空")
    @Min(value = 1, message = "礼金形式不正确")
    @Max(value = 4, message = "礼金形式不正确")
    private Integer paymentType;

    /**
     * 收礼人
     */
    @NotBlank(message = "收礼人不能为空")
    @Size(max = 50, message = "收礼人长度不能超过50个字符")
    private String receiver;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
}
