package com.gift.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gift.management.entity.SysPermissionLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 权限操作日志Mapper接口
 */
@Mapper
public interface SysPermissionLogMapper extends BaseMapper<SysPermissionLog> {

    /**
     * 根据操作用户ID查询日志
     *
     * @param operatorId 操作用户ID
     * @return 日志列表
     */
    @Select("SELECT * FROM sys_permission_log WHERE operator_id = #{operatorId} ORDER BY operation_time DESC")
    List<SysPermissionLog> selectByOperatorId(@Param("operatorId") Long operatorId);

    /**
     * 根据目标用户ID查询日志
     *
     * @param targetUserId 目标用户ID
     * @return 日志列表
     */
    @Select("SELECT * FROM sys_permission_log WHERE target_user_id = #{targetUserId} ORDER BY operation_time DESC")
    List<SysPermissionLog> selectByTargetUserId(@Param("targetUserId") Long targetUserId);

    /**
     * 根据项目ID查询日志
     *
     * @param projectId 项目ID
     * @return 日志列表
     */
    @Select("SELECT * FROM sys_permission_log WHERE project_id = #{projectId} ORDER BY operation_time DESC")
    List<SysPermissionLog> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据操作类型查询日志
     *
     * @param operationType 操作类型
     * @return 日志列表
     */
    @Select("SELECT * FROM sys_permission_log WHERE operation_type = #{operationType} ORDER BY operation_time DESC")
    List<SysPermissionLog> selectByOperationType(@Param("operationType") String operationType);
}
