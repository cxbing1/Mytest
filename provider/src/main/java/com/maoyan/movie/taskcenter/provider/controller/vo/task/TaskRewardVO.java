package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardMiaoCoinDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class TaskRewardVO {

    private int id; // 奖励ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private String imageUrl; // 图片链接
    private String redirectDesc; // 跳转文案
    private String redirectUrl; // 跳转链接
    private int type; // 类型 TaskRewardTypeEnum
    private Map<String, Object> detail; // 类型相关的具体内容；后续想下线任务管理，这部分奖励类型的多态问题，就先简化吧

    public TaskRewardVO() {
    }

    public TaskRewardVO(TaskReward taskReward, boolean isClone) {
        if (!isClone) {
            this.id = taskReward.getId();
        }
        this.title = taskReward.getTitle();
        this.subTitle = taskReward.getSubTitle();
        this.imageUrl = taskReward.getImageUrl();
        this.redirectDesc = taskReward.getRedirectDesc();
        this.redirectUrl = taskReward.getRedirectUrl();
        this.type = taskReward.getType().getCode();
        if (taskReward.getDetail() == null) {
            this.detail = new HashMap<>();
        } else if (taskReward.getType() == TaskRewardTypeEnum.MIAO_COIN) {
            // 喵币的结构有转换，单独处理
            TaskRewardMiaoCoinDetailVO detailVO = new TaskRewardMiaoCoinDetailVO((TaskRewardMiaoCoinDetail) taskReward.getDetail(), isClone);
            this.detail = JSON.parseObject(JSON.toJSONString(detailVO));
        } else {
            // 其他一些简答的，直接原样给
            this.detail = JSON.parseObject(JSON.toJSONString(taskReward.getDetail()));
        }
    }

    public TaskReward toTaskReward() {
        TaskReward taskReward = new TaskReward();
        taskReward.setId(this.id);
        taskReward.setTitle(this.title);
        taskReward.setSubTitle(this.subTitle);
        taskReward.setImageUrl(this.imageUrl);
        taskReward.setRedirectDesc(this.redirectDesc);
        taskReward.setRedirectUrl(this.redirectUrl);
        taskReward.setType(TaskRewardTypeEnum.getByCode(this.type));
        if (this.detail != null) {
            if (taskReward.getType() == TaskRewardTypeEnum.MIAO_COIN) {
                // 喵币的结构有转换，单独处理
                TaskRewardMiaoCoinDetailVO detailVO = JSON.parseObject(JSON.toJSONString(this.detail), TaskRewardMiaoCoinDetailVO.class);
                taskReward.setDetail(detailVO.toTaskReward());
            } else {
                taskReward.setDetail(JSON.parseObject(JSON.toJSONString(this.detail), taskReward.getType().getRewardDetailClass()));
            }
        }
        return taskReward;
    }
}
