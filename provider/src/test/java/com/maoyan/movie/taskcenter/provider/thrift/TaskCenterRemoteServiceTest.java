package com.maoyan.movie.taskcenter.provider.thrift;


import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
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

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class })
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

        System.out.println("[---test---] " + resp);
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
    public void test_startUserTaskProgress_OnceTask() {
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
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

        Assert.assertEquals("progress not equal: id", initProgress.getId(), firstGetProgress.getId());
        Assert.assertEquals("progress not equal: createdTime", initProgress.getCreatedTime() / 1000, firstGetProgress.getCreatedTime() / 1000);
        Assert.assertEquals("progress not equal: finished", initProgress.isFinished(), firstGetProgress.isFinished());
        int initSize = initProgress.getConditionProgressMap() != null ? initProgress.getConditionProgressMap().size() : 0;
        int firstSize = firstGetProgress.getConditionProgressMap() != null ? firstGetProgress.getConditionProgressMap().size() : 0;
        Assert.assertEquals("progress not equal: conditionProgressMap count", initSize, firstSize);
        Assert.assertEquals("progress not equal: finishedTime", initProgress.getFinishedTime() / 1000, firstGetProgress.getFinishedTime() / 1000);
    }

    @Test
    public void test_startAndFinished_OnceTask() {
        final long userId = 9999L;//System.currentTimeMillis();
        final int channelId = 1;
        final int event1 = 1;
        final int conditionId1 = 19;
        final String bizId1 = "biz1";
        final int event2 = 3;
        final int conditionId2 = 20;
        final String bizId2 = "biz2";

        // 开启
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(TASK_ID, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = new TUserTaskProgress();// = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        // 第一步写入
        testAddUserEvent(TASK_ID, userId, channelId, event1, conditionId1, bizId1, false,
                ImmutableMap.<String, String>builder().put("type", "11").build(),
                false, false,
                false, true,
                0, 1,
                1);
        long progressTime = System.currentTimeMillis();

        // 第一步读取
        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(TASK_ID, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() &&
                        getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, initProgress.getId(), 1, false);
        validateConditionProgress(getProgress1, conditionId1, 1, 1,
                true, bizId1);

        // 第二步写入
        testAddUserEvent(TASK_ID, userId, channelId, event2, conditionId2, bizId2, false,
                null,
                false, true,
                false, true,
                0, 1,
                1);
        progressTime = System.currentTimeMillis();

        // 第二步读取
        TGetUserTaskProgressRequest getReq2 = new TGetUserTaskProgressRequest(TASK_ID, userId, channelId, progressTime);
        TGetUserTaskProgressResponse getResp2 = taskCenterRemoteService.getUserTaskProgress(getReq2);
        Assert.assertTrue("getUserTaskProgress failed, should not be empty, req: " + getReq2 + " resp: " + getResp2,
                getResp2 != null && getResp2.isSuccess() && getResp2.getData() != null);

        TUserTaskProgress getProgress2 = getResp2.getData().get(getResp2.getData().size() - 1);

        validateProgress(getProgress2, initProgress.getId(), 2, true);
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

        validateProgress(getProgress3, initProgress.getId(), 2, true);
        validateConditionProgress(getProgress3, conditionId1, 1, 1,
                true, bizId1);
        validateConditionProgress(getProgress3, conditionId2, 1, 1,
                true, bizId2);
    }

    private void testAddUserEvent(int taskId, long userId, int channelId,
                                  int event, int conditionId, String bizId, boolean rollback, Map<String, String> extInfo,
                                  boolean expectProgressOldFinished, boolean expectProgressNewFinished,
                                  boolean expectConditionProgressOldFinished, boolean expectConditionProgressNewFinished,
                                  int expectConditionProgressOldValue, int expectConditionProgressNewValue,
                                  int expectConditionTargetValue) {
        TUserEvent ue1 = new TUserEvent();
        ue1.setUserId(userId);
        ue1.setChannelId(channelId);
        ue1.setEventId(event);
        ue1.setBizId(bizId);
        ue1.setTimestamp(System.currentTimeMillis());
        ue1.setRollbackMsg(rollback);
        ue1.setExtInfo(extInfo);
        TAddUserEventResponse addResp1 = taskCenterRemoteService.addUserEvent(new TAddUserEventRequest(ue1));

        Assert.assertTrue("addUserEvent resp wrong, resp: " + addResp1,
                addResp1 != null && addResp1.isSuccess() &&
                        addResp1.getData() != null &&
                        addResp1.getData().getTaskIdList().contains(taskId));
        TUserTaskProcessResult addProgress1 = addResp1.getData().getUserTaskProcessResultMap().get(taskId);
        Assert.assertNotNull("addUserEvent wrong, progress not null: " + addProgress1, addProgress1);
        Assert.assertEquals("addUserEvent wrong, taskId: " + addProgress1, taskId, addProgress1.getTaskId());
        Assert.assertTrue("addUserEvent wrong, taskProgressId > 0: " + addProgress1, addProgress1.getTaskProgressId() > 0);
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
    }

    private void validateConditionProgress(TUserTaskProgress getProgress, int conditionId,
                                           int expectConditionProgressValue, int expectConditionProgressTargetValue,
                                           boolean expectedConditionProgressFinished, String expectedConditionProgressBizId) {
        Assert.assertNotNull("conditionProgressMap wrong: not null", getProgress);
        TUserTaskConditionProgress cp1 = getProgress.getConditionProgressMap().get(conditionId);
        Assert.assertNotNull("conditionProgress wrong: not null", cp1);
        Assert.assertEquals("conditionProgress wrong: currentValue", expectConditionProgressValue, cp1.getCurrentValue());
        Assert.assertEquals("conditionProgress wrong: targetValue", expectConditionProgressTargetValue, cp1.getTargetValue());
        Assert.assertEquals("conditionProgress wrong: isFinished", expectedConditionProgressFinished, cp1.isFinished());
        if (expectedConditionProgressBizId != null) {
            Assert.assertTrue("conditionProgress wrong: contain bizId", cp1.getRelatedBizRecordMap() != null && cp1.getRelatedBizRecordMap().containsKey(expectedConditionProgressBizId));
        }
    }

    private void validateProgress(TUserTaskProgress getProgress,
                                  int expectedProgressId, int expectConditionProgressCount,
                                  boolean expectProgressFinished) {
        System.out.println("[---test---] getProgress: " + getProgress);
        if (expectedProgressId > 0) {
            Assert.assertEquals("progress not equal: id", expectedProgressId, getProgress.getId());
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

        t.setRepeatablePeriodType(TaskPeriodTypeEnum.ONCE);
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
