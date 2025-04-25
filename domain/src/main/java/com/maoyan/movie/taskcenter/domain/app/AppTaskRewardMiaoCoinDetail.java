package com.maoyan.movie.taskcenter.domain.app;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardMiaoCoinTypeEnum;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 * 任务奖励-优惠券
 */
@Data
public class AppTaskRewardMiaoCoinDetail implements Serializable {

    private static final long serialVersionUID = 7152023151135115218L;

    private String miaoCoinType; // 喵币项目类型，发放喵币接口的类型值
    private String miaoCoinTitle; // 喵币项目标题

    private TaskRewardMiaoCoinTypeEnum numType; // 喵币数类型
    private String num; // 喵币数
    private String numParamName; // 事件参数名

    private String limit; // 单次上限
    private String limitDaily; // 每日上限
    private List<String> limitDailyTypes; // 每日上限的喵币类型，喵币接口定义

    public void validate() {
        Preconditions.checkArgument(StringUtils.isNotBlank(miaoCoinType), "发放喵币的业务类型不能是空");
        Preconditions.checkArgument(StringUtils.isNotBlank(miaoCoinTitle), "发放喵币的业务名称不能是空");
        Preconditions.checkArgument(StringUtils.isNotBlank(num), "固定发放的喵币数不能是空");
        Preconditions.checkArgument(numType != null, "喵币数的类型不能是空");
        if (numType == TaskRewardMiaoCoinTypeEnum.FIXED) {
            Preconditions.checkArgument(StringUtils.isNotBlank(num), "固定发放的喵币数不能是空");
        } else {
            Preconditions.checkArgument(StringUtils.isNotBlank(numParamName), "按事件参数发放喵币的参数名不能是空");
        }
        if (StringUtils.isNotBlank(limitDaily)) {
            Preconditions.checkArgument(CollectionUtils.isNotEmpty(limitDailyTypes), "每日发放喵币上限对应的喵币接口类型不能是空");
        }
    }

}
