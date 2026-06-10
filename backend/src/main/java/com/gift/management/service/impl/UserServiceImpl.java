package com.gift.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gift.management.common.BizException;
import com.gift.management.dto.LoginDTO;
import com.gift.management.entity.SysRole;
import com.gift.management.entity.SysUser;
import com.gift.management.entity.SysUserProject;
import com.gift.management.mapper.SysRoleMapper;
import com.gift.management.mapper.SysUserMapper;
import com.gift.management.mapper.SysUserProjectMapper;
import com.gift.management.mapper.SysUserRoleMapper;
import com.gift.management.service.PermissionService;
import com.gift.management.service.UserService;
import com.gift.management.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final SysUserProjectMapper userProjectMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PermissionService permissionService;

    public UserServiceImpl(PasswordEncoder passwordEncoder, SysUserProjectMapper userProjectMapper,
                           SysRoleMapper roleMapper, SysUserRoleMapper userRoleMapper,
                           PermissionService permissionService) {
        this.passwordEncoder = passwordEncoder;
        this.userProjectMapper = userProjectMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.permissionService = permissionService;
    }

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        // 查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername())
               .eq(SysUser::getStatus, 1);
        SysUser user = getOne(wrapper);

        if (user == null) {
            throw new BizException("用户不存在或已被禁用");
        }

        // 验证密码（使用PasswordEncoder比对）
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BizException("密码错误");
        }

        // 更新最后登录时间
        user.setLastLoginTime(java.time.LocalDateTime.now());
        updateById(user);

        // 生成Token（简单实现，实际应该使用JWT）
        String token = "token_" + user.getId() + "_" + System.currentTimeMillis();

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", convertToVO(user));

        return result;
    }

    @Override
    public SysUser getByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return getOne(wrapper);
    }

    @Override
    public UserVO getCurrentUser() {
        // 从请求中获取当前用户ID
        Long userId = getCurrentUserIdFromRequest();
        if (userId == null) {
            throw new BizException("未登录或登录已过期");
        }
        
        SysUser user = getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return convertToVO(user);
    }
    
    /**
     * 从请求中获取当前用户ID
     * 从token中解析：token格式为 token_{userId}_{timestamp}
     */
    private Long getCurrentUserIdFromRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return null;
            }
            HttpServletRequest request = attributes.getRequest();
            
            // 从token中解析
            String token = request.getHeader("Authorization");
            if (token == null || token.isEmpty()) {
                // 尝试从参数获取
                token = request.getParameter("token");
            }
            
            if (token != null && !token.isEmpty()) {
                // 移除Bearer前缀
                if (token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }
                
                // 解析token：token_{userId}_{timestamp}
                if (token.startsWith("token_")) {
                    String[] parts = token.split("_");
                    if (parts.length >= 2) {
                        return Long.valueOf(parts[1]);
                    }
                }
            }
            
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void updateTheme(String theme) {
        // 从请求中获取当前用户ID
        Long userId = getCurrentUserIdFromRequest();
        if (userId == null) {
            throw new BizException("未登录或登录已过期");
        }
        
        SysUser user = getById(userId);
        if (user != null) {
            user.setTheme(theme);
            updateById(user);
        }
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        // 查询用户
        SysUser user = getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 验证原密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(java.time.LocalDateTime.now());
        updateById(user);
    }

    /**
     * 实体转换为VO
     * 从 sys_user_role 表查询实际角色，而不是使用 user.roleId
     */
    private UserVO convertToVO(SysUser user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);

        // 查询用户关联的项目
        List<SysUserProject> userProjects = userProjectMapper.selectByUserId(user.getId());
        List<Long> projectIds = userProjects.stream()
                .map(SysUserProject::getProjectId)
                .collect(Collectors.toList());
        vo.setProjectIds(projectIds);

        // 关键修复：从 sys_user_role 表查询用户的实际角色
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(user.getId());
        Long actualRoleId = roleIds.isEmpty() ? user.getRoleId() : roleIds.get(0);

        // 根据实际角色ID判断角色类型
        if (actualRoleId != null && actualRoleId == 1L) {
            // 系统管理员 - 可以访问所有项目
            vo.setRoleName("系统管理员");
            vo.setRoleCode("admin");
            vo.setPermissions(List.of("*"));
            // 系统管理员没有 projectIds 限制
            vo.setProjectIds(null);
        } else if (actualRoleId != null && actualRoleId == 2L) {
            // 项目管理员
            vo.setRoleName("项目管理员");
            vo.setRoleCode("project_admin");
            // 设置项目ID列表
            vo.setProjectIds(projectIds);
            // 从权限服务获取实际权限
            Set<String> permissions = permissionService.getUserPermissions(user.getId());
            vo.setPermissions(new ArrayList<>(permissions));
        } else if (actualRoleId != null && actualRoleId == 3L) {
            // 项目操作员（roleId为3）
            vo.setRoleName("项目操作员");
            vo.setRoleCode("project_operator");
            // 设置项目ID列表
            vo.setProjectIds(projectIds);
            // 从权限服务获取实际权限
            Set<String> permissions = permissionService.getUserPermissions(user.getId());
            vo.setPermissions(new ArrayList<>(permissions));
        } else {
            // 其他情况（roleId为null或其他值），根据项目关联判断
            if (!projectIds.isEmpty()) {
                // 有项目关联，设为项目操作员
                vo.setRoleName("项目操作员");
                vo.setRoleCode("project_operator");
                Set<String> permissions = permissionService.getUserPermissions(user.getId());
                vo.setPermissions(new ArrayList<>(permissions));
            } else {
                // 无项目关联，设为普通用户
                vo.setRoleName("普通用户");
                vo.setRoleCode("user");
                vo.setPermissions(List.of("user:read"));
            }
        }

        return vo;
    }
}
