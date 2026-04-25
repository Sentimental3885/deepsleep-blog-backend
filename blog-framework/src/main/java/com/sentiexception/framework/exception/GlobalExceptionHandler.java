package com.sentiexception.framework.exception;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public <T> ResponseEntity<Result<T>> handleBizException(BizException be) {
        log.warn("业务异常 | 业务码：{} | 信息：{}", be.getBizCode().getCode(), be.getBizCode().getMsg());
        return ResponseEntity
                .status(be.getBizCode().getHttpStatus())
                .body(
                        Result.error(be.getBizCode(), be.getMessage())
                );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public <T> ResponseEntity<Result<T>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException he,
            HttpServletRequest request
    ) {
        log.warn(
                "请求体不可解析 | 信息：{} | 路径：{} {}",
                he.getMessage(),
                request.getMethod(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(BizCode.BAD_REQUEST.getHttpStatus())
                .body(
                        Result.error(BizCode.BAD_REQUEST, "请求格式错误或不可解析")
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public <T> ResponseEntity<Result<T>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        FieldError e = ex.getBindingResult().getFieldErrors().getFirst();
        String msg = e.getField() + ": " + e.getDefaultMessage();

        log.warn(
                "请求体字段不合规范 | 信息：{} | 路径：{} {}",
                msg,
                request.getMethod(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(BizCode.BAD_REQUEST.getHttpStatus())
                .body(
                        Result.error(BizCode.BAD_REQUEST, "请求格式错误或不可解析")
                );
    }

    @ExceptionHandler(Exception.class)
    public <T> ResponseEntity<Result<T>> handleException(
            Exception e,
            HttpServletRequest request
    ) {

        log.error(
                "服务器异常 | 路径：{} {} | queryString：{}",
                request.getMethod(),
                request.getRequestURI(),
                request.getQueryString(),
                e
        );

        return ResponseEntity
                .status(BizCode.INTERNAL_SERVER_ERROR.getHttpStatus())
                .body(
                        Result.error(BizCode.INTERNAL_SERVER_ERROR)
                );
    }

}
