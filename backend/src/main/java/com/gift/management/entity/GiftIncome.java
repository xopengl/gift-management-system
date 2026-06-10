package com.gift.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 礼金收入实体类
 */
@Data
@TableName("gift_income")
public class GiftIncome implements Serializable {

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
     * 记录时间
     */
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
