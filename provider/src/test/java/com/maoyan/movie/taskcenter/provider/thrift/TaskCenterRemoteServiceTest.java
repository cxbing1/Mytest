package com.maoyan.movie.taskcenter.provider.thrift;


import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskStatusEnum;
import com.maoyan.movie.taskcenter.export.task.enums.TUserEventStatusEnum;
import com.maoyan.movie.taskcenter.export.task.models.*;
import com.maoyan.movie.taskcenter.export.task.params.*;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class TaskCenterRemoteServiceTest {

    private static final int TASK_ID = 23;

    @Autowired
    private ITaskCenterRemoteService taskCenterRemoteService;

    @Resource
    private ITaskBiz taskBiz;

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
        Assert.assertTrue("task.getTaskTagList.size should be 1", task.getTaskTagList().size() > 1);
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
                Assert.assertTrue("adminMis should be wuwenliang02", "wuwenliang02".equals(adminMis));
            }
        }

        System.out.println("[---test---] " + resp);
    }

    @Test
    public void test_getTaskByTags() {
        TGetTaskByTagsRequest request = new TGetTaskByTagsRequest(2, "12345", true);
        TGetTaskByTagsResponse resp = taskCenterRemoteService.getTaskByTags(request);
        Assert.assertTrue("should be empty, req: " + request + " resp: " + resp, resp != null && resp.isSuccess());
        if (CollectionUtils.isNotEmpty(resp.getData())) {
            resp.getData().forEach(t -> {
                Assert.assertTrue("should be running, task: " + t,
                        t != null &&
                                t.getOnlineStatus() == TTaskStatusEnum.ONLINE &&
                                t.getStartTime() <= System.currentTimeMillis() &&
                                (t.getEndTime() == 0 || t.getEndTime() > System.currentTimeMillis()));
            });
        }

        request = new TGetTaskByTagsRequest(2, "12345", false);
        resp = taskCenterRemoteService.getTaskByTags(request);
        Assert.assertTrue("should be 23, req: " + request + " resp: " + resp, resp != null && resp.isSuccess() && CollectionUtils.isNotEmpty(resp.getData()) &&
                CollectionUtils.filter(resp.getData(), t -> t.getId() == TASK_ID));

        request = new TGetTaskByTagsRequest(2, null, false);
        resp = taskCenterRemoteService.getTaskByTags(request);
        Assert.assertTrue("should be 23, req: " + request + " resp: " + resp, resp != null && resp.isSuccess() && CollectionUtils.isNotEmpty(resp.getData()) &&
                CollectionUtils.filter(resp.getData(), t -> t.getId() == TASK_ID));

        request = new TGetTaskByTagsRequest(3, null, false);
        resp = taskCenterRemoteService.getTaskByTags(request);
        Assert.assertTrue("should be empty, req: " + request + " resp: " + resp, resp != null && resp.isSuccess() && CollectionUtils.isEmpty(resp.getData()));
    }

    @Test
    public void test_startUserTaskProgress_OnceTask() {
        final long userId = System.currentTimeMillis();
        final int channelId = 1;

        System.out.println("[---test---] test_startUserTaskProgress_OnceTask userId: " + userId);

        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(TASK_ID, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        TGetUserTaskProgressRequest firstGetReq = new TGetUserTaskProgressRequest(TASK_ID, userId, channelId);
        TGetUserTaskProgressResponse firstGetResp = taskCenterRemoteService.getUserTaskProgress(firstGetReq);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + firstGetReq + " resp: " + firstGetResp,
                firstGetResp != null && firstGetResp.isSuccess() && firstGetResp.getData() != null);

        TUserTaskProgress firstGetProgress = firstGetResp.getData().get(firstGetResp.getData().size() - 1);
        System.out.println("[---test---] firstGetProgress: " + firstGetProgress);

        Assert.assertEquals("progress not equal: id", initProgress.getTaskProgressId(), firstGetProgress.getTaskProgressId());
        Assert.assertTrue("progress failed: createdTime should be > 0", firstGetProgress.getCreatedTime() > 0);
        Assert.assertEquals("progress not equal: finished", initProgress.isFinished(), firstGetProgress.isFinished());
        int initSize = initProgress.getConditionProgressMap() != null ? initProgress.getConditionProgressMap().size() : 0;
        int firstSize = firstGetProgress.getConditionProgressMap() != null ? firstGetProgress.getConditionProgressMap().size() : 0;
        Assert.assertEquals("progress not equal: conditionProgressMap count", initSize, firstSize);
        Assert.assertEquals("progress not equal: finishedTime", initProgress.getFinishedTime() / 1000, firstGetProgress.getFinishedTime() / 1000);
    }

    @Test
    public void test_startAndFinished_OnceTask() {
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int event1 = 1;
        final int conditionId1 = 19;
        final String bizId1 = "biz1";
        final int event2 = 3;
        final int conditionId2 = 20;
        final String bizId2 = "biz2";

        System.out.println("[---test---] test_startAndFinished_OnceTask userId: " + userId);

        // 开启
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(TASK_ID, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = new TUserTaskProgress();// = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        // 第一步写入
        TAddUserEventResponse addResp1 = addUserEvent(userId, channelId, event1, bizId1, false, ImmutableMap.<String, String>builder().put("type", "11").build(), true);
        testAddUserEventTaskResult(addResp1, TASK_ID, conditionId1, false, false, false, true, 0, 1, 1);
        long progressTime = System.currentTimeMillis();

        // 第一步读取
        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(TASK_ID, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() &&
                        getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, initProgress.getTaskProgressId(), 1, false);
        validateConditionProgress(getProgress1, conditionId1, 1, 1,
                true, bizId1);

        // 第二步写入
        TAddUserEventResponse addResp = addUserEvent(userId, channelId, event2, bizId2, false, null, true);
        testAddUserEventTaskResult(addResp, TASK_ID, conditionId2, false, true, false, true, 0, 1, 1);
        progressTime = System.currentTimeMillis();

        // 第二步读取
        TGetUserTaskProgressRequest getReq2 = new TGetUserTaskProgressRequest(TASK_ID, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp2 = taskCenterRemoteService.getUserTaskProgress(getReq2);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2 + " resp: " + getResp2,
                getResp2 != null && getResp2.isSuccess() && getResp2.getData() != null);

        TUserTaskProgress getProgress2 = getResp2.getData().get(getResp2.getData().size() - 1);

        validateProgress(getProgress2, initProgress.getTaskProgressId(), 2, true);
        validateConditionProgress(getProgress2, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgress2, conditionId2, 1, 1,
                true, bizId2);

        // 完成读取
        TGetUserTaskProgressRequest getReq3 = new TGetUserTaskProgressRequest(TASK_ID, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp3 = taskCenterRemoteService.getUserTaskProgress(getReq3);
        System.out.println("[---test---] finishedProgressResp: " + getResp3);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq3 + " resp: " + getResp3,
                getResp3 != null && getResp3.isSuccess() && getResp3.getData() != null);

        TUserTaskProgress getProgress3 = getResp3.getData().get(getResp3.getData().size() - 1);

        validateProgress(getProgress3, initProgress.getTaskProgressId(), 2, true);
        validateConditionProgress(getProgress3, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgress3, conditionId2, 1, 1,
                true, bizId2);
    }

    @Test
    public void test_startAndFinished_OnceTask_TargetNum2() {
        final int taskId = 31;
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int event1 = 1;
        final int conditionId1 = 31;
        final String bizId1 = "biz1";
        final int event2 = 3;
        final int conditionId2 = 32;
        final String bizId2 = "biz2";
        final String bizId3 = "biz3";

        System.out.println("[---test---] test_startAndFinished_OnceTask_TargetNum2 userId: " + userId);

        // 开启
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(taskId, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = new TUserTaskProgress();// = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        // 第一步写入
        TAddUserEventResponse addResp1 = addUserEvent(userId, channelId, event1, bizId1, false, ImmutableMap.<String, String>builder().put("type", "21").build(), true);
        testAddUserEventTaskResult(addResp1, taskId, conditionId1, false, false, false, true, 0, 1, 1);
        long progressTime = System.currentTimeMillis();

        // 第一步读取
        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() &&
                        getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, initProgress.getTaskProgressId(), 1, false);
        validateConditionProgress(getProgress1, conditionId1, 1, 1,
                true, bizId1);

        // 第二步写入
        TAddUserEventResponse addResp = addUserEvent(userId, channelId, event2, bizId2, false, null, true);
        testAddUserEventTaskResult(addResp, taskId, conditionId2, false, false, false, false, 0, 1, 2);
        progressTime = System.currentTimeMillis();

        // 第二步读取
        TGetUserTaskProgressRequest getReq2 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp2 = taskCenterRemoteService.getUserTaskProgress(getReq2);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2 + " resp: " + getResp2,
                getResp2 != null && getResp2.isSuccess() && getResp2.getData() != null);

        TUserTaskProgress getProgress2 = getResp2.getData().get(getResp2.getData().size() - 1);

        validateProgress(getProgress2, initProgress.getTaskProgressId(), 2, false);
        validateConditionProgress(getProgress2, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgress2, conditionId2, 1, 2,
                false, bizId2);

        // 第三步写入
        TAddUserEventResponse addResp3 = addUserEvent(userId, channelId, event2, bizId3, false, null, true);
        testAddUserEventTaskResult(addResp3, taskId, conditionId2, false, true, false, true, 1, 2, 2);
        progressTime = System.currentTimeMillis();

        // 第三步读取
        TGetUserTaskProgressRequest getReq3 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp3 = taskCenterRemoteService.getUserTaskProgress(getReq3);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq3 + " resp: " + getResp3,
                getResp3 != null && getResp3.isSuccess() && getResp3.getData() != null);

        TUserTaskProgress getProgress3 = getResp3.getData().get(getResp3.getData().size() - 1);

        validateProgress(getProgress3, initProgress.getTaskProgressId(), 2, true);
        validateConditionProgress(getProgress3, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgress3, conditionId2, 2, 2,
                true, bizId3);

        // 完成读取
        TGetUserTaskProgressRequest getReqFinal = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getRespFinal = taskCenterRemoteService.getUserTaskProgress(getReqFinal);
        System.out.println("[---test---] finishedProgressResp: " + getRespFinal);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReqFinal + " resp: " + getRespFinal,
                getRespFinal != null && getRespFinal.isSuccess() && getRespFinal.getData() != null);

        TUserTaskProgress getProgressFinal = getRespFinal.getData().get(getRespFinal.getData().size() - 1);

        validateProgress(getProgressFinal, initProgress.getTaskProgressId(), 2, true);
        validateConditionProgress(getProgressFinal, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgressFinal, conditionId2, 2, 2,
                true, bizId2);
    }

    @Test
    public void test_startAndFinished_rollback() {
        final int taskId = 31;
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int event1 = 1;
        final int conditionId1 = 31;
        final String bizId1 = "biz1";
        final int event2 = 3;
        final int conditionId2 = 32;
        final String bizId2 = "biz2";
        final String bizId3 = "biz3";
        final String bizId4 = "biz4";


        System.out.println("[---test---] test_startAndFinished_rollback userId: " + userId);

        // 开启
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(taskId, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        // 第一步写入
        TAddUserEventResponse addResp1 = addUserEvent(userId, channelId, event1, bizId1, false, ImmutableMap.<String, String>builder().put("type", "21").build(), true);
        testAddUserEventTaskResult(addResp1, taskId, conditionId1, false, false, false, true, 0, 1, 1);
        long progressTime = System.currentTimeMillis();

        // 第一步读取
        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() &&
                        getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, initProgress.getTaskProgressId(), 1, false);
        validateConditionProgress(getProgress1, conditionId1, 1, 1,
                true, bizId1);

        // 第一步回滚
        TAddUserEventResponse addResp1r = addUserEvent(userId, channelId, event1, bizId1, true, ImmutableMap.<String, String>builder().put("type", "21").build(), true);
        testAddUserEventTaskResult(addResp1r, taskId, conditionId1, false, false, true, false, 1, 0, 1);
        progressTime = System.currentTimeMillis();

        // 第一步回滚读取
        TGetUserTaskProgressRequest getReq1r = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp1r = taskCenterRemoteService.getUserTaskProgress(getReq1r);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq1r + " resp: " + getResp1r,
                getResp1r != null && getResp1r.isSuccess() &&
                        getResp1r.getData() != null && getResp1r.getData().size() > 0);
        TUserTaskProgress getProgress1r = getResp1r.getData().get(getResp1r.getData().size() - 1);
        validateProgress(getProgress1r, initProgress.getTaskProgressId(), 1, false);
        validateConditionProgress(getProgress1r, conditionId1, 0, 1,
                false, null);

        // 第二步写入
        TAddUserEventResponse addResp = addUserEvent(userId, channelId, event2, bizId2, false, null, true);
        testAddUserEventTaskResult(addResp, taskId, conditionId2, false, false, false, false, 0, 1, 2);
        progressTime = System.currentTimeMillis();

        // 第二步读取
        TGetUserTaskProgressRequest getReq2 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp2 = taskCenterRemoteService.getUserTaskProgress(getReq2);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2 + " resp: " + getResp2,
                getResp2 != null && getResp2.isSuccess() && getResp2.getData() != null);

        TUserTaskProgress getProgress2 = getResp2.getData().get(getResp2.getData().size() - 1);

        validateProgress(getProgress2, initProgress.getTaskProgressId(), 2, false);
        validateConditionProgress(getProgress2, conditionId1, 0, 1,
                true, bizId1);
        validateConditionProgress(getProgress2, conditionId2, 1, 2,
                false, bizId2);

        // 第二步写入回滚
        TAddUserEventResponse addRespr = addUserEvent(userId, channelId, event2, bizId2, true, null, true);
        testAddUserEventTaskResult(addRespr, taskId, conditionId2, false, false, false, false, 1, 0, 2);
        progressTime = System.currentTimeMillis();

        // 第二步回滚读取
        TGetUserTaskProgressRequest getReq2r = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp2r = taskCenterRemoteService.getUserTaskProgress(getReq2r);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2r + " resp: " + getResp2r,
                getResp2r != null && getResp2r.isSuccess() && getResp2r.getData() != null);
        TUserTaskProgress getProgress2r = getResp2r.getData().get(getResp2r.getData().size() - 1);
        validateProgress(getProgress2r, initProgress.getTaskProgressId(), 2, false);
        validateConditionProgress(getProgress2r, conditionId1, 0, 1,
                false, null);
        validateConditionProgress(getProgress2r, conditionId2, 0, 2,
                false, null);

        // 第三步写入
        TAddUserEventResponse addResp3 = addUserEvent(userId, channelId, event2, bizId3, false, null, true);
        testAddUserEventTaskResult(addResp3, taskId, conditionId2, false, false, false, false, 0, 1, 2);
        progressTime = System.currentTimeMillis();

        // 第三步读取
        TGetUserTaskProgressRequest getReq3 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp3 = taskCenterRemoteService.getUserTaskProgress(getReq3);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq3 + " resp: " + getResp3,
                getResp3 != null && getResp3.isSuccess() && getResp3.getData() != null);
        TUserTaskProgress getProgress3 = getResp3.getData().get(getResp3.getData().size() - 1);
        validateProgress(getProgress3, initProgress.getTaskProgressId(), 2, false);
        validateConditionProgress(getProgress3, conditionId1, 0, 1,
                false, bizId1);
        validateConditionProgress(getProgress3, conditionId2, 1, 2,
                false, bizId3);

        // 第四步写入
        TAddUserEventResponse addResp4 = addUserEvent(userId, channelId, event2, bizId4, false, null, true);
        testAddUserEventTaskResult(addResp4, taskId, conditionId2, false, false, false, true, 1, 2, 2);
        progressTime = System.currentTimeMillis();

        // 第四步读取
        TGetUserTaskProgressRequest getReq4 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp4 = taskCenterRemoteService.getUserTaskProgress(getReq4);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq4 + " resp: " + getResp4,
                getResp4 != null && getResp4.isSuccess() && getResp4.getData() != null);
        TUserTaskProgress getProgress4 = getResp4.getData().get(getResp4.getData().size() - 1);
        validateProgress(getProgress4, initProgress.getTaskProgressId(), 2, false);
        validateConditionProgress(getProgress4, conditionId1, 0, 1,
                true, bizId1);
        validateConditionProgress(getProgress4, conditionId2, 2, 2,
                true, bizId4);

        // 第四步写入回滚
        TAddUserEventResponse addResp4r = addUserEvent(userId, channelId, event2, bizId4, true, null, true);
        testAddUserEventTaskResult(addResp4r, taskId, conditionId2, false, false, true, false, 2, 1, 2);
        progressTime = System.currentTimeMillis();

        // 第四步读取回滚
        TGetUserTaskProgressRequest getReq4r = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp4r = taskCenterRemoteService.getUserTaskProgress(getReq4r);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq4r + " resp: " + getResp4r,
                getResp4r != null && getResp4r.isSuccess() && getResp4r.getData() != null);
        TUserTaskProgress getProgress4r = getResp4r.getData().get(getResp4r.getData().size() - 1);
        validateProgress(getProgress4r, initProgress.getTaskProgressId(), 2, false);
        validateConditionProgress(getProgress4r, conditionId1, 0, 1,
                false, bizId1);
        validateConditionProgress(getProgress4r, conditionId2, 1, 2,
                false, null);


        // 第五步写入
        TAddUserEventResponse addResp5 = addUserEvent(userId, channelId, event1, bizId1, false, ImmutableMap.<String, String>builder().put("type", "21").build(), true);
        testAddUserEventTaskResult(addResp5, taskId, conditionId1, false, false, false, true, 0, 1, 1);
        progressTime = System.currentTimeMillis();

        // 第五步读取
        TGetUserTaskProgressRequest getReq5 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp5 = taskCenterRemoteService.getUserTaskProgress(getReq5);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq5 + " resp: " + getResp5,
                getResp5 != null && getResp5.isSuccess() &&
                        getResp5.getData() != null && getResp5.getData().size() > 0);
        TUserTaskProgress getProgress5 = getResp5.getData().get(getResp5.getData().size() - 1);
        validateProgress(getProgress5, initProgress.getTaskProgressId(), 2, false);
        validateConditionProgress(getProgress5, conditionId1, 1, 1,
                true, bizId1);

        // 第六步写入
        TAddUserEventResponse addResp6 = addUserEvent(userId, channelId, event2, bizId4, false, null, true);
        testAddUserEventTaskResult(addResp6, taskId, conditionId2, false, true, false, true, 1, 2, 2);
        progressTime = System.currentTimeMillis();

        // 第六步读取
        TGetUserTaskProgressRequest getReq6 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp6 = taskCenterRemoteService.getUserTaskProgress(getReq6);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq6 + " resp: " + getResp6,
                getResp6 != null && getResp6.isSuccess() && getResp6.getData() != null);
        TUserTaskProgress getProgress6 = getResp6.getData().get(getResp6.getData().size() - 1);
        validateProgress(getProgress6, initProgress.getTaskProgressId(), 2, true);
        validateConditionProgress(getProgress6, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgress6, conditionId2, 2, 2,
                true, bizId4);


        // 完成读取
        TGetUserTaskProgressRequest getReqFinal = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getRespFinal = taskCenterRemoteService.getUserTaskProgress(getReqFinal);
        System.out.println("[---test---] finishedProgressResp: " + getRespFinal);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReqFinal + " resp: " + getRespFinal,
                getRespFinal != null && getRespFinal.isSuccess() && getRespFinal.getData() != null);

        TUserTaskProgress getProgressFinal = getRespFinal.getData().get(getRespFinal.getData().size() - 1);

        validateProgress(getProgressFinal, initProgress.getTaskProgressId(), 2, true);
        validateConditionProgress(getProgressFinal, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgressFinal, conditionId2, 2, 2,
                true, bizId3);
        validateConditionProgress(getProgressFinal, conditionId2, 2, 2,
                true, bizId4);
    }

    @Test
    public void test_startAndFinished_OrderConditions_ok() {
        final int taskId = 25;
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int event1 = 1;
        final int conditionId1 = 22;
        final String bizId1 = "biz1";
        final int event2 = 3;
        final int conditionId2 = 23;
        final String bizId2 = "biz2";

        System.out.println("[---test---] test_startAndFinished_OrderConditions_ok userId: " + userId);

        // 开启
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(taskId, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = new TUserTaskProgress();// = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        // 第一步写入
        TAddUserEventResponse addResp1 = addUserEvent(userId, channelId, event1, bizId1, false, ImmutableMap.<String, String>builder().put("type", "11").build(), true);
        testAddUserEventTaskResult(addResp1, taskId, conditionId1, false, false, false, true, 0, 1, 1);
        long progressTime = System.currentTimeMillis();

        // 第一步读取
        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() &&
                        getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, initProgress.getTaskProgressId(), 1, false);
        validateConditionProgress(getProgress1, conditionId1, 1, 1,
                true, bizId1);

        // 第二步写入
        TAddUserEventResponse addResp = addUserEvent(userId, channelId, event2, bizId2, false, null, true);
        testAddUserEventTaskResult(addResp, taskId, conditionId2, false, true, false, true, 0, 1, 1);
        progressTime = System.currentTimeMillis();

        // 第二步读取
        TGetUserTaskProgressRequest getReq2 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp2 = taskCenterRemoteService.getUserTaskProgress(getReq2);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2 + " resp: " + getResp2,
                getResp2 != null && getResp2.isSuccess() && getResp2.getData() != null);

        TUserTaskProgress getProgress2 = getResp2.getData().get(getResp2.getData().size() - 1);

        validateProgress(getProgress2, initProgress.getTaskProgressId(), 2, true);
        validateConditionProgress(getProgress2, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgress2, conditionId2, 1, 1,
                true, bizId2);

        // 完成读取
        TGetUserTaskProgressRequest getReq3 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp3 = taskCenterRemoteService.getUserTaskProgress(getReq3);
        System.out.println("[---test---] finishedProgressResp: " + getResp3);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq3 + " resp: " + getResp3,
                getResp3 != null && getResp3.isSuccess() && getResp3.getData() != null);

        TUserTaskProgress getProgress3 = getResp3.getData().get(getResp3.getData().size() - 1);

        validateProgress(getProgress3, initProgress.getTaskProgressId(), 2, true);
        validateConditionProgress(getProgress3, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgress3, conditionId2, 1, 1,
                true, bizId2);
    }

    @Test
    public void test_startAndFinished_OrderConditions_fail() {
        final int taskId = 25;
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int event2 = 3;
        final int conditionId2 = 23;
        final String bizId2 = "biz2";

        System.out.println("[---test---] test_startAndFinished_OrderConditions_fail userId: " + userId);

        // 开启
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(taskId, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        // 第一步写入
        TAddUserEventResponse addResp = addUserEvent(userId, channelId, event2, bizId2, false, ImmutableMap.<String, String>builder().put("type", "11").build(), false);
        testAddUserEventTaskResult(addResp, false, taskId, conditionId2, false, false, false, true, 0, 1, 1);
    }

    @Test
    public void test_startAndFinished_AnyConditions1_ok() {
        final int taskId = 26;
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int event1 = 1;
        final int conditionId1 = 24;
        final String bizId1 = "biz1";

        System.out.println("[---test---] test_startAndFinished_AnyConditions1_ok userId: " + userId);

        // 开启
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(taskId, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = new TUserTaskProgress();// = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        // 第一步写入
        TAddUserEventResponse addResp = addUserEvent(userId, channelId, event1, bizId1, false, ImmutableMap.<String, String>builder().put("type", "11").build(), true);
        testAddUserEventTaskResult(addResp, taskId, conditionId1, false, true, false, true, 0, 1, 1);
        long progressTime = System.currentTimeMillis();

        // 第一步读取
        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() &&
                        getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, initProgress.getTaskProgressId(), 1, true);
        validateConditionProgress(getProgress1, conditionId1, 1, 1,
                true, bizId1);
    }

    @Test
    public void test_startAndFinished_AnyConditions2_ok() {
        final int taskId = 26;
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int event1 = 1;
        final int conditionId1 = 24;
        final String bizId1 = "biz1";
        final int event2 = 3;
        final int conditionId2 = 25;
        final String bizId2 = "biz2";
        long progressTime = 0;

        System.out.println("[---test---] test_startAndFinished_AnyConditions2_ok userId: " + userId);

        // 开启
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(taskId, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = new TUserTaskProgress();// = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        // 第二步写入
        TAddUserEventResponse addResp = addUserEvent(userId, channelId, event2, bizId2, false, null, true);
        testAddUserEventTaskResult(addResp, taskId, conditionId2, false, true, false, true, 0, 1, 1);
        progressTime = System.currentTimeMillis();

        // 第二步读取
        TGetUserTaskProgressRequest getReq2 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp2 = taskCenterRemoteService.getUserTaskProgress(getReq2);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2 + " resp: " + getResp2,
                getResp2 != null && getResp2.isSuccess() && getResp2.getData() != null);

        TUserTaskProgress getProgress2 = getResp2.getData().get(getResp2.getData().size() - 1);

        validateProgress(getProgress2, initProgress.getTaskProgressId(), 1, true);
        validateConditionProgress(getProgress2, conditionId1, 0, 1,
                true, bizId1);
        validateConditionProgress(getProgress2, conditionId2, 1, 1,
                true, bizId2);

        // 完成读取
        TGetUserTaskProgressRequest getReq3 = new TGetUserTaskProgressRequest(taskId, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp3 = taskCenterRemoteService.getUserTaskProgress(getReq3);
        System.out.println("[---test---] finishedProgressResp: " + getResp3);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq3 + " resp: " + getResp3,
                getResp3 != null && getResp3.isSuccess() && getResp3.getData() != null);

        TUserTaskProgress getProgress3 = getResp3.getData().get(getResp3.getData().size() - 1);

        validateProgress(getProgress3, initProgress.getTaskProgressId(), 1, true);
        validateConditionProgress(getProgress3, conditionId1, 0, 1,
                false, bizId1);
        validateConditionProgress(getProgress3, conditionId2, 1, 1,
                true, bizId2);
    }

    @Test
    public void test_finish_ParentSubTask_Level3_ok() {
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int event1 = 1;
        final String bizId1 = "biz1";
        final int event2 = 3;
        final String bizId2 = "biz2";
        final int subTask1 = 27;
        final int subTask2 = 28;
        final int parentTask = 29;
        final int grandParentTask = 30;
        long progressTime = 0;

        System.out.println("[---test---] test_finish_ParentSubTask_Level3_ok userId: " + userId);

        // 第一步写入
        TAddUserEventResponse addResp1 = addUserEvent(userId, channelId, event1, bizId1, false, ImmutableMap.<String, String>builder().put("type", "11").build(), true);
        testAddUserEventTaskResult(addResp1, subTask1, 26, false, true, false, true, 0, 1, 1);
        testAddUserEventTaskResult(addResp1, parentTask, 28, false, false, false, true, 0, 1, 1);

        // 第二步写入
        TAddUserEventResponse addResp = addUserEvent(userId, channelId, event2, bizId2, false, null, true);
        testAddUserEventTaskResult(addResp, subTask2, 27, false, true, false, true, 0, 1, 1);
        testAddUserEventTaskResult(addResp, parentTask, 29, false, true, false, true, 0, 1, 1);
        testAddUserEventTaskResult(addResp, grandParentTask, 30, false, true, false, true, 0, 1, 1);

        progressTime = System.currentTimeMillis();

        // 读取子任务1
        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(subTask1, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        System.out.println("[---test---] finishedProgressResp: " + getResp1);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() && getResp1.getData() != null);
        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);
        validateProgress(getProgress1, 0, 1, true);
        validateConditionProgress(getProgress1, 26, 1, 1,
                true, bizId1);

        // 读取子任务2
        TGetUserTaskProgressRequest getReq2 = new TGetUserTaskProgressRequest(subTask2, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp2 = taskCenterRemoteService.getUserTaskProgress(getReq2);
        System.out.println("[---test---] finishedProgressResp: " + getResp2);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2 + " resp: " + getResp2,
                getResp2 != null && getResp2.isSuccess() && getResp2.getData() != null);
        TUserTaskProgress getProgress2 = getResp2.getData().get(getResp2.getData().size() - 1);
        validateProgress(getProgress2, 0, 1, true);
        validateConditionProgress(getProgress2, 27, 1, 1,
                true, bizId2);

        // 读取父任务
        TGetUserTaskProgressRequest getReq3 = new TGetUserTaskProgressRequest(parentTask, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp3 = taskCenterRemoteService.getUserTaskProgress(getReq3);
        System.out.println("[---test---] finishedProgressResp: " + getResp3);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq3 + " resp: " + getResp3,
                getResp3 != null && getResp3.isSuccess() && getResp3.getData() != null);
        TUserTaskProgress getProgress3 = getResp3.getData().get(getResp3.getData().size() - 1);
        validateProgress(getProgress3, 0, 2, true);
        validateConditionProgress(getProgress3, 28, 1, 1,
                true, null);
        validateConditionProgress(getProgress3, 29, 1, 1,
                true, null);

        // 读取爷爷任务
        TGetUserTaskProgressRequest getReq4 = new TGetUserTaskProgressRequest(grandParentTask, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp4 = taskCenterRemoteService.getUserTaskProgress(getReq4);
        System.out.println("[---test---] finishedProgressResp: " + getResp4);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq4 + " resp: " + getResp4,
                getResp4 != null && getResp4.isSuccess() && getResp4.getData() != null);
        TUserTaskProgress getProgress4 = getResp4.getData().get(getResp4.getData().size() - 1);
        validateProgress(getProgress4, 0, 1, true);
        validateConditionProgress(getProgress4, 30, 1, 1,
                true, null);
    }

    @Test
    public void test_finish_continuous_task_ok() {
        final int taskId = 48;
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final int conditionId1 = 59;
        final int event1 = 49;
        final String bizId1 = "biz1";
        long progressTime = 0;
        long eventTime = new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime();
        final long minuteInMs = 60 * 1000;
        Map<String, String> extInfo = ImmutableMap.<String, String>builder().put("timeField", "1").build();

        System.out.println("[---test---] test_finish_ParentSubTask_Level3_ok userId: " + userId);

        // 第一步写入
        TAddUserEventResponse addResp1 = addUserEvent(userId, channelId, event1, bizId1, false, eventTime, extInfo, true);
        testAddUserEventTaskResult(addResp1, taskId, conditionId1,
                false, false,
                false, false,
                0, 1, 3);

        progressTime = System.currentTimeMillis();

        // 第一步读取
        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(taskId, userId, channelId, eventTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() &&
                        getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, 0, 1, false);
        validateConditionProgress(getProgress1, conditionId1, 1, 3,
                false, bizId1);

        // 第二步写入
        eventTime = eventTime + 2 * minuteInMs;
        TAddUserEventResponse addResp2 = addUserEvent(userId, channelId, event1, bizId1, false, eventTime, extInfo, true);
        testAddUserEventTaskResult(addResp2, taskId, conditionId1, false, false,
                false, false,
                0, 1, 3);
        progressTime = System.currentTimeMillis();

        // 第二步读取
        TGetUserTaskProgressRequest getReq2 = new TGetUserTaskProgressRequest(taskId, userId, channelId, eventTime);
        TGetUserTaskProgressResponse getResp2 = taskCenterRemoteService.getUserTaskProgress(getReq2);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2 + " resp: " + getResp2,
                getResp2 != null && getResp2.isSuccess() && getResp2.getData() != null);

        TUserTaskProgress getProgress2 = getResp2.getData().get(getResp2.getData().size() - 1);

        validateProgress(getProgress2, 0, 1, false);
        validateConditionProgress(getProgress2, conditionId1, 1, 3,
                false, bizId1);

        // 第三步写入
        eventTime = eventTime - minuteInMs;
        TAddUserEventResponse addResp3 = addUserEvent(userId, channelId, event1, bizId1, false, eventTime, extInfo, true);
        testAddUserEventTaskResult(addResp3, taskId, conditionId1, false, true,
                false, true,
                0, 3, 3);
        progressTime = System.currentTimeMillis();

        // 第三步读取
        TGetUserTaskProgressRequest getReq3 = new TGetUserTaskProgressRequest(taskId, userId, channelId, eventTime);
        TGetUserTaskProgressResponse getResp3 = taskCenterRemoteService.getUserTaskProgress(getReq3);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq3 + " resp: " + getResp3,
                getResp3 != null && getResp3.isSuccess() && getResp3.getData() != null);

        TUserTaskProgress getProgress3 = getResp3.getData().get(getResp3.getData().size() - 1);

        validateProgress(getProgress3, 0, 1, true);
        Assert.assertTrue("invalid progress id, ", getProgress3.getTaskProgressId() > 0);
        validateConditionProgress(getProgress3, conditionId1, 3, 3,
                true, bizId1);
    }

    private void testAddUserEventTaskResult(TAddUserEventResponse addResp, int taskId, int conditionId,
                                            boolean expectProgressOldFinished, boolean expectProgressNewFinished,
                                            boolean expectConditionProgressOldFinished, boolean expectConditionProgressNewFinished,
                                            int expectConditionProgressOldValue, int expectConditionProgressNewValue,
                                            int expectConditionTargetValue) {
        testAddUserEventTaskResult(addResp, true, taskId, conditionId,
                expectProgressOldFinished, expectProgressNewFinished,
                expectConditionProgressOldFinished, expectConditionProgressNewFinished,
                expectConditionProgressOldValue, expectConditionProgressNewValue, expectConditionTargetValue);
    }

    private void testAddUserEventTaskResult(TAddUserEventResponse addResp, boolean expectTaskId, int taskId, int conditionId,
                                            boolean expectProgressOldFinished, boolean expectProgressNewFinished,
                                            boolean expectConditionProgressOldFinished, boolean expectConditionProgressNewFinished,
                                            int expectConditionProgressOldValue, int expectConditionProgressNewValue,
                                            int expectConditionTargetValue) {
        if (expectTaskId) {
            Assert.assertTrue("addUserEvent resp wrong, expect contain taskId " + taskId + ", resp: " + addResp,
                    addResp != null && addResp.isSuccess() &&
                            addResp.getData() != null &&
                            addResp.getData().getUserTaskProcessResultMap().containsKey(taskId));
            TUserTaskProcessResult addProgress1 = addResp.getData().getUserTaskProcessResultMap().get(taskId);
            Assert.assertNotNull("addUserEvent wrong, progress not null: " + addProgress1, addProgress1);
            Assert.assertEquals("addUserEvent wrong, taskId: " + addProgress1, taskId, addProgress1.getTaskId());
            if (expectProgressNewFinished) {
                Assert.assertTrue("addUserEvent wrong, taskProgressId > 0: " + addProgress1, addProgress1.getTaskProgressId() > 0);
            }
            Assert.assertEquals("addUserEvent wrong, isTaskProgressCompletedOldStatus: " + addProgress1, expectProgressOldFinished, addProgress1.isTaskProgressCompletedOldStatus());
            Assert.assertEquals("addUserEvent wrong, isTaskProgressCompletedNewStatus: " + addProgress1, expectProgressNewFinished, addProgress1.isTaskProgressCompletedNewStatus());
            if (expectProgressNewFinished) {
                Assert.assertTrue("addUserEvent wrong, getTaskProgressCompletedTime > 0: " + addProgress1, addProgress1.getTaskProgressCompletedTime() > 0);
            } else {
                Assert.assertEquals("addUserEvent wrong, getTaskProgressCompletedTime == 0: " + addProgress1, 0, addProgress1.getTaskProgressCompletedTime());
            }
            Assert.assertEquals("addUserEvent wrong, getTaskConditionId: " + addProgress1, conditionId, addProgress1.getTaskConditionId());
            Assert.assertEquals("addUserEvent wrong, isTaskConditionProgressOldFinishedStatus: " + addProgress1, expectConditionProgressOldFinished, addProgress1.isTaskConditionProgressOldFinishedStatus());
            Assert.assertEquals("addUserEvent wrong, isTaskConditionProgressNewFinishedStatus: " + addProgress1, expectConditionProgressNewFinished, addProgress1.isTaskConditionProgressNewFinishedStatus());
            Assert.assertEquals("addUserEvent wrong, getTaskConditionProgressOldValue: " + addProgress1, expectConditionProgressOldValue, addProgress1.getTaskConditionProgressOldValue());
            Assert.assertEquals("addUserEvent wrong, getTaskConditionProgressNewValue: " + addProgress1, expectConditionProgressNewValue, addProgress1.getTaskConditionProgressNewValue());
            Assert.assertEquals("addUserEvent wrong, getTaskConditionProgressTargetValue: " + addProgress1, expectConditionTargetValue, addProgress1.getTaskConditionProgressTargetValue());

        } else {
            Assert.assertTrue("addUserEvent resp wrong, expect not contain taskId " + taskId + ", resp: " + addResp,
                    addResp != null && addResp.isSuccess() &&
                            (addResp.getData() == null ||
                                    addResp.getData().getUserTaskProcessResultMap() == null ||
                                    !addResp.getData().getUserTaskProcessResultMap().containsKey(taskId)));
        }
    }

    private TAddUserEventResponse addUserEvent(long userId, int channelId, int eventId, String bizId, boolean rollback,
                                               Map<String, String> extInfo, boolean expectOk) {
        return addUserEvent(userId, channelId, eventId, bizId, rollback, 0, extInfo, expectOk);
    }

    private TAddUserEventResponse addUserEvent(long userId, int channelId, int eventId, String bizId, boolean rollback,
                                               long eventTime, Map<String, String> extInfo, boolean expectOk) {
        TUserEvent ue = new TUserEvent();
        ue.setUserId(userId);
        ue.setChannelId(channelId);
        ue.setEventId(eventId);
        ue.setBizId(bizId);
        ue.setEventTime(eventTime);
        ue.setTimestamp(System.currentTimeMillis());
        ue.setRollbackMsg(rollback);
        ue.setExtInfo(extInfo);
        if (rollback) {
            ue.setStatus(TUserEventStatusEnum.CANCEL);
        } else {
            ue.setStatus(TUserEventStatusEnum.NORMAL);
        }
        TAddUserEventResponse addResp = taskCenterRemoteService.addUserEvent(new TAddUserEventRequest(ue));
        if (expectOk) {
            Assert.assertTrue("addUserEvent resp wrong, expect successful resp: " + addResp,
                    addResp != null && addResp.isSuccess() && addResp.getData() != null);
        }
        return addResp;
    }

    private void validateConditionProgress(TUserTaskProgress getProgress, int conditionId,
                                           int expectConditionProgressValue, int expectConditionProgressTargetValue,
                                           boolean expectedConditionProgressFinished, String expectedConditionProgressBizId) {
        Assert.assertNotNull("conditionProgressMap wrong: not null", getProgress);
        TUserTaskConditionProgress cp1 = getProgress.getConditionProgressMap().get(conditionId);
        if (expectConditionProgressValue == 0) {
            Assert.assertTrue("conditionProgress wrong: should be null or 0", cp1 == null || cp1.getCurrentValue() == 0);
        } else {
            Assert.assertNotNull("conditionProgress wrong: not null", cp1);
            Assert.assertEquals("conditionProgress wrong: currentValue", expectConditionProgressValue, cp1.getCurrentValue());
            Assert.assertEquals("conditionProgress wrong: targetValue", expectConditionProgressTargetValue, cp1.getTargetValue());
            Assert.assertEquals("conditionProgress wrong: isFinished", expectedConditionProgressFinished, cp1.isFinished());
            if (expectedConditionProgressBizId != null) {
                Assert.assertTrue("conditionProgress wrong: contain bizId", cp1.getRelatedBizRecordMap() != null && cp1.getRelatedBizRecordMap().containsKey(expectedConditionProgressBizId));
            }
        }
    }

    private void validateProgress(TUserTaskProgress getProgress,
                                  long expectedProgressId, int expectConditionProgressCount,
                                  boolean expectProgressFinished) {
        System.out.println("[---test---] getProgress: " + getProgress);
        if (expectedProgressId > 0) {
            Assert.assertEquals("progress not equal: id", expectedProgressId, getProgress.getTaskProgressId());
        }
        Assert.assertEquals("progress wrong: finished", expectProgressFinished, getProgress.isFinished());
        int count = getProgress.getConditionProgressMap() != null ? getProgress.getConditionProgressMap().size() : 0;
        Assert.assertEquals("progress wrong: conditionProgressMap count", expectConditionProgressCount, count);
        if (getProgress.isFinished()) {
            Assert.assertTrue("progress wrong: finishedTime", getProgress.getFinishedTime() > 0);
        } else {
            Assert.assertEquals("progress wrong: finishedTime", 0, getProgress.getFinishedTime());
        }
    }

    @Test
    public void test_calcPeriod() {
        Calendar startTime = Calendar.getInstance();
        startTime.set(2020, Calendar.JANUARY, 1, 10, 0, 0);
        startTime.set(Calendar.MILLISECOND, 0);
        Calendar endTime = (Calendar)startTime.clone();
        endTime.add(Calendar.YEAR, 3);

        Calendar now = (Calendar)startTime.clone();
        now.add(Calendar.YEAR, 1);
        now.add(Calendar.MONTH, 1);
        now.add(Calendar.DATE, 1);
        now.add(Calendar.HOUR, 1);
        now.add(Calendar.MINUTE, 1);
        now.add(Calendar.SECOND, 1); // 2021-2-2 11:01:01

        Task t = new Task();
        t.setStartTime(startTime.getTime());
        t.setEndTime(endTime.getTime());

        System.out.println("startTime: " + startTime.getTime());
        System.out.println("endTime: " + endTime.getTime());
        System.out.println("now: " + now.getTime());
        System.out.println("first day of week: " + Calendar.getInstance().getFirstDayOfWeek());

        Date start, end;

        t.setRepeatablePeriodType(TaskPeriodTypeEnum.NONE);
        t.setRepeatableCountInPeriod(1);
        t.setRepeatableTotalCount(1);
        start = taskBiz.calculateTaskThisPeriodStartTime(t, now.getTimeInMillis());
        end = taskBiz.calculateTaskThisPeriodEndTime(t, now.getTimeInMillis());
        Assert.assertEquals("开始时间 ONCE", startTime.getTime(), start);
        Assert.assertEquals("结束时间 ONCE", endTime.getTime(), end);
        System.out.println("ONCE start: " + start);
        System.out.println("ONCE end: " + end);

        t.setRepeatablePeriodType(TaskPeriodTypeEnum.DAY);
        start = taskBiz.calculateTaskThisPeriodStartTime(t, now.getTimeInMillis());
        end = taskBiz.calculateTaskThisPeriodEndTime(t, now.getTimeInMillis());
        Calendar es = Calendar.getInstance();
        es.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DATE), 0, 0, 0);
        es.set(Calendar.MILLISECOND, 0);
        Calendar ee = (Calendar)es.clone();
        ee.add(Calendar.DATE, 1);
        Assert.assertEquals("开始时间 DAY", es.getTime(), start);
        Assert.assertEquals("结束时间 DAY", ee.getTime(), end);
        System.out.println("DAY start: " + start);
        System.out.println("DAY end: " + end);

        t.setRepeatablePeriodType(TaskPeriodTypeEnum.WEEK);
        start = taskBiz.calculateTaskThisPeriodStartTime(t, now.getTimeInMillis());
        end = taskBiz.calculateTaskThisPeriodEndTime(t, now.getTimeInMillis());
        es = Calendar.getInstance();
        es.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DATE), 0, 0, 0);
        es.set(Calendar.MILLISECOND, 0);
        es.add(Calendar.DAY_OF_WEEK, -(now.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY));
        ee = (Calendar)es.clone();
        ee.add(Calendar.WEEK_OF_MONTH, 1);
        Assert.assertEquals("开始时间 WEEK", es.getTime(), start);
        Assert.assertEquals("结束时间 WEEK", ee.getTime(), end);
        System.out.println("WEEK start: " + start);
        System.out.println("WEEK end: " + end);

        t.setRepeatablePeriodType(TaskPeriodTypeEnum.MONTH);
        start = taskBiz.calculateTaskThisPeriodStartTime(t, now.getTimeInMillis());
        end = taskBiz.calculateTaskThisPeriodEndTime(t, now.getTimeInMillis());
        es = Calendar.getInstance();
        es.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), 1, 0, 0, 0);
        es.set(Calendar.MILLISECOND, 0);
        ee = (Calendar)es.clone();
        ee.add(Calendar.MONTH, 1);
        Assert.assertEquals("开始时间 MONTH", es.getTime(), start);
        Assert.assertEquals("结束时间 MONTH", ee.getTime(), end);
        System.out.println("MONTH start: " + start);
        System.out.println("MONTH end: " + end);

        t.setRepeatablePeriodType(TaskPeriodTypeEnum.YEAR);
        start = taskBiz.calculateTaskThisPeriodStartTime(t, now.getTimeInMillis());
        end = taskBiz.calculateTaskThisPeriodEndTime(t, now.getTimeInMillis());
        es = Calendar.getInstance();
        es.set(now.get(Calendar.YEAR), Calendar.JANUARY, 1, 0, 0, 0);
        es.set(Calendar.MILLISECOND, 0);
        ee = (Calendar)es.clone();
        ee.add(Calendar.YEAR, 1);
        Assert.assertEquals("开始时间 YEAR", es.getTime(), start);
        Assert.assertEquals("结束时间 YEAR", ee.getTime(), end);
        System.out.println("YEAR start: " + start);
        System.out.println("YEAR end: " + end);
    }
}
