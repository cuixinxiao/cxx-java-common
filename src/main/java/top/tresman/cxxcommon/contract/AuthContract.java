package top.tresman.cxxcommon.contract;

import top.tresman.cxxcommon.entity.LoginUserDTO;

public interface AuthContract {
    String getLoginKey(String token);

    String getTokenSetKey();

    Boolean isMultiRole();

    String getTokenPrefix();

    LoginUserDTO.UserInfo convertToUserInfo();// 获取token前缀，用于区分应查哪个前缀的用户缓存，不同前缀对应不同用户表
}
