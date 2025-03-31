package com.maoyan.movie.taskcenter.domain.support.enums;

/**
 * abtest实验是否命中枚举
 **/
public enum AbtestHitEnum {

    /**
     * 命中新方案
     */
    NEW(1),

    /**
     * 命中旧方案
     */
    OLD(2);

    /**
     * 枚举值
     */
    private final int value;

    AbtestHitEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
