package com.gift.management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gift.management.dto.LoginDTO;
import com.gift.management.entity.SysUser;
import com.gift.management.vo.UserVO;

import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService extends IService<SysUser> {

    /**
     * 用户登录
     */
    Map<String, Object> login(LoginDTO loginDTO);

    /**
     * 根据用户名查询用户
     */
    SysUser getByUsername(String username);

    /**
     * 获取当前登录用户信息
     */
    UserVO getCurrentUser();

    /**
     * 更新用户主题
     */
    void updateTheme(String theme);

    /**
     * 修改当前用户密码
     * @param userId 用户ID
     * @param oldPassword 原密码
     * @param newPassword 新密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}
