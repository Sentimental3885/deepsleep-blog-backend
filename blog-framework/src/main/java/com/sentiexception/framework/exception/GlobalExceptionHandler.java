package com.sentiexception.framework.exception;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.common.result.Result;
import com.sentiexception.infrastructure.code.exception.VerificationException;
import com.sentiexception.infrastructure.file.exception.BadFileException;
import com.sentiexception.infrastructure.file.exception.FileStorageException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理请求方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public <T> ResponseEntity<Result<T>> handleHttpRequestNotSupportedException(
            HttpRequestMethodNotSupportedException he,
            HttpServletRequest request
    ) {
        log.warn(
                "错误的请求方法 | 路径：{} {} | ip：{}",
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr()
        );

        return ResponseEntity
                .status(BizCode.BAD_REQUEST.getHttpStatus())
                .body(
                        Result.error(
                                BizCode.BAD_REQUEST,
                                String.format("路径%s不支持请求方法 %s，支持的请求方法：%s",
                                        request.getRequestURI(),
                                        he.getMethod(),
                                        he.getSupportedHttpMethods()
                                )
                        )
                );
    }

    /**
     * 处理枚举类编号无效异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public <T> ResponseEntity<Result<T>> handle(
            IllegalArgumentException ie,
            HttpServletRequest request
    ) {
        log.warn(
                "无效的枚举类编号 | 信息：{} | 路径：{} {}",
                ie.getMessage(),
                request.getMethod(),
                request.getRequestURI(),
                ie
        );
        return ResponseEntity
                .status(BizCode.BAD_REQUEST.getHttpStatus())
                .body(
                        Result.error(BizCode.BAD_REQUEST, ie.getMessage())
                );
    }

    /**
     * 处理请求体 json 解析失败异常
     */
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
                        Result.error(BizCode.BAD_REQUEST, "请求体格式错误或不可解析")
                );
    }

    /**
     * 请求体字段校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public  ResponseEntity<Result<Map<String, String>>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> Objects.toString(error.getDefaultMessage(), "参数校验失败"),
                        (first, ignored) -> first,
                        LinkedHashMap::new
                ));

        log.warn(
                "请求体字段不合规范 | 信息：{} | 路径：{} {}",
                fieldErrors,
                request.getMethod(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(BizCode.BAD_REQUEST.getHttpStatus())
                .body(
                        Result.error(BizCode.BAD_REQUEST, fieldErrors, "请求体字段格式错误")
                );
    }

    /**
     * 处理验证码校验异常
     */
    @ExceptionHandler(VerificationException.class)
    public <T> ResponseEntity<Result<T>> handleVerificationException(
            VerificationException ve,
            HttpServletRequest request
    ) {
        BizCode code = switch (ve.getErrorCode()) {
            case CODE_INCORRECT -> BizCode.CODE_INCORRECT;
            case CODE_NOT_EXISTS -> BizCode.CODE_NOT_EXISTS;
            case SEND_TOO_FREQUENTLY -> BizCode.CODE_SEND_TOO_FREQUENTLY;
            case FAILED_ATTEMPTS_TOO_MUCH -> BizCode.CODE_FAILED_ATTEMPTS_TOO_MUCH;
        };

        log.warn(
                "验证码校验异常 | 信息：{} | 路径：{} {}",
                ve.getErrorCode().getMsg(),
                request.getMethod(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(code.getHttpStatus())
                .body(
                        Result.error(code)
                );
    }

    /**
     * 处理上传超限异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public <T> ResponseEntity<Result<T>> handleMaxUploadSizeExceededException(
            HttpServletRequest request
    ) {
        log.warn(
                "上传超限 | 路径：{} {}",
                request.getMethod(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(BizCode.UPLOAD_SIZE_TOO_LARGE.getHttpStatus())
                .body(
                        Result.error(BizCode.UPLOAD_SIZE_TOO_LARGE)
                );
    }

    /**
     * 处理由于文件自身问题导致的禁止上传异常
     */
    @ExceptionHandler(BadFileException.class)
    public <T> ResponseEntity<Result<T>> handleBadFileException(
            BadFileException bfe,
            HttpServletRequest request
    ) {

        BizCode code = switch (bfe.getErrorCode()) {
            case FILE_EMPTY -> BizCode.FILE_EMPTY;
            case FILE_TOO_LARGE -> BizCode.FILE_TOO_LARGE;
            case FILE_TYPE_NOT_SUPPORT -> BizCode.FILE_TYPE_NOT_SUPPORT;
        };

        log.warn(
                "文件不合法导致的禁止上传 | 路径：{} {} | 详情：{}",
                request.getMethod(),
                request.getRequestURI(),
                code.getMsg()
        );
        return ResponseEntity
                .status(code.getHttpStatus())
                .body(
                        Result.error(code)
                );
    }

    /**
     * 处理文件存储失败异常
     */
    @ExceptionHandler(FileStorageException.class)
    public <T> ResponseEntity<Result<T>> handleFileStorageException(
            FileStorageException fse,
            HttpServletRequest request
    ) {


        log.warn(
                "文件存储失败异常 | 路径：{} {} | 详情：{}",
                request.getMethod(),
                request.getRequestURI(),
                fse.getMessage()
        );
        return ResponseEntity
                .status(BizCode.FILE_UPLOAD_FAILED.getHttpStatus())
                .body(
                        Result.error(BizCode.FILE_UPLOAD_FAILED)
                );
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BizException.class)
    public <T> ResponseEntity<Result<T>> handleBizException(BizException be) {
        log.warn("业务异常 | 业务码：{} | 信息：{}", be.getBizCode().getCode(), be.getBizCode().getMsg());
        return ResponseEntity
                .status(be.getBizCode().getHttpStatus())
                .body(
                        Result.error(be.getBizCode(), be.getMessage())
                );
    }

    /**
     * 处理系统异常（500）
     */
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
