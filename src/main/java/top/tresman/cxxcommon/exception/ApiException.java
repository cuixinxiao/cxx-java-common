package top.tresman.cxxcommon.exception;

public class ApiException extends Exception {
    private static final long serialVersionUID = 7016973589252162133L;

    private String code;

    public ApiException() {
    }

    public ApiException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
