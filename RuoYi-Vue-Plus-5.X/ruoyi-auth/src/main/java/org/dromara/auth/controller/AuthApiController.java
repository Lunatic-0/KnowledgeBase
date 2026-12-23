package org.dromara.auth.controller;

import cn.dev33.satoken.secure.SaSecureUtil;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.system.domain.bo.SysUserBo;
import org.dromara.system.service.ISysUserService;
import org.dromara.auth.model.LoginRequest;
import org.dromara.auth.model.RegisterRequest;
import org.dromara.auth.service.AuthService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    @Resource
    private AuthService authService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public R<Void> register(@Validated(AddGroup.class) @RequestBody RegisterRequest registerBody) {
        // 1. 校验两次密码
        if (!registerBody.getPassword().equals(registerBody.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }

        // 2. 构建用户对象
        SysUserBo userBo = new SysUserBo();
        userBo.setUserName(registerBody.getEmail());  // 用户名 = 邮箱
        userBo.setEmail(registerBody.getEmail());
        userBo.setNickName(registerBody.getEmail().split("@")[0]);
        userBo.setPassword(registerBody.getPassword());

        // 3. 调用注册服务
        try {
            authService.register(userBo);
            return R.ok("注册成功");
        } catch (ServiceException e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public R<String> login(@RequestBody LoginRequest loginBody) {
        try {
            String token = authService.emailLogin(
                loginBody.getUsername(),
                loginBody.getPassword(),
                loginBody.getRememberMe() != null && loginBody.getRememberMe()
            );
            return R.ok(token);
        } catch (ServiceException e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public R<Void> logout() {
        authService.logout();
        return R.ok("退出成功");
    }
}