package com.gift.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gift.management.entity.Project;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 项目Mapper接口
 */
public interface ProjectMapper extends BaseMapper<Project> {

    /**
     * 分页查询项目列表
     */
    IPage<Project> selectProjectPage(Page<Project> page,
            @Param("status") Integer status,
            @Param("projectType") Integer projectType,
            @Param("keyword") String keyword);

    /**
     * 查询所有进行中项目
     */
    @Select("SELECT * FROM project WHERE status = 1 AND is_deleted = 0 ORDER BY created_time DESC")
    List<Project> selectActiveProjects();

    /**
     * 根据项目编码查询
     */
    @Select("SELECT * FROM project WHERE project_code = #{projectCode} AND is_deleted = 0")
    Project selectByProjectCode(@Param("projectCode") String projectCode);

    /**
     * 生成项目编码
     * 格式: XM + 年月日 + 3位序号
     */
    @Select("SELECT CONCAT('XM', DATE_FORMAT(CURDATE(), '%Y%m%d'), LPAD(COALESCE(MAX(CAST(SUBSTRING(project_code, 11) AS UNSIGNED)), 0) + 1, 3, '0')) " +
            "FROM project WHERE project_code LIKE CONCAT('XM', DATE_FORMAT(CURDATE(), '%Y%m%d'), '%')")
    String generateProjectCode();
}
