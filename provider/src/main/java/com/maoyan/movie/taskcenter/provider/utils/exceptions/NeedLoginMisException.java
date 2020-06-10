package com.maoyan.movie.taskcenter.provider.utils.exceptions;

import org.springframework.http.HttpStatus;

public class NeedLoginMisException extends BizException {

    private static final long serialVersionUID = 5413787947024463710L;

    public NeedLoginMisException() {
        super(HttpStatus.UNAUTHORIZED.value(), "请先登录。");
    }

}
