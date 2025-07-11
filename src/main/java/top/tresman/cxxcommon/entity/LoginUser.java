package top.tresman.cxxcommon.entity;

import lombok.Data;
import top.tresman.cxxcommon.contract.AuthContract;

@Data
public class LoginUser {
    private String token;
    private AuthContract user;
}
