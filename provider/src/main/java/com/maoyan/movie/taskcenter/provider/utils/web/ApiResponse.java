package com.maoyan.movie.taskcenter.provider.utils.web;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;

import java.util.HashMap;
import java.util.Map;

public class ApiResponse {

    private boolean success;
    private Object data;
    private Error error;
    private Paging paging;

    public ApiResponse() {
    }

    public static ApiResponse buildSuccess(Object data, Paging paging) {
        ApiResponse response = new ApiResponse();
        response.setData(data);
        response.setPaging(paging);
        response.setSuccess(true);
        return response;
    }

    public static ApiResponse buildSuccess(Object data) {
        ApiResponse response = new ApiResponse();
        response.setData(data);
        response.setSuccess(true);
        return response;
    }

    public static ApiResponse buildSuccessData(Object... objects) {
        Preconditions.checkArgument(objects.length % 2 == 0);
        ImmutableMap.Builder<String, Object> builder = ImmutableMap.builder();
        for (int i = 0; i < objects.length - 1; i = i + 2) {
            builder.put((String) objects[i], objects[i + 1]);
        }

        ApiResponse response = new ApiResponse();
        response.setData(builder.build());
        response.setSuccess(true);
        return response;
    }

    public static ApiResponse buildSuccess() {
        ApiResponse response = new ApiResponse();
        response.setSuccess(true);
        return response;
    }

    public static ApiResponse buildFailure() {
        ApiResponse response = new ApiResponse();
        response.setSuccess(false);
        return response;
    }

    public static ApiResponse buildFailure(String message) {
        return buildFailure(message, null);
    }

    public static  ApiResponse buildFailure(Error error) {
        ApiResponse response = new ApiResponse();
        response.setSuccess(false);
        response.setError(error);
        return response;
    }

    public static  ApiResponse buildFailure(String message, Object data) {
        return buildFailure(400, message, data);
    }

    public static  ApiResponse buildFailure(int code, String message, Object data) {
        ApiResponse response = new ApiResponse();
        response.setSuccess(false);
        response.setError(new Error(code, message));
        response.setData(data);
        return response;
    }

    public static  ApiResponse buildFailure(int code, String message) {
        return buildFailure(code, message, null);
    }

    public boolean isSuccess() {
        return this.success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Object getData() {
        return this.data;
    }

    public void setData(Object data) {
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
