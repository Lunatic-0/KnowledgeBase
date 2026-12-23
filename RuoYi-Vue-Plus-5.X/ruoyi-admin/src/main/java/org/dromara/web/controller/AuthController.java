package org.dromara.web.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import jakarta.annotation.Resource;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.domain.model.LoginBody;
import org.dromara.common.core.domain.model.RegisterBody;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.system.domain.SysUser;
import org.dromara.system.domain.bo.SysUserBo;
import org.dromara.system.service.ISysUserService;
import org.dromara.web.service.SysLoginService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;





@RestController("webAuthController")  // 添加名称
@RequestMapping("/web/auth")
public class AuthController {
    private final ISysUserService userService;
    private final SysLoginService loginService;

    // 构造器注入（不需要任何注解）
    public AuthController(ISysUserService userService, SysLoginService loginService) {
        this.userService = userService;
        this.loginService = loginService;
    }


    /**
     * 用户注册
     */
    @PostMapping("/register")
    public R<Void> register(@Validated(AddGroup.class) @RequestBody RegisterBody registerBody) {
        // 1. 校验两次密码
        if (!registerBody.getPassword().equals(registerBody.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }

        // 2. 校验邮箱是否已存在
        SysUser existUser = userService.selectUserByEmail(registerBody.getEmail());
        if (existUser != null) {
            return R.fail("该邮箱已被注册");
        }

        // 3. 校验用户名是否已存在（使用邮箱作为用户名）
        SysUserBo checkBo = new SysUserBo();
        checkBo.setUserName(registerBody.getEmail());
        if (!userService.checkUserNameUnique(checkBo)) {
            return R.fail("该邮箱已被注册");
        }

        // 4. 创建用户
        SysUserBo userBo = new SysUserBo();
        userBo.setUserName(registerBody.getEmail());  // 用户名 = 邮箱
        userBo.setEmail(registerBody.getEmail());
        userBo.setNickName(registerBody.getEmail().split("@")[0]);  // 昵称取邮箱前缀


// 在注册方法中
        userBo.setPassword(BCrypt.hashpw(registerBody.getPassword()));
        userBo.setUserType("00");
        userBo.setStatus("0");

        // 5. 注册用户
        boolean result = userService.registerUser(userBo, "0");
        if (!result) {
            return R.fail("注册失败，请稍后重试");
        }
        return R.ok("注册成功");
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public R<String> login(@RequestBody LoginBody loginBody) {
        try {
            // 默认不记住，或者始终使用 false
            String token = loginService.emailLogin(
                loginBody.getUsername(),
                loginBody.getPassword(),
                false  // ← 直接写 false，不从请求中获取
            );
            return R.ok(token);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public R<Void> logout() {
        loginService.logout();
        return R.ok("退出成功");
    }
}