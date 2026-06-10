package com.gift.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gift.management.entity.ProjectOperationLog;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 项目操作日志Mapper接口
 */
public interface ProjectOperationLogMapper extends BaseMapper<ProjectOperationLog> {

    /**
     * 根据项目ID查询操作日志
     */
    @Select("SELECT * FROM project_operation_log WHERE project_id = #{projectId} ORDER BY operation_time DESC")
    List<ProjectOperationLog> selectByProjectId(@Param("projectId") Long projectId);
}
