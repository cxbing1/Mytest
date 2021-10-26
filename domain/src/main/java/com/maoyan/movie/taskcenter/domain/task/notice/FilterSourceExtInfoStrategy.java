package com.maoyan.movie.taskcenter.domain.task.notice;

import java.util.Map;

/**
 * 筛选源事件扩展参数的策略
 *
 * 后续有自定义的筛选策略可实现此接口，TaskNoticeCarryingSourceExtInfoTypeEnum可以依赖具体策略
 *
 * @Author wuwenliang
 * @Date 2021/10/26 下午2:32
 * @Email wuwenliang02@maoyan.com
 */
public interface FilterSourceExtInfoStrategy {

    /**
     * 筛选出需要的扩展参数
     *
     * @param taskNotice 任务通知配置
     * @param sourceExtInfo 源事件的扩展参数
     * @return
     */
    Map<String, String> filter(TaskNotice taskNotice, Map<String, String> sourceExtInfo);
}
