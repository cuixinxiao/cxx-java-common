package top.tresman.cxxcommon.exception;


import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ResponseBody;
import top.tresman.cxxcommon.entity.Result;
import top.tresman.cxxcommon.entity.constants.ErrorCode;

import java.util.List;
import java.util.Objects;

/**
 * @author cxx
 * @desc 统一异常处理
 */
@Slf4j
@ControllerAdvice
public class ExceptionHandler {

    /**
     * 捕获@Valid抛出的异常 即 参数错误
     *
     * @param e 错误类型
     * @return 返回值
     */
    @org.springframework.web.bind.annotation.ExceptionHandler({BindException.class})
    @ResponseBody
    public Result<Void> handleBindException(BindException e) {
        log.error("[ @Valid异常捕获 ] " + e.getMessage());
        if (Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage() != null && e.getBindingResult().getFieldError().getDefaultMessage().length() > 100) {
            return Result.error(ErrorCode.BAD_ARGS, "参数错误");
        } else {
            return Result.error(ErrorCode.BAD_ARGS, e.getBindingResult().getFieldError().getDefaultMessage());
        }
    }

    /**
     * 捕获@Valid抛出的异常 即 参数错误
     *
     * @param e 错误类型
     * @return 返回值
     */
    @org.springframework.web.bind.annotation.ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    public Result<Void> handleValidationBodyException(MethodArgumentNotValidException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();

        FieldError error = fieldErrors.get(0);
        for (FieldError err : fieldErrors) {
            log.warn("异常实体：{},异常字段: {},异常值: {},异常信息: {}", err.getObjectName(), err.getField(),
                    err.getRejectedValue(), err.getDefaultMessage());
        }

        return Result.error(ErrorCode.BAD_ARGS, error.getDefaultMessage());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value = Exception.class)
    @ResponseBody
    public Result<Void> handler(Exception e) {
        e.printStackTrace();
        log.error(e.getMessage());
        if (e instanceof ApiException apiException) {
            return Result.error(apiException.getCode(), apiException.getMessage());
        } else {
            return Result.error(ErrorCode.SYS_ERR, "服务器开小差了~ 请稍后重试~ ");
        }
    }
}
