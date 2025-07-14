package top.tresman.cxxcommon.interceptor;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import top.tresman.cxxcommon.entity.LoginUserDTO;
import top.tresman.cxxcommon.entity.constants.BaseRedisConstant;
import top.tresman.cxxcommon.entity.constants.ErrorCode;
import top.tresman.cxxcommon.exception.ApiException;
import top.tresman.cxxcommon.utils.AuthUtils;
import top.tresman.cxxcommon.utils.RedisUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * @author hexiang
 * @desc
 */
@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Value("${no-login-routes}")
    private String noLoginRoutes;

    @Resource
    private RedisUtils redisUtils;
    @Value("${login-expire-sec}")
    private Long loginExpireSec;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        RequestMapping requestMappingAnno = handlerMethod.getMethodAnnotation(RequestMapping.class);
        if (requestMappingAnno == null) {
            throw new ApiException("当前访问接口没有路由名，请给RequestMapping注解添加路由名(name属性)");
        }

        Set<String> excludeRouteNameSet = new HashSet<>();
        if (StringUtils.isNotBlank(noLoginRoutes)) {
            excludeRouteNameSet = Arrays.stream(noLoginRoutes.split(",")).map(String::trim).collect(Collectors.toSet());
        }

        String routeName = requestMappingAnno.name();

        if (excludeRouteNameSet.contains(routeName)) {
            return true;
        }

        log.info("请求路由名为:{}", routeName);
        //验证token信息是否存在
        String token = request.getHeader("token");
        if (StringUtils.isEmpty(token)) {
            token = request.getParameter("token");
            if (StringUtils.isEmpty(token)) {
                throw new ApiException("token不能为空");
            }
        }

        String[] split = token.split(":");
        if (split.length < 2) {
            throw new ApiException("token格式错误");
        }

        String prefix = split[0];

        token = Arrays.stream(split).skip(1).collect(Collectors.joining(":"));

        String loginKey = BaseRedisConstant.getLoginKey(prefix, token);
        LoginUserDTO.UserInfo userInfo = redisUtils.get(loginKey, LoginUserDTO.UserInfo.class);
        if (userInfo == null) {
            response.setStatus(401);
            throw new ApiException(ErrorCode.INVALID_TOKEN, "用户信息登陆信息失效，请重新登陆");
        }

        LoginUserDTO loginUser = new LoginUserDTO();
        loginUser.setToken(token);
        loginUser.setTokenPrefix(prefix);
        loginUser.setUser(userInfo);
        AuthUtils.setLoginUser(loginUser);

        long ttl = redisUtils.getExpire(loginKey);
        if (ttl <= 600) {
            redisUtils.expire(loginKey, loginExpireSec);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object arg2, Exception arg3)
            throws Exception {

    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object arg2, ModelAndView arg3) throws Exception {

    }
}
