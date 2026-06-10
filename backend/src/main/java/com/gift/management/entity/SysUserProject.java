package com.gift.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户项目关联实体类
 * 用于实现项目隔离，记录用户与项目的关联关系
 */
@Data
@TableName("sys_user_project")
public class SysUserProject {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 角色类型: ADMIN-项目管理员, USER-项目操作员
     */
    private String roleType;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 授权人ID
     */
    private Long grantBy;

    /**
     * 授权时间
     */
    private LocalDateTime grantTime;

    /**
     * 过期时间(为空表示永久)
     */
    private LocalDateTime expireTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 角色类型枚举
     */
    public enum RoleType {
        ADMIN("ADMIN", "项目管理员"),
        USER("USER", "项目操作员");

        private final String code;
        private final String name;

        RoleType(String code, String name) {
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
     * 状态枚举
     */
    public enum Status {
        DISABLED(0, "禁用"),
        ENABLED(1, "启用");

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
    }

    /**
     * 检查权限是否过期
     */
    public boolean isExpired() {
        if (expireTime == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(expireTime);
    }

    /**
     * 检查是否有效（启用且未过期）
     */
    public boolean isValid() {
        return Status.ENABLED.getCode() == status && !isExpired();
    }
}
