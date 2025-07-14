package top.tresman.cxxcommon.entity.constants;

public class ErrorCode {
    /**
     * 没有问题
     */
    public static final String OK = "200";

    /**
     * 参数不合法
     */
    public static final String BAD_ARGS = "10001";

    /**
     * 权限不足
     */
    public static final String PERMISSION_DENIED = "10002";

    /**
     * 请求频繁
     */
    public static final String REQ_FREQUENT = "10003";

    /**
     * 短信验证码发送失败
     */
    public static final String CODE_SEND_FAIL = "10004";

    /**
     * 数据没有找到
     */
    public static final String DATA_NOT_FOUND = "20001";

    /**
     * 数据插入失败
     */
    public static final String DATA_INS_ERR = "20002";

    /**
     * 数据更新失败
     */
    public static final String DATA_UPD_ERR = "20003";

    /**
     * 数据删除失败
     */
    public static final String DATA_DEL_ERR = "20004";

    /**
     * 数据导出失败
     */
    public static final String DATA_EXPORT_ERR = "20005";

    /**
     * 异步任务失败
     */
    public static final String SYNC_TASK_FAIL = "30001";

    /**
     * 无效 token
     */
    public static final String INVALID_TOKEN = "40001";

    /**
     * 系统维护中
     */
    public static final String MAINTAIN = "50000";
    public static final String SYS_ERR = "50001";

    /**
     * 第三方接口错误
     */
    public static final String API_ERR = "90000";
}
