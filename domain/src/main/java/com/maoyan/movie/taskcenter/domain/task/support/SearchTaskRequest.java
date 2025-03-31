package com.maoyan.movie.taskcenter.domain.task.support;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 搜索任务的请求参数
 *
 * 注意：
 * 1、在使用该搜索条件前，要确认性能问题，如果QPS较高，需确保对应mysql表存在优化了的索引
 * 2、必须传入至少任一参数，因为性能问题，现在不支持无任务条件的搜索，查询实例必须满足isValid，否则不查询
 */
@Data
public class SearchTaskRequest {

    private List<Integer> taskIdList;             // 任务ID列表
    private List<String> taskGidList;             // 任务唯一ID列表
    private String name;                // 任务名称
    private String titleOrSubTitle;     // 标题或副标题
    private Integer onlineStatus;       // 上线状态
    private Integer tagId;              // 标签ID
    private String tagKey;              // 标签key
    private Integer srcId;              // 来源ID
    private Integer srcType;            // 来源类型

    private Date createTimeAfterEqual;  // 任务创建时间，大于等于该时间
    private Date createTimeBefore;      // 任务创建时间，小于该时间
    private Date startTimeAfterEqual;   // 任务开始时间，大于等于该时间
    private Date startTimeBefore;       // 任务开始时间，小于该时间
    private Date endTimeAfterEqual;     // 任务结束时间，大于等于该时间
    private Date endTimeBefore;         // 任务结束时间，小于该时间
    private String adminMis;            // 管理员mis
    private String creatorMis;          // 创建人mis
    private String updaterMis;          // 最后更新人mis
    private String mineMis;             // 我的mis
    private Integer offset;
    private Integer limit;

    // 检查搜索条件是否合法
    public boolean isValid() {
        return isValidBasic() || isValidTag() || isAll();
    }

    // 检查搜索条件是否合法：任务基本信息
    public boolean isAll() {
        return taskIdList == null &&
                taskGidList == null &&
                name == null &&
                titleOrSubTitle == null &&
                onlineStatus == null &&
                tagId == null &&
                tagKey == null &&
                srcType == null &&
                srcId == null &&
                createTimeAfterEqual == null &&
                createTimeBefore == null &&
                startTimeAfterEqual == null &&
                startTimeBefore == null &&
                endTimeAfterEqual == null &&
                endTimeBefore == null &&
                adminMis == null &&
                creatorMis == null &&
                updaterMis == null &&
                mineMis == null;
    }
    
    // 检查搜索条件是否合法：任务基本信息
    public boolean isValidBasic() {
        return taskIdList != null ||
                taskGidList != null ||
                name != null ||
                titleOrSubTitle != null ||
                onlineStatus != null ||
                srcType != null ||
                srcId != null ||
                createTimeAfterEqual != null ||
                createTimeBefore != null ||
                startTimeAfterEqual != null ||
                startTimeBefore != null ||
                endTimeAfterEqual != null ||
                endTimeBefore != null ||
                adminMis != null ||
                creatorMis != null ||
                updaterMis != null ||
                mineMis != null;
    }

    // 检查搜索条件是否合法：标签
    public boolean isValidTag() {
        return tagId != null;
    }
}
