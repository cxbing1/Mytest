package com.maoyan.movie.taskcenter.domain.task.notice;

/**
 * 通知里如何携带源事件扩展参数的类型
 *
 * @Author wuwenliang
 * @Date 2021/10/26 下午2:11
 * @Email wuwenliang02@maoyan.com
 */
public enum TaskNoticeSourceExtInfoFilterTypeEnum {

    // 通知里不带任何源事件参数
    NONE(0, "无"),
    // 通知里携带所有源事件参数
    ALL(1, "全部");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskNoticeSourceExtInfoFilterTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }
}
