package com.maoyan.movie.taskcenter.domain.support.web;

import com.maoyan.movie.taskcenter.domain.support.enums.ErrorCodeEnum;

import java.io.Serializable;

/**
 * @Author wuwenliang
 * @Date 2019/7/17 下午8:07
 * @Email wuwenliang02@maoyan.com
 */
public class ApiResponse<T> implements Serializable {
    private static final long serialVersionUID = 7448012016878001625L;
    private boolean success;
    private T data;
    private Error error;
    private Paging paging;

    public ApiResponse() {
    }

    public static <T> ApiResponse<T> buildSuccess(T data, Paging paging) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setData(data);
        response.setPaging(paging);
        response.setSuccess(true);
        return response;
    }

    public static <T> ApiResponse<T> buildSuccess(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setData(data);
        response.setSuccess(true);
        return response;
    }

    public static <T> ApiResponse<T> buildSuccess() {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        return response;
    }

    public static <T> ApiResponse<T> buildFailure() {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        return response;
    }

    public static <T> ApiResponse<T> buildFailure(String message) {
        return buildFailure(message, (T) null);
    }

    public static <T> ApiResponse<T> buildFailure(Error error) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setError(error);
        return response;
    }

    public static <T> ApiResponse<T> buildFailure(String message, T data) {
        return buildFailure(ErrorCodeEnum.SYSTEM_FAIL.getCode(), message, data);
    }

    public static <T> ApiResponse<T> buildFailure(int code, String message, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setError(new Error(code, message));
        response.setData(data);
        return response;
    }

    public static <T> ApiResponse<T> buildFailure(int code, String message) {
        return buildFailure(code, message, null);
    }

    public static <T> ApiResponse<T>  buildSystemFailure() {
        return buildFailure(ErrorCodeEnum.SYSTEM_FAIL.getCode(), "系统错误", null);
    }

    public static <T> ApiResponse<T>  buildInvalidParamFailure() {
        return buildFailure(ErrorCodeEnum.INVALID_PARAM.getCode(), "参数错误", null);
    }

    public static <T> ApiResponse<T>  buildInvalidParamFailure(String message) {
        return buildFailure(ErrorCodeEnum.INVALID_PARAM.getCode(), message, null);
    }

    public static <T> ApiResponse<T>  buildInvalidUserFailure() {
        return buildFailure(ErrorCodeEnum.INVALID_USER.getCode(), "无效的用户", null);
    }

    public boolean isSuccess() {
        return this.success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public T getData() {
        return this.data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Error getError() {
        return this.error;
    }

    public void setError(Error error) {
        this.error = error;
    }

    public Paging getPaging() {
        return this.paging;
    }

    public void setPaging(Paging paging) {
        this.paging = paging;
    }
}
