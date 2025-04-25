package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.maoyan.movie.taskcenter.domain.app.AppTaskRewardMiaoCoinDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardMiaoCoinTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.text.StrSubstitutor;

import java.util.List;
import java.util.stream.Collectors;

import static com.maoyan.movie.taskcenter.common.util.SubstitutorUtils.replaceVariable;

/**
 * 任务奖励-优惠券
 */
@Data
@NoArgsConstructor
public class AppTaskRewardMiaoCoinDetailVO {
    private String miaoCoinType; // 喵币项目类型，发放喵币接口的类型值
    private String miaoCoinTitle; // 喵币项目标题

    private int numType; // 喵币数类型，TaskRewardMiaoCoinTypeEnum
    private String num; // 喵币数
    private String numParamName; // 事件参数名

    private String limit; // 单次上限
    private String limitDaily; // 每日上限
    private List<String> limitDailyTypes; // 每日上限的喵币类型，喵币接口定义

    public AppTaskRewardMiaoCoinDetailVO(AppTaskRewardMiaoCoinDetail miaoCoinDetail,
                                         boolean isClone,
                                         AppTaskRewardMiaoCoinDetailVO originMiaoCoinDetail) {
        this.miaoCoinType = originMiaoCoinDetail != null ? originMiaoCoinDetail.getMiaoCoinType() : miaoCoinDetail.getMiaoCoinType();
        this.miaoCoinTitle = originMiaoCoinDetail != null ? originMiaoCoinDetail.getMiaoCoinTitle() : miaoCoinDetail.getMiaoCoinTitle();
        this.numType = originMiaoCoinDetail != null ? originMiaoCoinDetail.getNumType() : miaoCoinDetail.getNumType().getCode();
        this.num = originMiaoCoinDetail != null ? originMiaoCoinDetail.getNum() : miaoCoinDetail.getNum();
        this.numParamName = originMiaoCoinDetail != null ? originMiaoCoinDetail.getNumParamName() : miaoCoinDetail.getNumParamName();
        this.limit = originMiaoCoinDetail != null ? originMiaoCoinDetail.getLimit() : miaoCoinDetail.getLimit();
        this.limitDaily = originMiaoCoinDetail != null ? originMiaoCoinDetail.getLimitDaily() : miaoCoinDetail.getLimitDaily();
        this.limitDailyTypes = originMiaoCoinDetail != null ? originMiaoCoinDetail.getLimitDailyTypes() : miaoCoinDetail.getLimitDailyTypes();
    }


    public AppTaskRewardMiaoCoinDetail toTaskReward(StrSubstitutor substitutor) {
        AppTaskRewardMiaoCoinDetail miaoCoinDetail = new AppTaskRewardMiaoCoinDetail();
        // numParamName是不支持参数的，必须直接选择事件中的配置的参数名，不能作为变量任意填
        miaoCoinDetail.setMiaoCoinType(replaceVariable(substitutor, this.miaoCoinType));
        miaoCoinDetail.setMiaoCoinTitle(replaceVariable(substitutor, this.miaoCoinTitle));
        miaoCoinDetail.setNumType(TaskRewardMiaoCoinTypeEnum.getByCode(this.numType));
        miaoCoinDetail.setNum(replaceVariable(substitutor, this.num));
        miaoCoinDetail.setNumParamName(this.numParamName);
        miaoCoinDetail.setLimit(replaceVariable(substitutor, this.limit));
        miaoCoinDetail.setLimitDaily(replaceVariable(substitutor, this.limitDaily));
        if (this.limitDailyTypes != null) {
            miaoCoinDetail.setLimitDailyTypes(this.limitDailyTypes.stream().
                    map(t -> replaceVariable(substitutor, t)).collect(Collectors.toList()));
        }
        return miaoCoinDetail;
    }
}
