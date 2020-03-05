package com.maoyan.movie.taskcenter.domain.support.web;

import com.maoyan.movie.taskcenter.domain.support.enums.ErrorCodeEnum;

/**
 * @Author wuwenliang
 * @Date 2019/8/20 下午2:34
 * @Email wuwenliang02@maoyan.com
 */
public class BizException extends RuntimeException {
    private Integer code = 0;
    private String message;

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BizException(ErrorCodeEnum codeEnum) {
        super(codeEnum.getName());
        this.code = codeEnum.getCode();
        this.message = codeEnum.getName();
    }

    public BizException(String message) {
        super(message);
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
