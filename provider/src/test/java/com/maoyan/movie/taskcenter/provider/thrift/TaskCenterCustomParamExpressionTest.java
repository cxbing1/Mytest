package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.collect.Maps;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.TAddUserEventResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressResponse;
import java.util.Map;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Author wuwenliang
 * @Date 2020/9/2 上午11:21
 * @Email wuwenliang02@maoyan.com
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class TaskCenterCustomParamExpressionTest extends TaskCenterTestBase {

    private static final int _IN_TASK_ID = 52;

    private static final int _IDEMPOTENCE_TASK_ID = 65;

    class ExpressionTaskInfo {
        private int taskId;
        private int conditionId;
        private int eventId;

        public ExpressionTaskInfo(int taskId, int conditionId, int eventId) {
            this.taskId = taskId;
            this.conditionId = conditionId;
            this.eventId = eventId;
        }

        public int getTaskId() {
            return taskId;
        }

        public int getConditionId() {
            return conditionId;
        }

        public int getEventId() {
            return eventId;
        }
    }

    @Test
    public void test_score_in_5_8() {
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final long eventTime = System.currentTimeMillis();
        final Map<String,String> extInfo = Maps.newHashMap();
        extInfo.put("score", "8");
        System.out.println("[---test---] userId: " + userId);

        ExpressionTaskInfo score = new ExpressionTaskInfo(_IN_TASK_ID, 124, 2);

        testTaskStep(score, userId, channelId, "biz1", eventTime, extInfo);
    }

    @Test
    public void test_idempotence_same_twice() {
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final long eventTime = System.currentTimeMillis();
        final Map<String,String> extInfo = Maps.newHashMap();
        extInfo.put("subjectId", "123");
        System.out.println("[---test---] userId: " + userId);

        ExpressionTaskInfo score = new ExpressionTaskInfo(_IDEMPOTENCE_TASK_ID, 151, 2);

        testTaskStep(score, userId, channelId, "biz1", eventTime, extInfo);

        final long secondEventTime = System.currentTimeMillis();
        testTaskStepFailedAfterSuccess(score, userId, channelId, "biz1", "biz2", secondEventTime, extInfo);
    }

    @Test
    public void test_idempotence_different_twice() {
        final long userId = System.currentTimeMillis();
        final int channelId = 1;
        final long eventTime = System.currentTimeMillis();
        final Map<String,String> extInfo = Maps.newHashMap();
        extInfo.put("subjectId", "123");
        System.out.println("[---test---] userId: " + userId);

        ExpressionTaskInfo score = new ExpressionTaskInfo(_IDEMPOTENCE_TASK_ID, 151, 2);

        testTaskStep(score, userId, channelId, "biz1", eventTime, extInfo);

        final long secondEventTime = System.currentTimeMillis();
        extInfo.put("subjectId", "124");
        testTaskStep(score, userId, channelId, "biz2", secondEventTime, extInfo);
    }

    private void testTaskStep(ExpressionTaskInfo taskInfo, long userId, int channelId, String bizId, long eventTime,
                              Map<String, String> extInfo) {
        TAddUserEventResponse addResponse = addUserEvent(userId, channelId, taskInfo.eventId, bizId, false,
                eventTime, extInfo, true);
        testAddUserEventTaskResult(addResponse,
                true,
                taskInfo.taskId,
                taskInfo.conditionId,
                false,
                true,
                false,
                true,
                0,
                1,
                1);

        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(taskInfo.getTaskId(), userId, channelId,
                eventTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess());
        Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, 0, 1, true);
        validateConditionProgress(getProgress1, taskInfo.getConditionId(), 1, 1,
                true, taskInfo.getEventId(), bizId);
    }

    private void testTaskStepFailedAfterSuccess(ExpressionTaskInfo taskInfo, long userId, int channelId, String successBizId, String bizId, long eventTime,
                              Map<String, String> extInfo) {
        TAddUserEventResponse addResponse = addUserEvent(userId, channelId, taskInfo.eventId, bizId, false,
                eventTime, extInfo, true);
        testAddUserEventTaskResult(addResponse,
                false,
                taskInfo.taskId,
                taskInfo.conditionId,
                false,
                false,
                false,
                false,
                0,
                0,
                0);

        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(taskInfo.getTaskId(), userId, channelId,
                eventTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess());
        Assert.assertTrue("getUserTaskProgress failed, should contain empty task progress, req: " + getReq1 + " resp: " + getResp1,
                getResp1.getData() != null && getResp1.getData().size() == 1);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, 0, 1, true);
        validateConditionProgress(getProgress1, taskInfo.getConditionId(), 1, 1,
                true, taskInfo.getEventId(), successBizId);
    }
}
