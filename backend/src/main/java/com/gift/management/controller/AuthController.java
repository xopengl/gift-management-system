package com.gift.management.controller;

import com.gift.management.common.Result;
import com.gift.management.dto.LoginDTO;
import com.gift.management.service.UserService;
import com.gift.management.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        Map<String, Object> result = userService.login(loginDTO);
        return Result.success("登录成功", result);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<UserVO> getUserInfo() {
        UserVO userInfo = userService.getCurrentUser();
        return Result.success(userInfo);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        // TODO: 实现登出逻辑，清除token等
        return Result.success("登出成功", null);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<String> changePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        if (oldPassword == null || oldPassword.isEmpty()) {
            return Result.error("原密码不能为空");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error("新密码不能为空");
        }
        if (newPassword.length() < 6) {
            return Result.error("新密码长度至少6位");
        }

        // 获取当前用户ID
        UserVO currentUser = userService.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            return Result.error("未登录或登录已过期");
        }

        userService.changePassword(currentUser.getId(), oldPassword, newPassword);
        return Result.success("密码修改成功", null);
    }

    /**
     * 更新主题
     */
    @PutMapping("/theme")
    public Result<String> updateTheme(@RequestBody Map<String, String> params) {
        String theme = params.get("theme");
        userService.updateTheme(theme);
        return Result.success("主题更新成功", null);
    }
}
