package com.gift.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限操作日志实体类
 * 记录权限授权、撤销、修改等操作
 */
@Data
@TableName("sys_permission_log")
public class SysPermissionLog {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作类型: GRANT-授权, REVOKE-撤销, MODIFY-修改
     */
    private String operationType;

    /**
     * 操作用户ID
     */
    private Long operatorId;

    /**
     * 目标用户ID
     */
    private Long targetUserId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 操作IP
     */
    private String operationIp;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;

    /**
     * 操作结果: 0-失败, 1-成功
     */
    private Integer result;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 操作类型枚举
     */
    public enum OperationType {
        GRANT("GRANT", "授权"),
        REVOKE("REVOKE", "撤销"),
        MODIFY("MODIFY", "修改");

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
    }

    /**
     * 操作结果枚举
     */
    public enum Result {
        FAILED(0, "失败"),
        SUCCESS(1, "成功");

        private final int code;
        private final String name;

        Result(int code, String name) {
            this.code = code;
            this.name = name;
        }

        public int getCode() {
            return code;
        }

        public String getName() {
            return name;
        }
    }
}
