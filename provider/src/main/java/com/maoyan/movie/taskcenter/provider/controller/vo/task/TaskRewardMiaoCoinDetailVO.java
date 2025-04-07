package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.dianping.lion.client.util.CollectionUtils;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardMiaoCoinDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardMiaoCoinTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 任务奖励-优惠券
 */
@Data
@NoArgsConstructor
public class TaskRewardMiaoCoinDetailVO {
    private int miaoCoinType; // 喵币项目类型，发放喵币接口的类型值
    private String miaoCoinTitle; // 喵币项目标题

    private int numType; // 喵币数类型，TaskRewardMiaoCoinTypeEnum
    private int num; // 喵币数
    private String numParamName; // 事件参数名

    private int limit; // 单次上限
    private int limitDaily; // 每日上限
    private String limitDailyTypes; // 每日上限的喵币类型，喵币接口定义

    public TaskRewardMiaoCoinDetailVO(TaskRewardMiaoCoinDetail miaoCoinDetail,
                                      boolean isClone) {
        this.miaoCoinType = miaoCoinDetail.getMiaoCoinType();
        this.miaoCoinTitle = miaoCoinDetail.getMiaoCoinTitle();
        this.numType = miaoCoinDetail.getNumType().getCode();
        this.num = miaoCoinDetail.getNum();
        this.numParamName = miaoCoinDetail.getNumParamName();
        this.limit = miaoCoinDetail.getLimit();
        this.limitDaily = miaoCoinDetail.getLimitDaily();
        if (CollectionUtils.isNotEmpty(miaoCoinDetail.getLimitDailyTypes())) {
            this.limitDailyTypes = StringUtils.join(miaoCoinDetail.getLimitDailyTypes(), ",");
        }
    }


    public TaskRewardMiaoCoinDetail toTaskReward() {
        TaskRewardMiaoCoinDetail miaoCoinDetail = new TaskRewardMiaoCoinDetail();
        // numParamName是不支持参数的，必须直接选择事件中的配置的参数名，不能作为变量任意填
        miaoCoinDetail.setMiaoCoinType(this.miaoCoinType);
        miaoCoinDetail.setMiaoCoinTitle(this.miaoCoinTitle);
        miaoCoinDetail.setNumType(TaskRewardMiaoCoinTypeEnum.getByCode(this.numType));
        miaoCoinDetail.setNum(this.num);
        miaoCoinDetail.setNumParamName(this.numParamName);
        miaoCoinDetail.setLimit(this.limit);
        miaoCoinDetail.setLimitDaily(this.limitDaily);
        if (StringUtils.isNotBlank(this.limitDailyTypes)) {
            String[] splitArr = StringUtils.split(this.limitDailyTypes, ",");
            List<Integer> limitDailyTypesList = Lists.newArrayList();
            for (String s : splitArr) {
                if (StringUtils.isBlank(s)) {
                    continue;
                }
                try {
                    int miaoCoinType = Integer.parseInt(s);
                    limitDailyTypesList.add(miaoCoinType);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("喵币奖励的每日上限业务类型错误，必须是数字“" + s + "”");
                }
            }
            miaoCoinDetail.setLimitDailyTypes(limitDailyTypesList);
        }
        return miaoCoinDetail;
    }
}
