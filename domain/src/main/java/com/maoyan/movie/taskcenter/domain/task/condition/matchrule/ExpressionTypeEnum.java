package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

/**
 * @Author wuwenliang
 * @Date 2020/9/17 下午3:54
 * @Email wuwenliang02@maoyan.com
 */
public enum ExpressionTypeEnum {
    // 等于
    EQUAL(1, "等于"),
    // 大于
    GREATER_THAN(2, "大于"),
    // 小于
    LESS_THAN(3, "小于"),
    // 大于等于
    GREATER_THAN_OR_EQUAL(4, "大于等于"),
    // 小于等于
    LESS_THAN_OR_EQUAL(5, "小于等于"),
    // 模糊匹配
    CONTAINS(6, "模糊匹配"),
    // 包含
    IN(7, "包含"),
    // 非模糊匹配
    NOT_CONTAINS(8, "非模糊匹配"),
    // 不包含
    NOT_IN(9, "不包含");

    ExpressionTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 运算规则类型
     */
    private int code;
    /**
     * 名称
     */
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
