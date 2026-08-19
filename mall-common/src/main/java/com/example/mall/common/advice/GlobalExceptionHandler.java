package com.example.mall.common.advice;

import com.example.mall.common.constant.ResultCodeEnum;
import com.example.mall.common.exception.BusinessException;
import com.example.mall.common.vo.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.nio.file.AccessDeniedException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获自定义业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<?> businessException(BusinessException e, HttpServletRequest req) {
        log.error("【{}】{}", req.getRequestURI(), e.getMessage());

        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验异常（@Valid、@NotBlank等抛出MethodArgumentNotValidException）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> validException(MethodArgumentNotValidException e) {
        String errMsg = e.getBindingResult().getFieldError().getDefaultMessage();
        log.error("参数校验异常：{}", errMsg);

        return Result.fail(ResultCodeEnum.PARAM_ERROR.getCode(), errMsg);
    }

    /**
     * 兜底：所有未捕获的未知异常
     */
    @ExceptionHandler(Exception.class)
    public Result<?> globalException(Exception e) {
        log.error("全局异常：{}", e.getMessage());
        // 开发环境可打印异常栈，生产建议日志记录
        e.printStackTrace();
        return Result.fail(ResultCodeEnum.FAIL);
    }
    // 404找不到资源
    @ExceptionHandler(NoHandlerFoundException.class)
    public Result<?> notFound(NoHandlerFoundException e){
        return Result.fail(ResultCodeEnum.NOT_FOUND);
    }
    // 权限异常（SpringSecurity）
    @ExceptionHandler(AccessDeniedException.class)
    public Result<?> accessDenied(){
        return Result.fail(ResultCodeEnum.UNAUTHORIZED);
    }
}