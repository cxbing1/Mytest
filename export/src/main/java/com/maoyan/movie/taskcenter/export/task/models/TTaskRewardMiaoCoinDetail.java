package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskRewardMiaoCoinTypeEnum;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.List;

@Comments("任务奖励-喵币")
@ThriftStruct
public class TTaskRewardMiaoCoinDetail {

    @Comments("喵币数类型")
    private TTaskRewardMiaoCoinTypeEnum numType;
    @Comments("喵币数")
    private int num;
    @Comments("事件参数名")
    private String numParamName;

    @Comments("单次上限")
    private int limit;
    @Comments("每日上限")
    private int limitDaily;
    @Comments("每日上限的喵币类型，喵币接口定义")
    private List<Integer> limitDailyTypes;

    @Comments("发放喵币项目类型")
    private int miaoCoinType; // 发放喵币项目类型，发放喵币接口的类型值
    @Comments("喵币项目标题")
    private String miaoCoinTitle;

    @ThriftField(1)
    public TTaskRewardMiaoCoinTypeEnum getNumType() {
        return numType;
    }

    @ThriftField
    public void setNumType(TTaskRewardMiaoCoinTypeEnum numType) {
        this.numType = numType;
    }

    @ThriftField(2)
    public int getNum() {
        return num;
    }

    @ThriftField
    public void setNum(int num) {
        this.num = num;
    }

    @ThriftField(3)
    public String getNumParamName() {
        return numParamName;
    }

    @ThriftField
    public void setNumParamName(String numParamName) {
        this.numParamName = numParamName;
    }

    @ThriftField(4)
    public int getLimit() {
        return limit;
    }

    @ThriftField
    public void setLimit(int limit) {
        this.limit = limit;
    }

    @ThriftField(5)
    public int getLimitDaily() {
        return limitDaily;
    }

    @ThriftField
    public void setLimitDaily(int limitDaily) {
        this.limitDaily = limitDaily;
    }

    @ThriftField(6)
    public List<Integer> getLimitDailyTypes() {
        return limitDailyTypes;
    }

    @ThriftField
    public void setLimitDailyTypes(List<Integer> limitDailyTypes) {
        this.limitDailyTypes = limitDailyTypes;
    }

    @ThriftField(7)
    public int getMiaoCoinType() {
        return miaoCoinType;
    }

    @ThriftField
    public void setMiaoCoinType(int miaoCoinType) {
        this.miaoCoinType = miaoCoinType;
    }

    @ThriftField(8)
    public String getMiaoCoinTitle() {
        return miaoCoinTitle;
    }

    @ThriftField
    public void setMiaoCoinTitle(String miaoCoinTitle) {
        this.miaoCoinTitle = miaoCoinTitle;
    }

    @Override
    public String toString() {
        return "TTaskRewardMiaoCoinDetail{" +
                "numType=" + numType +
                ", num=" + num +
                ", numParamName='" + numParamName + '\'' +
                ", limit=" + limit +
                ", limitDaily=" + limitDaily +
                ", limitDailyTypes=" + limitDailyTypes +
                ", miaoCoinType=" + miaoCoinType +
                ", miaoCoinTitle=" + miaoCoinTitle +
                '}';
    }
}
