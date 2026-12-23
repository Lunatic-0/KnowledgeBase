package org.dromara.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import cn.hutool.core.util.ObjectUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.constant.CacheConstants;
import org.dromara.common.core.constant.Constants;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.constant.TenantConstants;
import org.dromara.common.core.domain.dto.PostDTO;
import org.dromara.common.core.domain.dto.RoleDTO;
import org.dromara.common.core.domain.model.LoginUser;
import org.dromara.common.core.enums.LoginType;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.exception.user.UserException;
import org.dromara.common.core.utils.MessageUtils;
import org.dromara.common.core.utils.ServletUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.core.utils.SpringUtils;
import org.dromara.common.log.event.LogininforEvent;
import org.dromara.common.mybatis.helper.DataPermissionHelper;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.system.domain.SysUser;
import org.dromara.system.domain.bo.SysUserBo;
import org.dromara.system.domain.vo.SysTenantVo;
import org.dromara.system.domain.vo.SysUserVo;
import org.dromara.system.mapper.SysUserMapper;
import org.dromara.system.service.ISysPermissionService;
import org.dromara.system.service.ISysRoleService;
import org.dromara.system.service.ISysTenantService;
import org.dromara.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;
import java.util.function.Supplier;

@RequiredArgsConstructor
@Slf4j
@Service
public class AuthService {

    @Value("${user.password.maxRetryCount:5}")
    private Integer maxRetryCount;

    @Value("${user.password.lockTime:10}")
    private Integer lockTime;

    private final ISysTenantService tenantService;
    private final ISysPermissionService permissionService;
    private final ISysRoleService roleService;
    private final SysUserMapper userMapper;
    private final ISysUserService userService;

    /**
     * 邮箱登录
     *
     * @param email    邮箱
     * @param password 密码
     * @param remember 是否记住我
     * @return JWT Token
     */
    public String emailLogin(String email, String password, boolean remember) {
        // 1. 参数校验
        if (StringUtils.isBlank(email)) {
            throw new ServiceException("用户名/邮箱不能为空");
        }
        if (StringUtils.isBlank(password)) {
            throw new ServiceException("密码不能为空");
        }

        // 2. 根据邮箱或用户名查询用户
        SysUser user = userService.selectUserByEmail(email);
        if (ObjectUtil.isNull(user)) {
            user = userService.selectSysUserByUserName(email);
        }
        if (ObjectUtil.isNull(user)) {
            recordLogininfor(TenantConstants.DEFAULT_TENANT_ID, email, Constants.LOGIN_FAIL, "用户不存在");
            throw new ServiceException("用户不存在");
        }

        String username = user.getUserName();

        // 3. 校验用户状态
        if (SystemConstants.DISABLE.equals(user.getStatus())) {
            recordLogininfor(TenantConstants.DEFAULT_TENANT_ID, username, Constants.LOGIN_FAIL, "账号已被禁用");
            throw new ServiceException("账号已被禁用，请联系管理员");
        }

        // 4. 密码错误次数校验（使用 bcrypt 校验）
        SysUser finalUser = user;
        checkLogin(LoginType.PASSWORD, TenantConstants.DEFAULT_TENANT_ID, username, () -> {
            return !BCrypt.checkpw(password, finalUser.getPassword());
        });

        // 5. 登录成功，清除错误次数
        RedisUtils.deleteObject(CacheConstants.PWD_ERR_CNT_KEY + username);

        // 6. 更新登录信息
        recordLoginInfo(user.getUserId(), ServletUtils.getClientIP());

        // 7. 生成 Token
        if (remember) {
            // 记住我 - 7天
            StpUtil.login(user.getUserId(), 7 * 24 * 60 * 60);
        } else {
            // 默认 - 2小时
            StpUtil.login(user.getUserId(), 2 * 60 * 60);
        }

        String token = StpUtil.getTokenValue();
        recordLogininfor(TenantConstants.DEFAULT_TENANT_ID, username, Constants.LOGIN_SUCCESS, "登录成功");
        return token;
    }

    /**
     * 退出登录
     */
    public void logout() {
        try {
            LoginUser loginUser = LoginHelper.getLoginUser();
            if (ObjectUtil.isNull(loginUser)) {
                return;
            }
            recordLogininfor(loginUser.getTenantId(), loginUser.getUsername(),
                Constants.LOGOUT, MessageUtils.message("user.logout.success"));
        } catch (Exception ignored) {
        } finally {
            try {
                StpUtil.logout();
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 用户注册
     */
    public void register(SysUserBo userBo) {
        // 校验邮箱是否已存在
        SysUser existUser = userService.selectUserByEmail(userBo.getEmail());
        if (existUser != null) {
            throw new ServiceException("该邮箱已被注册");
        }
        // 校验用户名是否已存在
        if (!userService.checkUserNameUnique(userBo)) {
            throw new ServiceException("该用户名已被注册");
        }
        // 密码加密（使用 bcrypt）
        userBo.setPassword(BCrypt.hashpw(userBo.getPassword()));
        userBo.setUserType("00");  // "00" 表示系统用户
        userBo.setStatus(SystemConstants.NORMAL);
        boolean result = userService.registerUser(userBo, "0");
        if (!result) {
            throw new ServiceException("注册失败，请稍后重试");
        }
    }

    // ==================== 私有方法 ====================

    private void checkLogin(LoginType loginType, String tenantId, String username, Supplier<Boolean> supplier) {
        String errorKey = CacheConstants.PWD_ERR_CNT_KEY + username;
        String loginFail = Constants.LOGIN_FAIL;

        int errorNumber = ObjectUtil.defaultIfNull(RedisUtils.getCacheObject(errorKey), 0);
        if (errorNumber >= maxRetryCount) {
            recordLogininfor(tenantId, username, loginFail,
                MessageUtils.message(loginType.getRetryLimitExceed(), maxRetryCount, lockTime));
            throw new UserException(loginType.getRetryLimitExceed(), maxRetryCount, lockTime);
        }

        if (supplier.get()) {
            errorNumber++;
            RedisUtils.setCacheObject(errorKey, errorNumber, Duration.ofMinutes(lockTime));
            if (errorNumber >= maxRetryCount) {
                recordLogininfor(tenantId, username, loginFail,
                    MessageUtils.message(loginType.getRetryLimitExceed(), maxRetryCount, lockTime));
                throw new UserException(loginType.getRetryLimitExceed(), maxRetryCount, lockTime);
            } else {
                recordLogininfor(tenantId, username, loginFail,
                    MessageUtils.message(loginType.getRetryLimitCount(), errorNumber));
                throw new UserException(loginType.getRetryLimitCount(), errorNumber);
            }
        }
        RedisUtils.deleteObject(errorKey);
    }

    private void recordLogininfor(String tenantId, String username, String status, String message) {
        LogininforEvent logininforEvent = new LogininforEvent();
        logininforEvent.setTenantId(tenantId);
        logininforEvent.setUsername(username);
        logininforEvent.setStatus(status);
        logininforEvent.setMessage(message);
        logininforEvent.setRequest(ServletUtils.getRequest());
        SpringUtils.context().publishEvent(logininforEvent);
    }

    private void recordLoginInfo(Long userId, String ip) {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(userId);
        sysUser.setLoginIp(ip);
        sysUser.setLoginDate(new Date());
        sysUser.setUpdateBy(userId);  // userId 本身就是 Long 类型，直接传
        DataPermissionHelper.ignore(() -> userMapper.updateById(sysUser));
    }
}
