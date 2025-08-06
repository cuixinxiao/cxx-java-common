package top.tresman.cxxcommon.utils;

import jakarta.annotation.Resource;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;
import top.tresman.cxxcommon.config.AuthConfig;
import top.tresman.cxxcommon.contract.AuthContract;
import top.tresman.cxxcommon.contract.AuthPwdContract;
import top.tresman.cxxcommon.entity.LoginUserDTO;
import top.tresman.cxxcommon.entity.constants.BaseRedisConstant;
import top.tresman.cxxcommon.exception.ApiException;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Component
public class AuthUtils implements Serializable {

    @Serial
    private static final long serialVersionUID = -5274661257242673715L;

    @Getter
    @Setter
    private static LoginUserDTO loginUser;

    @Resource
    private AuthConfig authConfig;

    @Resource
    private RedisUtils redisUtils;

    public LoginUserDTO loginByPwd(AuthPwdContract authPwdContract, String md5) {
        if (authPwdContract == null) {
            throw new ApiException("账号或密码错误");
        }

        if (!authPwdContract.chkPwd(md5)) {
            throw new ApiException("账号或密码错误");
        }

        String token = UUID.randomUUID().toString();

        loginUser = new LoginUserDTO();
        loginUser.setToken(token);

        LoginUserDTO.UserInfo userInfo = authPwdContract.convertToUserInfo();
        loginUser.setUser(userInfo);

        cacheUser(loginUser, authPwdContract);

        token = authPwdContract.getTokenPrefix() + ":" + token;
        loginUser.setTokenPrefix(authPwdContract.getTokenPrefix());
        loginUser.setToken(token);

        return loginUser;
    }

    private void cacheUser(LoginUserDTO loginUser, AuthContract authContract) {
        String token = loginUser.getToken();
        String tokenPrefix = authContract.getTokenPrefix();
        LoginUserDTO.UserInfo user = loginUser.getUser();
        String loginKey = BaseRedisConstant.getLoginKey(tokenPrefix, token);
        String tokenSetKey = BaseRedisConstant.getUserTokenSetKey(tokenPrefix, user.getId());

        if (authContract.isMultiRole()) {
            // todo 后续处理多角色
//            handleRole(user);
        }

        Long seconds = authConfig.getLoginExpireSec();
        redisUtils.set(loginKey, user, seconds);
        redisUtils.sAdd(tokenSetKey, token);
        redisUtils.expire(tokenSetKey, seconds);
    }

    public void logout() {
        String token = loginUser.getToken();
        String tokenPrefix = loginUser.getTokenPrefix();
        LoginUserDTO.UserInfo user = loginUser.getUser();
        String loginKey = BaseRedisConstant.getLoginKey(tokenPrefix, token);
        String tokenSetKey = BaseRedisConstant.getUserTokenSetKey(tokenPrefix, user.getId());

        redisUtils.sRem(tokenSetKey, token);
        redisUtils.delete(loginKey);

        loginUser = null;
    }
}
