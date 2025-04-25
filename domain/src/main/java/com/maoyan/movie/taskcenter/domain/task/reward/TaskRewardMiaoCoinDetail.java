package com.maoyan.movie.taskcenter.domain.task.reward;

import com.google.common.base.Preconditions;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 * 任务奖励-喵币
 */
@Data
public class TaskRewardMiaoCoinDetail implements TaskRewardDetail, Serializable {

    private static final long serialVersionUID = 2205858911068193712L;

    private int miaoCoinType; // 喵币项目类型，发放喵币接口的类型值
    private String miaoCoinTitle; // 喵币项目标题

    private TaskRewardMiaoCoinTypeEnum numType; // 喵币数类型
    private int num; // 喵币数
    private String numParamName; // 事件参数名

    private int limit; // 单次上限
    private int limitDaily; // 每日上限
    private List<Integer> limitDailyTypes; // 每日上限的喵币类型，喵币接口定义

    @Override
    public void validate() {
        Preconditions.checkArgument(miaoCoinType > 0, "喵币项目类型不能是0");
        Preconditions.checkArgument(StringUtils.isNotBlank(miaoCoinTitle), "喵币项目标题不能是空");
        Preconditions.checkArgument(numType != null, "喵币数的类型不能是空");
        if (numType == TaskRewardMiaoCoinTypeEnum.FIXED) {
            Preconditions.checkArgument(num > 0, "固定发放的喵币数应大于0");
        } else {
            Preconditions.checkArgument(StringUtils.isNotBlank(numParamName), "按事件参数发放喵币的参数名不能是空");
        }
        if (limitDaily > 0) {
            Preconditions.checkArgument(CollectionUtils.isNotEmpty(limitDailyTypes), "每日发放喵币上限对应的喵币接口类型不能是空");
        }
    }

}
