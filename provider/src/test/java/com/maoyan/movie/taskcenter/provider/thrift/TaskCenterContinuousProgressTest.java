package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.TAddUserEventResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressResponse;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Date;
import java.util.Map;

/**
 * @author yangying14
 * @since 2020-07-29
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class TaskCenterContinuousProgressTest extends TaskCenterTestBase {

    // 测试任务，ID=48
    private static final ContinuousTaskParam testTaskParam48 = new ContinuousTaskParam(
            48, 
            1, 
            59, 
            49, 
            new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime(),
            60L * 1000, 
            ImmutableMap.<String, String>builder().put("timeField", "1").build());

    private static class ContinuousTaskParam {
        private final int taskId;
        private final int channelId;
        private final int conditionId1;
        private final int event1;
        private long eventTime;
        private final long singlePeriod;
        private final Map<String, String> extInfo;

        private ContinuousTaskParam(int taskId, int channelId, int conditionId1, int event1, long eventTime, long singlePeriod, Map<String, String> extInfo) {
            this.taskId = taskId;
            this.channelId = channelId;
            this.conditionId1 = conditionId1;
            this.event1 = event1;
            this.eventTime = eventTime;
            this.singlePeriod = singlePeriod;
            this.extInfo = extInfo;
        }

        public int getTaskId() {
            return taskId;
        }

        public int getChannelId() {
            return channelId;
        }

        public int getConditionId1() {
            return conditionId1;
        }

        public int getEvent1() {
            return event1;
        }

        public long getEventTime() {
            return eventTime;
        }

        public long getSinglePeriod() {
            return singlePeriod;
        }

        public Map<String, String> getExtInfo() {
            return extInfo;
        }

        public void setEventTime(long eventTime) {
            this.eventTime = eventTime;
        }
    }

    @Test
    public void test_finish_continuous_task_order_ok_1_2_3() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + System.currentTimeMillis());

        // 第一步写入
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);

        // 第二步写入
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);

        // 第三步写入
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_1_3_2() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        // 第一步写入
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);

        // 第二步写入
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 1, false);

        // 第三步写入
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_3_2_1() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        // 第一步写入
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 1, false);

        // 第二步写入
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);

        // 第三步写入
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_3_1_2() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        // 第一步写入
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 1, false);

        // 第二步写入
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);

        // 第三步写入
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_2_1_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        // 第一步写入
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 1, false);

        // 第二步写入
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 2, false);

        // 第三步写入
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_2_3_1() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        // 第一步写入
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 1, false);

        // 第二步写入
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 2, false);

        // 第三步写入
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_1_1_2_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        // 第一步写入
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);

        // 第二步写入
        testTaskStep(testTaskParam48, userId, "biz1", 1, false, 1, false);

        // 第三步写入
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);

        // 第三步写入
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_1_2_3_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);

        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);

        testTaskStep(testTaskParam48, userId, "biz3", 3, false, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_1_2_3_2() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);

        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);

        testTaskStep(testTaskParam48, userId, "biz2", 2, false, 3, true);
    }

    @Test
    public void test_finish_continuous_task_order_ok_1_2_3_2_2r() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);

        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);

        testTaskStep(testTaskParam48, userId, "biz2", 2, false, 3, true);

        testTaskStep(testTaskParam48, userId, "biz2", 4, false, 0, false);
    }

    private void testTaskStep(final ContinuousTaskParam continuousTaskParam, long userId, String bizId,
                              int step,
                              boolean expectAddOk,
                              int expectConditionValue, boolean expectFinished) {
        long eventTime = continuousTaskParam.getEventTime() + (step - 1) * continuousTaskParam.getSinglePeriod();
        TAddUserEventResponse addResp1 = addUserEvent(userId, continuousTaskParam.getChannelId(), 
                continuousTaskParam.getEvent1(), bizId, false,
                eventTime, continuousTaskParam.getExtInfo(), expectAddOk);
        if (expectAddOk) {
            testAddUserEventTaskResult(addResp1, continuousTaskParam.getTaskId(), continuousTaskParam.getConditionId1(),
                    false, expectFinished,
                    false, expectFinished,
                    0, expectConditionValue, 3);
        }

        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(continuousTaskParam.getTaskId(), userId, 
                continuousTaskParam.getChannelId(), eventTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess() &&
                        getResp1.getData() != null && getResp1.getData().size() > 0);

        TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

        validateProgress(getProgress1, 0, 1, expectFinished);
        validateConditionProgress(getProgress1, continuousTaskParam.getConditionId1(), expectConditionValue, 3,
                expectFinished, bizId);
    }
}
