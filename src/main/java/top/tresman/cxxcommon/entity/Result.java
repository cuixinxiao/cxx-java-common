package top.tresman.cxxcommon.entity;

import top.tresman.cxxcommon.entity.constants.ErrorCode;

public class Result<T> {

    private String code;

    private String message;

    private T data;

    public Result(String code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Result() {
    }

    public Result(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static Result<Void> success() {
        return new Result<>(ErrorCode.OK, "success");
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(ErrorCode.OK, "success", data);
    }

    public static <T> Result<T> error(String code, String message) {
        return new Result<>(code, message);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
