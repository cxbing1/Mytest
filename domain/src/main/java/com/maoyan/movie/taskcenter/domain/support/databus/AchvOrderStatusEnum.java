package com.maoyan.movie.taskcenter.domain.support.databus;

/**
 * Created by lushun on 15/9/9.
 */
public enum AchvOrderStatusEnum {

    UNTREATED(0), TREATED(1), DONE(5);

    AchvOrderStatusEnum(int code) {
        this.code = code;
    }

    public int code;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }
}
