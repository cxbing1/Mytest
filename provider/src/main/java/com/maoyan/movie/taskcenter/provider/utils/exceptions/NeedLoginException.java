package com.maoyan.movie.taskcenter.provider.utils.exceptions;

import org.springframework.http.HttpStatus;

public class NeedLoginException extends BizException {
    private static final long serialVersionUID = -5573823382112284252L;

    public NeedLoginException() {
        super(HttpStatus.FORBIDDEN.value(), "请先登录。");
    }

}
