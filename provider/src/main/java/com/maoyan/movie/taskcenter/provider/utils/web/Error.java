package com.maoyan.movie.taskcenter.provider.utils.web;

/**
 * @Author wuwenliang
 * @Date 2019/7/17 下午8:10
 * @Email wuwenliang02@maoyan.com
 */
public class Error {

    private int code;
    private String message;

    public Error(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public Error() {
    }

    public int getCode() {
        return this.code;
    }

    public String getMessage() {
        return this.message;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "Error(code=" + this.getCode() + ", message=" + this.getMessage() + ")";
    }

}
