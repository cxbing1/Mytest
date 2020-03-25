package com.maoyan.movie.taskcenter.provider.utils.exceptions;

/**
 * @Author wuwenliang
 * @Date 2020/01/15 下午4:34
 * @Email wuwenliang02@maoyan.com
 */
public class RateException extends RuntimeException {

    private static final long serialVersionUID = 2473248028031473450L;

    private String message;

    public RateException(String message) {
        super(message);
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
