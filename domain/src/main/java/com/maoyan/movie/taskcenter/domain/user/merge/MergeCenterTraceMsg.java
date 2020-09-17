package com.maoyan.movie.taskcenter.domain.user.merge;

/**
 * 融合中心轨迹消息
 *
 * @Author wuwenliang
 * @Date 2020/7/2 上午10:49
 * @Email wuwenliang02@maoyan.com
 */
public class MergeCenterTraceMsg {

    private long sourceUserId;

    private long targetUserId;

    private String business;

    private String keyword;

    private int assetsCode;

    private String appkey;

    private long time;

    public long getSourceUserId() {
        return sourceUserId;
    }

    public void setSourceUserId(long sourceUserId) {
        this.sourceUserId = sourceUserId;
    }

    public long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getBusiness() {
        return business;
    }

    public void setBusiness(String business) {
        this.business = business;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public int getAssetsCode() {
        return assetsCode;
    }

    public void setAssetsCode(int assetsCode) {
        this.assetsCode = assetsCode;
    }

    public String getAppkey() {
        return appkey;
    }

    public void setAppkey(String appkey) {
        this.appkey = appkey;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }
}