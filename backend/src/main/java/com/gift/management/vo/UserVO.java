package com.gift.management.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户视图对象
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String realName;

    private String phone;

    private String email;

    private Long roleId;

    private String roleName;

    private String roleCode;

    private Integer status;

    private String theme;

    private LocalDateTime lastLoginTime;

    private LocalDateTime createTime;

    /**
     * 用户关联的项目ID列表（项目管理员/操作员专属）
     */
    private List<Long> projectIds;

    /**
     * 权限列表
     */
    private List<String> permissions;
}
