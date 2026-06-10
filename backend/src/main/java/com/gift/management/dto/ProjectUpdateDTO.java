package com.gift.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 更新项目请求DTO
 */
@Data
public class ProjectUpdateDTO {

    /**
     * 项目名称
     */
    @NotBlank(message = "项目名称不能为空")
    private String projectName;

    /**
     * 项目类型: 1-红事, 2-白事
     */
    @NotNull(message = "项目类型不能为空")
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
}
