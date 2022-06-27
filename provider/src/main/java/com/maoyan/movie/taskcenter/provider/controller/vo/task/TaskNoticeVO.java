package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNoticeTypeEnum;
import com.maoyan.movie.taskcenter.provider.controller.utils.SubstitutorUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.springframework.beans.BeanUtils;

import java.util.HashMap;
import java.util.Map;

public class TaskNoticeVO {

    private int type;

    private Map<String, Object> notice;

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public Map<String, Object> getNotice() {
        return notice;
    }

    public void setNotice(Map<String, Object> notice) {
        this.notice = notice;
    }

    public TaskNoticeVO() {
    }

    public TaskNoticeVO(TaskNotice taskNotice, boolean isClone) {
        this(taskNotice, isClone, null);
    }

    public TaskNoticeVO(TaskNotice taskNotice, boolean isClone, TaskNoticeVO originTaskNotice) {
        this.type = taskNotice.getType().getCode();
        this.notice = JSON.parseObject(JSON.toJSONString(taskNotice));
        if (originTaskNotice != null) {
            // warning: 注意customParams的名称，对应同名的字段，不要拼写错
            this.notice.put("customParams", originTaskNotice.getNotice().get("customParams"));
        }
    }

    public TaskNotice toTaskNotice() {
        return toTaskNotice(null);
    }

    public TaskNotice toTaskNotice(StrSubstitutor substitutor) {
        TaskNoticeTypeEnum typeEnum = TaskNoticeTypeEnum.getByCode(this.type);
        TaskNotice tn = JSON.parseObject(JSON.toJSONString(this.notice), typeEnum.getNoticeClass());
        if (substitutor != null && tn != null && tn.getCustomParams() != null && !tn.getCustomParams().isEmpty()) {
            Map<String, String> replaceMap = new HashMap<>();
            for (Map.Entry<String, String> entry : tn.getCustomParams().entrySet()) {
                String value = SubstitutorUtils.replaceVariable(substitutor, entry.getValue());
                replaceMap.put(entry.getKey(), value);
            }
            tn.setCustomParams(replaceMap);
        }
        return tn;
    }
}
