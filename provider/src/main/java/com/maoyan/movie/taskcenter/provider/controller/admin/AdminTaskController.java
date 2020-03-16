package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventCustomParamMatchRuleEvent;
import com.maoyan.movie.taskcenter.domain.task.notice.DefaultMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.TaskVO;
import com.meituan.mobile.movie.common.response.ApiResponse;
import org.assertj.core.util.Lists;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/admin/taskcenter/task")
public class AdminTaskController {

    @Resource
    private ITaskBiz taskBiz;

    @RequestMapping(value = "add.json", method = RequestMethod.POST)
    public ApiResponse<Object> addTask(@RequestParam("mis") String mis,
                                       @RequestBody TaskVO taskVO) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse<Object> updateTask(@RequestParam("mis") String mis,
                                          @RequestBody TaskVO taskVO) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "delete.json", method = RequestMethod.POST)
    public ApiResponse<Object> deleteTask(@RequestParam("mis") String mis,
                                          @RequestParam("taskId") int taskId) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "detail.json", method = RequestMethod.GET)
    public ApiResponse<Object> getTaskDetail() throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "status.json", method = RequestMethod.POST)
    public ApiResponse<Object> updateTaskStatus(@RequestParam("mis") String mis,
                                                @RequestParam("taskId") int taskId,
                                                @RequestParam("status") int status) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "list.json", method = RequestMethod.GET)
    public ApiResponse<Object> getTaskList() throws IOException {
        return ApiResponse.buildSuccess();
    }

    public static void main(String[] a) {
        Task task = new Task();
        task.setId(1);
        task.setName("每日看视频领取优惠券");
        task.setOnlineStatus(1);
        task.setStartTime(new Date());
        task.setEndTime(new Date());
        task.setAutoDraw(false);
        task.setEnableRollback(false);
        task.setTitle("每日看视频领取优惠券");
        task.setSubTitle("每日看3部视频，累计5分钟");
        task.setImageUrl("https://p1.meituan.net/movie/xxx.jpg");
        task.setRedirectDesc("去完成");
        task.setRedirectUrl("meituanmovie://");
        task.setRepeatablePeriodType(TaskPeriodTypeEnum.DAY);
        task.setRepeatablePeriod(0);
        task.setRepeatableCountInPeriod(1);
        task.setRepeatableTotalCount(7);

        TaskCondition tc1 = new TaskCondition();
        tc1.setSort(0);
        tc1.setTitle("观看3部视频");
        tc1.setSubTitle("观看3部首页小视频");
        tc1.setImageUrl("http://...jpg");
        tc1.setRedirectDesc("去观看");
        tc1.setRedirectUrl("meituanmovie://");
        tc1.setType(TaskConditionTypeEnum.EVENT);
        EventConditionMatchRule mr1 = new EventCustomParamMatchRuleEvent("channelId", "1", "仅限猫眼APP渠道");
        tc1.setEventConditionMatchRules(Lists.newArrayList(mr1));
        TaskConditionEventDetail tc1d = new TaskConditionEventDetail();
        tc1d.setEventId(111);
        tc1.setDetail(tc1d);
        TaskCondition tc2 = new TaskCondition();
        tc2.setSort(1);
        tc2.setTitle("观看5分钟视频");
        tc2.setSubTitle("观看5分钟首页小视频");
        tc2.setImageUrl("http://...jpg");
        tc2.setRedirectDesc("去观看");
        tc2.setRedirectUrl("meituanmovie://");
        tc2.setType(TaskConditionTypeEnum.EVENT);
        TaskConditionEventDetail tc2d = new TaskConditionEventDetail();
        tc2d.setEventId(112);
        tc2.setDetail(tc2d);
        TaskConditionComposer cp = new TaskConditionComposer();
        cp.setComposeType(TaskConditionComposeTypeEnum.NON_ORDER);
        cp.setTaskConditionList(Lists.newArrayList(tc1, tc2));
        task.setConditionComposer(cp);

        TaskReward r1 = new TaskReward();
        r1.setTitle("视频红包");
        r1.setSubTitle("0.5~5元优惠券");
        r1.setType(TaskRewardTypeEnum.COUPON);
        TaskRewardCouponDetail r1Detail = new TaskRewardCouponDetail();
        r1Detail.setCouponProjectId(123);
        r1Detail.setRiskCouponProjectId(456);
        r1.setDetail(r1Detail);
        task.setRewardList(Lists.newArrayList(r1));

        TaskNotice n1 = new DefaultMQNotice();
        TaskNotice n2 = new OctoThriftNotice();
        task.setTaskNoticeList(Lists.newArrayList(n1, n2));

        task.setCreaterMis("yangying14");
        task.setLastUpdaterMis("yangying14");
        task.setCreated(new Date());
        task.setUpdated(new Date());

        TaskVO vo = new TaskVO(task);

        System.out.println(JSON.toJSONString(vo,
                SerializerFeature.QuoteFieldNames.getMask() | SerializerFeature.SkipTransientField.getMask()  | SerializerFeature.WriteEnumUsingName.getMask(),
                SerializerFeature.PrettyFormat));
    }
}
