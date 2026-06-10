package com.gift.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目实体类
 * 对应数据库表: project
 */
@Data
@TableName("project")
public class Project {

    /**
     * 项目ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目类型: 1-红事, 2-白事
     */
    private Integer projectType;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 项目描述
     */
    private String description;

    /**
     * 状态: 0-已归档, 1-进行中
     */
    private Integer status;

    /**
     * 归档时间
     */
    private LocalDateTime archiveTime;

    /**
     * 归档人
     */
    private String archiveBy;

    /**
     * 归档原因
     */
    private String archiveReason;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 删除标记: 0-正常, 1-已删除
     */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer isDeleted;

    /**
     * 项目类型枚举
     */
    public enum ProjectType {
        RED(1, "红事"),
        WHITE(2, "白事");

        private final int code;
        private final String name;

        ProjectType(int code, String name) {
            this.code = code;
            this.name = name;
        }

        public int getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public static String getNameByCode(int code) {
            for (ProjectType type : values()) {
                if (type.code == code) {
                    return type.name;
                }
            }
            return "未知";
        }
    }

    /**
     * 项目状态枚举
     */
    public enum Status {
        ARCHIVED(0, "已归档"),
        IN_PROGRESS(1, "进行中");

        private final int code;
        private final String name;

        Status(int code, String name) {
            this.code = code;
            this.name = name;
        }

        public int getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public static String getNameByCode(int code) {
            for (Status status : values()) {
                if (status.code == code) {
                    return status.name;
                }
            }
            return "未知";
        }
    }
}
