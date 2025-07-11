package top.tresman.cxxcommon.contract;

public interface AuthContract {
    String getLoginKey(String token);

    Boolean isMultiRole();

    Integer getReferTableType();
}
