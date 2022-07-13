package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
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

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 测试回滚规则，不包括普通回滚
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class RollbackRuleTest extends TaskCenterTestBase {

    private static final List<Map<String, String>> EXTPARAM_SPAM_NONE = Lists.newArrayList(
            ImmutableMap.<String, String>builder().put("spamReason", "").put("score", "9").build()
    );
    private static final List<Map<String, String>> EXTPARAM_SPAM_REAL = Lists.newArrayList(
            ImmutableMap.<String, String>builder().put("spamReason", "RealSpam").put("score", "9").build()
    );
    private static final List<Map<String, String>> EXTPARAM_SPAM_FAKE = Lists.newArrayList(
            ImmutableMap.<String, String>builder().put("spamReason", "UserLevelRule").put("score", "9").build()
    );

    private static final TaskParam testParamTask492_ok = new TaskParam(
            492,
            1,
            new int[]{826},
            28,
            new Date(2021 - 1900, Calendar.DECEMBER, 7, 14, 0, 0).getTime(),
            false,
            EXTPARAM_SPAM_NONE
    );

    private static final TaskParam testParamTask492_realRollback = new TaskParam(
            492,
            1,
            new int[]{826},
            28,
            new Date(2021 - 1900, Calendar.DECEMBER, 7, 14, 0, 0).getTime(),
            true,
            EXTPARAM_SPAM_REAL
    );

    private static final TaskParam testParamTask492_fakeRollback = new TaskParam(
            492,
            1,
            new int[]{826},
            28,
            new Date(2021 - 1900, Calendar.DECEMBER, 7, 14, 0, 0).getTime(),
            true,
            EXTPARAM_SPAM_FAKE
    );

    private static final TaskParam testParamTask493_ok = new TaskParam(
            493,
            1,
            new int[]{827},
            28,
            new Date(2021 - 1900, Calendar.DECEMBER, 7, 14, 0, 0).getTime(),
            false,
            EXTPARAM_SPAM_NONE
    );

    private static final TaskParam testParamTask493_realRollback = new TaskParam(
            493,
            1,
            new int[]{827},
            28,
            new Date(2021 - 1900, Calendar.DECEMBER, 7, 14, 0, 0).getTime(),
            true,
            EXTPARAM_SPAM_REAL
    );

    private static final TaskParam testParamTask493_fakeRollback = new TaskParam(
            493,
            1,
            new int[]{827},
            28,
            new Date(2021 - 1900, Calendar.DECEMBER, 7, 14, 0, 0).getTime(),
            true,
            EXTPARAM_SPAM_FAKE
    );


    private static final TaskParam testParamTask494_realRollback = new TaskParam(
            494,
            1,
            new int[]{828},
            28,
            new Date(2021 - 1900, Calendar.DECEMBER, 7, 14, 0, 0).getTime(),
            true,
            EXTPARAM_SPAM_REAL
    );

    private static final TaskParam testParamTask494_fakeRollback = new TaskParam(
            494,
            1,
            new int[]{828},
            28,
            new Date(2021 - 1900, Calendar.DECEMBER, 7, 14, 0, 0).getTime(),
            true,
            EXTPARAM_SPAM_FAKE
    );

    private static class TaskParam {
        private final int taskId;
        private final int channelId;
        private int[] conditionIds = null;
        private final int event;
        private long eventTime;
        private boolean rollback;
        private List<Map<String, String>> extInfoList = null;

        private TaskParam(int taskId, int channelId, int[] conditionIds, int event, long eventTime, boolean rollback, List<Map<String, String>> extInfoList) {
            this.taskId = taskId;
            this.channelId = channelId;
            this.conditionIds = conditionIds;
            this.event = event;
            this.eventTime = eventTime;
            this.rollback = rollback;
            this.extInfoList = extInfoList;
        }

        public int getTaskId() {
            return taskId;
        }

        public int getChannelId() {
            return channelId;
        }

        public int getConditionId(int conditionIndex) {
            return conditionIds[conditionIndex - 1];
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

        public Map<String, String> getExtInfo(int conditionIndex) {
            return extInfoList.get(conditionIndex - 1);
        }
    }

    @Test
    public void test_pre_check_normal() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testParamTask492_ok, userId, "biz1", 1, true,
                0, 1, false, false,
                false, false);
        testTaskStep(testParamTask492_ok, userId, "biz2", 1, true,
                1, 2, false, true,
                false, true);
    }

    @Test
    public void test_rule_not_hit_without_other_param_rule() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testParamTask492_realRollback, userId, "biz1", 1, false,
                0, 0, false, false,
                false, false);
    }

    @Test
    public void test_rule_not_hit_with_other_param_rule() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testParamTask493_realRollback, userId, "biz1", 1, false,
                0, 0, false, false,
                false, false);
        testTaskStep(testParamTask493_ok, userId, "biz1", 1, true,
                0, 1, false, false,
                false, false);
        testTaskStep(testParamTask493_realRollback, userId, "biz1", 1, true,
                1, 0, false, false,
                false, false);
    }

    @Test
    public void test_rule_hit_not_rollback() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testParamTask492_fakeRollback, userId, "biz1", 1, true,
                0, 1, false, false,
                false, false);
        testTaskStep(testParamTask492_fakeRollback, userId, "biz2", 1, true,
                1, 2, false, true,
                false, true);
    }

    @Test
    public void test_rule_hit_rollback() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        // 回滚匹配的，什么都没有
        testTaskStep(testParamTask494_realRollback, userId, "biz1", 1, false,
                0, 0, false, false,
                false, false);
        // 回滚不匹配的，递增
        testTaskStep(testParamTask494_fakeRollback, userId, "biz1", 1, true,
                0, 1, false, false,
                false, false);

        // 回滚匹配的，递减
        testTaskStep(testParamTask494_realRollback, userId, "biz1", 1, true,
                1, 0, false, false,
                false, false);

        // 回滚不匹配的，递增1
        testTaskStep(testParamTask494_fakeRollback, userId, "biz1", 1, true,
                0, 1, false, false,
                false, false);

        // 回滚不匹配的，递增2
        testTaskStep(testParamTask494_fakeRollback, userId, "biz2", 1, true,
                1, 2, false, true,
                false, true);
    }

    private void testTaskStep(final TaskParam taskParam, long userId,
                              String bizId, int conditionIndex,
                              boolean expectAddOk,
                              int expectConditionValueOld, int expectConditionValue,
                              boolean expectConditionFinishedOld, boolean expectConditionFinished,
                              boolean expectFinishedOld, boolean expectFinished) {
        long eventTime = taskParam.getEventTime();
        TAddUserEventResponse addResp1 = addUserEvent(userId, taskParam.getChannelId(),
                taskParam.getEvent(), bizId, taskParam.isRollback(),
                eventTime, taskParam.getExtInfo(conditionIndex), expectAddOk);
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
