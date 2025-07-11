package top.tresman.cxxcommon.contract;

public interface AuthPwdContract extends AuthContract {
    void setPwd(String md5);

    String genPwd(String md5);

    Boolean chkPwd(String md5);
}
