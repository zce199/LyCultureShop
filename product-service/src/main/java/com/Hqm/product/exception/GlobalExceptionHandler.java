package com.Hqm.product.exception;

import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.common.result.Result;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author: Hqm
 * @date: 2026/2/5
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常（可预期）
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.fail(e.getErrorCode().code(), e.getMessage());
    }

    /**
     * 参数校验异常（@Valid）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult()
                .getFieldError()
                .getDefaultMessage();
        return Result.fail(StatusCode.PARAM_ERROR.code(), message);
    }

    /**
     * 兜底异常（不可预期）
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        e.printStackTrace();
        return Result.fail(StatusCode.SYSTEM_ERROR);
    }
}
