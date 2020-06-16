package com.maoyan.movie.taskcenter.provider.utils.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidTokenException extends BizException {
    private static final long serialVersionUID = 1045585429421430400L;

    public InvalidTokenException() {
        super(HttpStatus.UNAUTHORIZED.value(), "您的登录信息已经失效，请重新登录。");
    }
}
