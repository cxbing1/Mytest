package com.maoyan.movie.taskcenter.domain.task.notice;

/**
 * 通知里如何携带源事件扩展参数的类型
 *
 * @Author wuwenliang
 * @Date 2021/10/26 下午2:11
 * @Email wuwenliang02@maoyan.com
 */
public enum TaskNoticeCarryingSourceExtInfoTypeEnum {

    // 通知里不带任何源事件参数
    CARRYING_NONE_SOURCE_EXT_INFO(0, "不带任何源事件参数", (taskNotice, sourceExtInfo) -> null),
    // 通知里携带所有源事件参数
    CARRYING_ALL_SOURCE_EXT_INFO(1, "携带所有源事件参数", (taskNotice, sourceExtInfo) -> sourceExtInfo);

    private int code;
    private String name;
    private FilterSourceExtInfoStrategy filterStrategy;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public FilterSourceExtInfoStrategy getFilterStrategy() {
        return filterStrategy;
    }

    TaskNoticeCarryingSourceExtInfoTypeEnum(int code, String name, FilterSourceExtInfoStrategy filterStrategy) {
        this.code = code;
        this.name = name;
        this.filterStrategy = filterStrategy;
    }
}
