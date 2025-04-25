package com.maoyan.movie.taskcenter.provider.controller.advice;

import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Created by zhenghao on 2018/7/23.
 */
@ControllerAdvice(
        annotations = {RestController.class},
        basePackages = {
                "com.maoyan.movie.taskcenter.provider.controller.admin",
                "com.maoyan.movie.taskcenter.provider.controller.adapter",
                "com.maoyan.movie.taskcenter.provider.controller.api"
        }
)
public class ExceptionHandlerAdvice {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExceptionHandlerAdvice.class);

    @Value("${response_error_isPrintStackTrace}")
    private boolean isPrintStackTrace;

    @ExceptionHandler(value = {BizException.class})
    @ResponseBody
    public ApiResponse bizExceptionHandler(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        String url = request.getRequestURL().toString();
        BizException exception = (BizException) ex;
        LOGGER.warn("biz exception, url: {}", url, ex);
        return ApiResponse.buildFailure(exception.getCode(), exception.getMessage());
    }

    @ExceptionHandler(value = {MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    @ResponseBody
    public ApiResponse springExceptionHandler(Exception ex, HttpServletRequest request) {
        String url = request.getRequestURL().toString();
        LOGGER.warn("spring exception, url: {}", url, ex);
        return ApiResponse.buildFailure(HttpStatus.FORBIDDEN.value(), "无法访问" + url);
    }

    @ExceptionHandler(value = {IllegalArgumentException.class, HttpMessageNotReadableException.class})
    @ResponseBody
    public ApiResponse illegalArgumentExceptionHandler(Exception ex, HttpServletRequest request) {
        String url = request.getRequestURL().toString();
        LOGGER.warn("illegalArgumentExceptionHandler, url: {}", url, ex);
        return ApiResponse.buildFailure(HttpStatus.FORBIDDEN.value(), ex.getMessage());
    }

    @ExceptionHandler
    @ResponseBody
    public ApiResponse defaultExceptionHandler(Throwable ex, HttpServletRequest request) {
        String url = request.getRequestURL().toString();
        LOGGER.error(url, ex.getMessage(), ex);
        String message = isPrintStackTrace ? ex.getMessage() : "服务器内部错误";
        return ApiResponse.buildFailure(HttpStatus.INTERNAL_SERVER_ERROR.value(), request.getRequestURI() + " failed, error: " + message);
    }
}
