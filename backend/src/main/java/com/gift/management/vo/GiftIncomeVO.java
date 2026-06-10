package com.gift.management.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 礼金收入VO
 */
@Data
public class GiftIncomeVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 记录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime recordTime;

    /**
     * 客人姓名
     */
    private String guestName;

    /**
     * 与主人关系
     */
    private String relationship;

    /**
     * 礼金金额
     */
    private BigDecimal amount;

    /**
     * 礼金形式:1-现金,2-微信,3-支付宝,4-其他
     */
    private Integer paymentType;

    /**
     * 礼金形式名称
     */
    private String paymentTypeName;

    /**
     * 收礼人
     */
    private String receiver;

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
