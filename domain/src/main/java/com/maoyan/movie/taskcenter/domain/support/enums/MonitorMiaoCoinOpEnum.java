package com.maoyan.movie.taskcenter.domain.support.enums;

/**
 * 监控喵币变化的操作枚举
 */
public enum MonitorMiaoCoinOpEnum {
    ADD("add"),
    ROLLBACK("rollback");

    private final String op;

    MonitorMiaoCoinOpEnum(String op) {
        this.op = op;
    }

    public String getOp() {
        return op;
    }
}
