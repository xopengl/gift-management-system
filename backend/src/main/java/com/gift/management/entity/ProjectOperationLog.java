package com.gift.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 项目操作日志实体类
 * 对应数据库表: project_operation_log
 */
@Data
@TableName("project_operation_log")
public class ProjectOperationLog {

    /**
     * 日志ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 操作类型: ARCHIVE-归档, UNARCHIVE-撤回归档
     */
    private String operationType;

    /**
     * 操作人
     */
    private String operationBy;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;

    /**
     * 操作IP
     */
    private String operationIp;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 操作类型枚举
     */
    public enum OperationType {
        ARCHIVE("ARCHIVE", "归档"),
        UNARCHIVE("UNARCHIVE", "撤回归档");

        private final String code;
        private final String name;

        OperationType(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public static String getNameByCode(String code) {
            for (OperationType type : values()) {
                if (type.code.equals(code)) {
                    return type.name;
                }
            }
            return "未知";
        }
    }
}
