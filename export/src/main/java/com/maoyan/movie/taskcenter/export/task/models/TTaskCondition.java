package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskConditionTypeEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务条件")
@ThriftStruct
public class TTaskCondition {

    @Comments("排序位置")
    private int sort; 

    @Comments("条件标题")
    private String title;

    @Comments("条件副标题")
    private String subTitle;

    @Comments("条件图片")
    private String imageUrl;

    @Comments("跳转链接描述")
    private String redirectDesc;

    @Comments("跳转链接")
    private String redirectUrl;

    @Comments("条件类型")
    private TTaskConditionTypeEnum type;

    @Comments("条件类型相关的基类")
    private TTaskConditionEventDetail eventDetail;

    @Comments("条件类型相关的基类")
    private TTaskConditionSubTaskDetail subTaskDetail;

    @Comments("目标数量")
    private int targetNum;

    @Comments("条件ID")
    private int conditionId;

    @ThriftField(1)
    public int getSort() {
        return sort;
    }

    @ThriftField
    public void setSort(int sort) {
        this.sort = sort;
    }

    @ThriftField(2)
    public String getTitle() {
        return title;
    }

    @ThriftField
    public void setTitle(String title) {
        this.title = title;
    }

    @ThriftField(3)
    public String getSubTitle() {
        return subTitle;
    }

    @ThriftField
    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    @ThriftField(4)
    public String getImageUrl() {
        return imageUrl;
    }

    @ThriftField
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @ThriftField(5)
    public String getRedirectDesc() {
        return redirectDesc;
    }

    @ThriftField
    public void setRedirectDesc(String redirectDesc) {
        this.redirectDesc = redirectDesc;
    }

    @ThriftField(6)
    public String getRedirectUrl() {
        return redirectUrl;
    }

    @ThriftField
    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    @ThriftField(7)
    public TTaskConditionTypeEnum getType() {
        return type;
    }

    @ThriftField
    public void setType(TTaskConditionTypeEnum type) {
        this.type = type;
    }

    @ThriftField(8)
    public TTaskConditionEventDetail getEventDetail() {
        return eventDetail;
    }

    @ThriftField
    public void setEventDetail(TTaskConditionEventDetail eventDetail) {
        this.eventDetail = eventDetail;
    }

    @ThriftField(9)
    public TTaskConditionSubTaskDetail getSubTaskDetail() {
        return subTaskDetail;
    }

    @ThriftField
    public void setSubTaskDetail(TTaskConditionSubTaskDetail subTaskDetail) {
        this.subTaskDetail = subTaskDetail;
    }

    @ThriftField(10)
    public int getTargetNum() {
        return targetNum;
    }

    @ThriftField
    public void setTargetNum(int targetNum) {
        this.targetNum = targetNum;
    }

    @ThriftField(11)
    public int getConditionId() {
        return conditionId;
    }

    @ThriftField
    public void setConditionId(int conditionId) {
        this.conditionId = conditionId;
    }

    @Override
    public String toString() {
        return "TTaskCondition{" +
                "sort=" + sort +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", redirectDesc='" + redirectDesc + '\'' +
                ", redirectUrl='" + redirectUrl + '\'' +
                ", type=" + type +
                ", eventDetail=" + eventDetail +
                ", subTaskDetail=" + subTaskDetail +
                ", targetNum=" + targetNum +
                ", conditionId=" + conditionId +
                '}';
    }
}
