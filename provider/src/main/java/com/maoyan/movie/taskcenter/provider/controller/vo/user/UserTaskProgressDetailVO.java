package com.maoyan.movie.taskcenter.provider.controller.vo.user;

import lombok.Data;

import java.util.List;

/**
 * [管理后台端]用户进度详情
 */
@Data
public class UserTaskProgressDetailVO {

    // 进度ID；使用字符串格式，因为前端js存在long精度问题，只有53位，并非64位
    private String taskProgressId;

    // 任务信息
    private int taskId;
    private String taskName;
    private String taskGid;
    private int taskSrcType;
    private int taskSrcId;
    private String taskSrcName;

    // 进度信息
    private long userId;
    private int channelId;
    private boolean finished;
    private long createTime;
    private long finishTime;

    private List<ConditionProgressVO> conditionProgressList;
    private List<RewardDetailVO> rewardList;

    @Data
    public static class ConditionProgressVO {
        private int taskConditionId;
        private long taskConditionProgressId;
        private String conditionTitle;
        private boolean finished;
        private long finishedTime;
        private long currentValue;
        private long targetValue;
        private List<ConditionProgressRecordVO> recordList;
    }

    @Data
    public static class ConditionProgressRecordVO {
        private int bizType;
        private String bizId;
        private long count;
        private String idempotentKey;
        private long eventTime;
        private long created;
    }

    @Data
    public static class RewardDetailVO {
        private String title;
        private long deliverTime;
        private int type; // 优惠券、喵币
        private String detailDesc; // 详情内容，按类型不同
    }
}
