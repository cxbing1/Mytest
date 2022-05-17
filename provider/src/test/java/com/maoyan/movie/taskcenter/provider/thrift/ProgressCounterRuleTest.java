package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.TAddUserEventResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressResponse;
import com.maoyan.movie.taskcenter.provider.utils.TimeUtils;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 测试进度计数规则
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class ProgressCounterRuleTest extends TaskCenterTestBase {

    private static final Map<String, String> EXTPARAM_TICKET_NONE = ImmutableMap.<String, String>builder().build();
    private static final Map<String, String> EXTPARAM_TICKET_1 = ImmutableMap.<String, String>builder().put("ticketNum", "1").build();
    private static final Map<String, String> EXTPARAM_TICKET_2 = ImmutableMap.<String, String>builder().put("ticketNum", "2").build();
    private static final Map<String, String> EXTPARAM_TICKET_3 = ImmutableMap.<String, String>builder().put("ticketNum", "3").build();

    private static class TaskParam {
        private final int taskId;
        private final int channelId;
        private List<Integer> conditionIds = null;
        private final int event;
        private long eventTime;
        private boolean rollback;

        private TaskParam(int taskId, int channelId, int event, long eventTime, boolean rollback) {
            this.taskId = taskId;
            this.channelId = channelId;
            this.conditionIds = null;
            this.event = event;
            this.eventTime = eventTime;
            this.rollback = rollback;
        }

        public void setConditionIds(List<Integer> conditionIds) {
            this.conditionIds = conditionIds;
        }

        public int getTaskId() {
            return taskId;
        }

        public int getChannelId() {
            return channelId;
        }

        public int getConditionId(int conditionIndex) {
            return conditionIds.get(conditionIndex - 1);
        }

        public int getEvent() {
            return event;
        }

        public long getEventTime() {
            return eventTime;
        }

        public boolean isRollback() {
            return rollback;
        }
    }

    private TaskParam createParam(int taskId, int channelId, int event, String eventTime, boolean rollback) {
        TaskParam param = null;
        try {
            param = new TaskParam(
                    taskId, channelId, event,
                    TimeUtils.parseDate(eventTime).getTime(),
                    rollback
            );
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        param.setConditionIds(getTaskConditionIds(taskId));
        return param;
    }

    @Test
    public void test_t1_1_success() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(503, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_1, true,
                0, 1, false, true,
                false, true);
    }

    @Test
    public void test_t1_2_success() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(503, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_2, true,
                0, 1, false, true,
                false, true);
    }

    @Test
    public void test_t2_1_1_success() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(504, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_1, true,
                0, 1, false, false,
                false, false);
        testTaskStep(p, userId, "biz2", 1, EXTPARAM_TICKET_1, true,
                1, 2, false, true,
                false, true);
    }

    @Test
    public void test_t2_2_success() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(504, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_2, true,
                0, 2, false, true,
                false, true);
    }

    @Test
    public void test_t3_1_1_1_success() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(505, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_1, true,
                0, 1, false, false,
                false, false);
        testTaskStep(p, userId, "biz2", 1, EXTPARAM_TICKET_1, true,
                1, 2, false, false,
                false, false);
        testTaskStep(p, userId, "biz3", 1, EXTPARAM_TICKET_1, true,
                2, 3, false, true,
                false, true);
    }

    @Test
    public void test_t3_1_2_success() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(505, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_1, true,
                0, 1, false, false,
                false, false);
        testTaskStep(p, userId, "biz2", 1, EXTPARAM_TICKET_2, true,
                1, 3, false, true,
                false, true);
    }

    @Test
    public void test_t3_2_1_success() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(505, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_2, true,
                0, 2, false, false,
                false, false);
        testTaskStep(p, userId, "biz2", 1, EXTPARAM_TICKET_1, true,
                2, 3, false, true,
                false, true);
    }

    @Test
    public void test_t3_3_success() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(505, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_3, true,
                0, 3, false, true,
                false, true);
    }

    @Test
    public void test_missingExtValue_t1_workingTo_1of1() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(503, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_NONE, true,
                0, 1, false, true,
                false, true);
    }

    @Test
    public void test_missingExtValue_t2_workingTo_1of2() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(504, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 1, EXTPARAM_TICKET_NONE, true,
                0, 1, false, false,
                false, false);
    }

    @Test
    public void test_missingExtValue_t3_workingTo_2of3() {
        final long userId = System.currentTimeMillis();
        TaskParam p = createParam(505, 1, 67, "2021-12-07 14:00:00", false);
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(p, userId, "biz1", 2, 1, EXTPARAM_TICKET_NONE, true,
                0, 2, false, false,
                false, false);
    }

    private void testTaskStep(final TaskParam taskParam, long userId,
                              String bizId, int conditionIndex, Map<String, String> extParam,
                              boolean expectAddOk,
                              int expectConditionValueOld, int expectConditionValue,
                              boolean expectConditionFinishedOld, boolean expectConditionFinished,
                              boolean expectFinishedOld, boolean expectFinished) {
        testTaskStep(taskParam, userId, bizId, 1, conditionIndex, extParam, expectAddOk,
                expectConditionValueOld, expectConditionValue,
                expectConditionFinishedOld, expectConditionFinished,
                expectFinishedOld, expectFinished);
    }

    private void testTaskStep(final TaskParam taskParam, long userId,
                              String bizId, long valueCount, int conditionIndex, Map<String, String> extParam,
                              boolean expectAddOk,
                              int expectConditionValueOld, int expectConditionValue,
                              boolean expectConditionFinishedOld, boolean expectConditionFinished,
                              boolean expectFinishedOld, boolean expectFinished) {
        long eventTime = taskParam.getEventTime();
        TAddUserEventResponse addResp1 = addUserEvent(userId, taskParam.getChannelId(),
                taskParam.getEvent(), bizId, valueCount, taskParam.isRollback(),
                eventTime, extParam, expectAddOk);
        testAddUserEventTaskResult(addResp1,
                expectAddOk,
                taskParam.getTaskId(),
                taskParam.getConditionId(conditionIndex),
                expectFinishedOld,
                expectFinished,
                expectConditionFinishedOld,
                expectConditionFinished,
                expectConditionValueOld,
                expectConditionValue,
                0);

        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(taskParam.getTaskId(), userId,
                taskParam.getChannelId(), eventTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess());

        if (expectAddOk || (getResp1.getData() != null && getResp1.getData().size() > 0)) {
            if (expectAddOk) {
                Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                        getResp1.getData() != null && getResp1.getData().size() > 0);
            }

            TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

            validateProgress(getProgress1, 0, 0, expectFinished);
            validateConditionProgress(getProgress1, taskParam.getConditionId(conditionIndex), expectConditionValue, 0,
                    expectConditionFinished, taskParam.event, expectAddOk ? bizId : null);
        }
    }
}
