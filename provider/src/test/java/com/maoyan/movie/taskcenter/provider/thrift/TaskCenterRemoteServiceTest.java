package com.maoyan.movie.taskcenter.provider.thrift;


import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.export.task.models.*;
import com.maoyan.movie.taskcenter.export.task.params.*;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import deps.redis.clients.util.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.List;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class })
public class TaskCenterRemoteServiceTest {

    private static final int TASK_ID = 23;

    @Autowired
    private ITaskCenterRemoteService taskCenterRemoteService;

    @Test
    public void test_getTask() {
        TGetTaskRequest req = new TGetTaskRequest(TASK_ID);
        TGetTaskResponse resp = taskCenterRemoteService.getTask(req);
        Assert.assertTrue("resp cannot be null", resp != null);
        Assert.assertTrue("resp success cannot be false", resp.isSuccess());

        TTask task = resp.getData();
        Assert.assertTrue("task cannot be null", task != null);
        Assert.assertTrue("task id is wrong", task.getId() == TASK_ID);
        Assert.assertTrue("task name is wrong", StringUtils.isNotBlank(task.getName()));
        Assert.assertTrue("task onlineStatus cannot be null", task.getOnlineStatus() != null);

        Assert.assertTrue("task.getConditionComposer cannot be null", task.getConditionComposer() != null);
        Assert.assertTrue("task.getConditionComposer.getComposeType cannot be null", task.getConditionComposer().getComposeType() != null);
        Assert.assertTrue("task.getConditionComposer.getTaskConditionList cannot be empty", CollectionUtils.isNotEmpty(task.getConditionComposer().getTaskConditionList()));
        Assert.assertTrue("task.getConditionComposer.getTaskConditionList should be 2", task.getConditionComposer().getTaskConditionList().size() == 2);

        for (int i = 0; i < task.getConditionComposer().getTaskConditionList().size(); i++) {
            TTaskCondition condition = task.getConditionComposer().getTaskConditionList().get(i);
            Assert.assertTrue("condition cannot be null", condition != null);
            Assert.assertTrue("condition.getTitle cannot be null", StringUtils.isNotBlank(condition.getTitle()));
            if (i == 0) {
                TTaskConditionEventDetail eventDetail = condition.getEventDetail();
                Assert.assertTrue("condition.getEventDetail cannot be null", eventDetail != null);
                Assert.assertTrue("eventDetail.getEventId should be 1", eventDetail.getEventId() == 1);
            } else if (i == 1) {
                TTaskConditionEventDetail eventDetail = condition.getEventDetail();
                Assert.assertTrue("condition.getEventDetail cannot be null", eventDetail != null);
                Assert.assertTrue("eventDetail.getEventId should be 3", eventDetail.getEventId() == 3);
            }
        }

        Assert.assertTrue("task.getRewardList cannot be empty", CollectionUtils.isNotEmpty(task.getRewardList()));
        Assert.assertTrue("task.getRewardList.size should be 1", task.getRewardList().size() == 1);
        for (int i = 0; i < task.getRewardList().size(); i++) {
            if (i == 0) {
                TTaskReward reward = task.getRewardList().get(i);
                Assert.assertTrue("reward.getTitle cannot be blank", StringUtils.isNotBlank(reward.getTitle()));
                TTaskRewardCouponDetail couponDetail = reward.getCouponDetail();
                Assert.assertTrue("couponDetail cannot be null", couponDetail != null);
                Assert.assertTrue("couponDetail.getCouponProjectId should be 123", couponDetail.getCouponProjectId() == 123);
            }
        }

        Assert.assertTrue("task.getTaskTagList cannot be empty", CollectionUtils.isNotEmpty(task.getTaskTagList()));
        Assert.assertTrue("task.getTaskTagList.size should be 1", task.getTaskTagList().size() == 1);
        for (int i = 0; i < task.getTaskTagList().size(); i++) {
            if (i == 0) {
                TTaskTag tag = task.getTaskTagList().get(i);
                Assert.assertTrue("tag cannot be blank", tag != null);
                Assert.assertTrue("tag.getTagId should be 2", tag.getTagId() == 2);
                Assert.assertTrue("tag.getTagkey should be \"12345\"", tag.getTagKey().equals("12345"));
            }
        }

        Assert.assertTrue("task.getAdminMisList cannot be empty", CollectionUtils.isNotEmpty(task.getAdminMisList()));
        Assert.assertTrue("task.getAdminMisList.size should be 1", task.getAdminMisList().size() == 2);
        for (int i = 0; i < task.getAdminMisList().size(); i++) {
            String adminMis = task.getAdminMisList().get(i);
            if (i == 0) {
                Assert.assertTrue("adminMis should be yangying14", "yangying14".equals(adminMis));
            } else if (i == 1) {
                Assert.assertTrue("adminMis should be yangying", "yangying".equals(adminMis));
            }
        }

        System.out.println(resp);
    }

    @Test
    public void test_getTaskByTags() {
        TGetTaskByTagsRequest request = new TGetTaskByTagsRequest(2, "12345", true);
        TGetTaskByTagsResponse resp = taskCenterRemoteService.getTaskByTags(request);
        Assert.assertTrue("should be empty, req: " + request + " resp: " + resp, resp != null && resp.isSuccess() && CollectionUtils.isEmpty(resp.getData()));

        request = new TGetTaskByTagsRequest(2, "12345", false);
        resp = taskCenterRemoteService.getTaskByTags(request);
        Assert.assertTrue("should be 23, req: " + request + " resp: " + resp, resp != null && resp.isSuccess() && CollectionUtils.isNotEmpty(resp.getData()) &&
                resp.getData().get(0).getId() == TASK_ID);

        request = new TGetTaskByTagsRequest(2, null, false);
        resp = taskCenterRemoteService.getTaskByTags(request);
        Assert.assertTrue("should be 23, req: " + request + " resp: " + resp, resp != null && resp.isSuccess() && CollectionUtils.isNotEmpty(resp.getData()) &&
                resp.getData().get(0).getId() == TASK_ID);

        request = new TGetTaskByTagsRequest(3, null, false);
        resp = taskCenterRemoteService.getTaskByTags(request);
        Assert.assertTrue("should be empty, req: " + request + " resp: " + resp, resp != null && resp.isSuccess() && CollectionUtils.isEmpty(resp.getData()));
    }

    @Test
    public void test_getUserTaskProgress() {

    }

    @Test
    public void test_addUserEvent() {
        final long userId = 1988L;
        final int channelId = 1;
//        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(TASK_ID, userId, channelId);
//        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
//        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
//                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = null;//startResp.getData();

        TGetUserTaskProgressRequest firstGetReq = new TGetUserTaskProgressRequest(TASK_ID, userId, channelId);
        TGetUserTaskProgressResponse firstGetResp = taskCenterRemoteService.getUserTaskProgress(firstGetReq);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + firstGetReq + " resp: " + firstGetResp,
                firstGetResp != null && firstGetResp.isSuccess() && firstGetResp.getData() != null);

        TUserTaskProgress firstGetProgress = firstGetResp.getData().get(firstGetResp.getData().size() - 1);

        Assert.assertTrue("progress not equal: id", initProgress.getId() == firstGetProgress.getId());
        Assert.assertTrue("progress not equal: createdTime", initProgress.getCreatedTime() == firstGetProgress.getCreatedTime());
        Assert.assertTrue("progress not equal: finished", initProgress.isFinished() == firstGetProgress.isFinished());
        int initSize = initProgress.getConditionProgressMap() != null ? initProgress.getConditionProgressMap().size() : 0;
        int firstSize = firstGetProgress.getConditionProgressMap() != null ? firstGetProgress.getConditionProgressMap().size() : 0;
        Assert.assertTrue("progress not equal: conditionProgressMap count", initSize == firstSize);
        Assert.assertTrue("progress not equal: finishedTime", initProgress.getFinishedTime() == firstGetProgress.getFinishedTime());
    }
}
