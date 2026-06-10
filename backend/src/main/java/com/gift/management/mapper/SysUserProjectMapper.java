package com.gift.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gift.management.entity.SysUserProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户项目关联Mapper接口
 */
@Mapper
public interface SysUserProjectMapper extends BaseMapper<SysUserProject> {

    /**
     * 根据用户ID查询项目关联列表
     *
     * @param userId 用户ID
     * @return 项目关联列表
     */
    @Select("SELECT * FROM sys_user_project WHERE user_id = #{userId} AND status = 1")
    List<SysUserProject> selectByUserId(@Param("userId") Long userId);

    /**
     * 根据项目ID查询用户关联列表
     *
     * @param projectId 项目ID
     * @return 用户关联列表
     */
    @Select("SELECT * FROM sys_user_project WHERE project_id = #{projectId} AND status = 1")
    List<SysUserProject> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据用户ID和项目ID查询关联
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 关联信息
     */
    @Select("SELECT * FROM sys_user_project WHERE user_id = #{userId} AND project_id = #{projectId}")
    SysUserProject selectByUserIdAndProjectId(@Param("userId") Long userId, @Param("projectId") Long projectId);

    /**
     * 查询用户有权限的项目ID列表
     *
     * @param userId 用户ID
     * @return 项目ID列表
     */
    @Select("SELECT project_id FROM sys_user_project WHERE user_id = #{userId} AND status = 1")
    List<Long> selectProjectIdsByUserId(@Param("userId") Long userId);

    /**
     * 查询项目的用户ID列表
     *
     * @param projectId 项目ID
     * @return 用户ID列表
     */
    @Select("SELECT user_id FROM sys_user_project WHERE project_id = #{projectId} AND status = 1")
    List<Long> selectUserIdsByProjectId(@Param("projectId") Long projectId);

    /**
     * 检查用户是否有项目权限
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 是否有权限
     */
    @Select("SELECT COUNT(*) > 0 FROM sys_user_project WHERE user_id = #{userId} AND project_id = #{projectId} AND status = 1")
    boolean hasProjectPermission(@Param("userId") Long userId, @Param("projectId") Long projectId);

    /**
     * 检查用户是否为项目管理员
     *
     * @param userId 用户ID
     * @param projectId 项目ID
     * @return 是否为管理员
     */
    @Select("SELECT COUNT(*) > 0 FROM sys_user_project WHERE user_id = #{userId} AND project_id = #{projectId} AND role_type = 'ADMIN' AND status = 1")
    boolean isProjectAdmin(@Param("userId") Long userId, @Param("projectId") Long projectId);

    /**
     * 查询用户是否为任意项目的管理员
     *
     * @param userId 用户ID
     * @return 是否为项目管理员
     */
    @Select("SELECT COUNT(*) > 0 FROM sys_user_project WHERE user_id = #{userId} AND role_type = 'ADMIN' AND status = 1")
    boolean isAnyProjectAdmin(@Param("userId") Long userId);
}
