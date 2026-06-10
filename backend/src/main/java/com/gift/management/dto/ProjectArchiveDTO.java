package com.gift.management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 项目归档/撤回归档请求DTO
 */
@Data
public class ProjectArchiveDTO {

    /**
     * 管理员密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 操作原因
     */
    @NotBlank(message = "操作原因不能为空")
    private String reason;
}
