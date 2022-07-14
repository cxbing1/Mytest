package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.*;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 测试静态类型的进度
 * single/double/repeat/extra等，表示即将完成的进度周期的测试类型，如单个连续周期、两个连续周期、重复的周期、周期附加额外事件等；
 * 后面的数字序列，表示按顺序完成第几条件，如1_3_2，表示按顺序完成第1条件、第3条件、第2条件；
 * 步骤后面的字母，表示步骤对应的bizId，不同步骤默认不同，需要专门区别相同或不同时，会用字母标示出来。
 * @author yangying14
 * @since 2021-01-12
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class TaskCenterStaticProgressTest extends TaskCenterTestBase {

    private static final List<Map<String, String>> EVENT_EXT_PARAM_LIST = Lists.newArrayList(
            ImmutableMap.<String, String>builder().put("timeField", "1").build(),
            ImmutableMap.<String, String>builder().put("timeField", "2").build()
    );

    // 测试任务，测试-静态进度-1*1
    private static final TaskParam testTaskParam66 = new TaskParam(
            66,
            1,
            new int[]{152},
            49,
            new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime(),
            60L * 1000,
            EVENT_EXT_PARAM_LIST
    );

    // 测试任务，测试-静态进度-1*2
    private static final TaskParam testTaskParam67 = new TaskParam(
            67,
            2,
            new int[]{153, 154},
            49,
            new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime(),
            60L * 1000,
            EVENT_EXT_PARAM_LIST
    );

    // 测试任务，测试-静态进度-2*1
    private static final TaskParam testTaskParam68 = new TaskParam(
            68,
            3,
            new int[]{155},
            49,
            new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime(),
            60L * 1000,
            EVENT_EXT_PARAM_LIST
    );

    // 测试任务，测试-静态进度-3*1
    private static final TaskParam testTaskParam69 = new TaskParam(
            69,
            4,
            new int[]{156},
            49,
            new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime(),
            60L * 1000,
            EVENT_EXT_PARAM_LIST
    );

    // 测试任务，测试-静态进度-2*2
    private static final TaskParam testTaskParam70 = new TaskParam(
            70,
            5,
            new int[]{157, 158},
            49,
            new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime(),
            60L * 1000,
            EVENT_EXT_PARAM_LIST
    );

    // 测试任务，测试-静态进度-3*2
    private static final TaskParam testTaskParam71 = new TaskParam(
            71,
            6,
            new int[]{159, 160},
            49,
            new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime(),
            60L * 1000,
            EVENT_EXT_PARAM_LIST
    );

    private static class TaskParam {
        private final int taskId;
        private final int channelId;
        private int[] conditionIds = null;
        private final int event1;
        private long eventTime;
        private final long singlePeriod;
        private List<Map<String, String>> extInfoList = null;

        private TaskParam(int taskId, int channelId, int[] conditionIds, int event1, long eventTime, long singlePeriod, List<Map<String, String>> extInfoList) {
            this.taskId = taskId;
            this.channelId = channelId;
            this.conditionIds = conditionIds;
            this.event1 = event1;
            this.eventTime = eventTime;
            this.singlePeriod = singlePeriod;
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

        public int getEvent1() {
            return event1;
        }

        public long getEventTime() {
            return eventTime;
        }

        public long getSinglePeriod() {
            return singlePeriod;
        }

        public Map<String, String> getExtInfo(int conditionIndex) {
            return extInfoList.get(conditionIndex - 1);
        }

        public void setEventTime(long eventTime) {
            this.eventTime = eventTime;
        }
    }

    @Test
    public void testTask66_1() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testTaskParam66, userId, "biz1", 1, true, 0, 1, false, true, false, true);
    }

    @Test
    public void testTask67_1_2() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testTaskParam67, userId, "biz1", 1, true, 0, 1, false, true, false, false);
        testTaskStep(testTaskParam67, userId, "biz2", 2, true, 0, 1, false, true, false, true);
    }

    @Test
    public void testTask68_1a_1b() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testTaskParam68, userId, "biz1a", 1, true, 0, 1, false, false, false, false);
        testTaskStep(testTaskParam68, userId, "biz1b", 1, true, 1, 2, false, true, false, true);
    }

    @Test
    public void testTask69_1a_1b_1c() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testTaskParam69, userId, "biz1a", 1, true, 0, 1, false, false, false, false);
        testTaskStep(testTaskParam69, userId, "biz1b", 1, true, 1, 2, false, false, false, false);
        testTaskStep(testTaskParam69, userId, "biz1c", 1, true, 2, 3, false, true, false, true);
    }

    @Test
    public void testTask70_1a_1b_2a_2b() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testTaskParam70, userId, "biz1a", 1, true, 0, 1, false, false, false, false);
        testTaskStep(testTaskParam70, userId, "biz1b", 1, true, 1, 2, false, true, false, false);
        testTaskStep(testTaskParam70, userId, "biz2a", 2, true, 0, 1, false, false, false, false);
        testTaskStep(testTaskParam70, userId, "biz2b", 2, true, 1, 2, false, true, false, true);
    }

    @Test
    public void testTask71_1a_1b_1c_2a_2b_2c() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testTaskParam71, userId, "biz1a", 1, true, 0, 1, false, false, false, false);
        testTaskStep(testTaskParam71, userId, "biz1b", 1, true, 1, 2, false, false, false, false);
        testTaskStep(testTaskParam71, userId, "biz1c", 1, true, 2, 3, false, true, false, false);
        testTaskStep(testTaskParam71, userId, "biz2a", 2, true, 0, 1, false, false, false, false);
        testTaskStep(testTaskParam71, userId, "biz2b", 2, true, 1, 2, false, false, false, false);
        testTaskStep(testTaskParam71, userId, "biz2c", 2, true, 2, 3, false, true, false, true);
    }

//    private void testTaskStep(final TaskParam taskParam, long userId,
//                              String bizId, int conditionIndex,
//                              boolean expectAddOk,
//                              int expectConditionValue, boolean expectConditionFinished, boolean expectFinished) {
//        testTaskStep(taskParam, userId,
//                bizId, conditionIndex,
//                expectAddOk, true,
//                expectConditionValue, expectConditionFinished, expectFinished);
//    }

    private void testTaskStep(final TaskParam taskParam, long userId,
                              String bizId, int conditionIndex,
                              boolean expectAddOk,
                              int expectConditionValueOld, int expectConditionValue,
                              boolean expectConditionFinishedOld, boolean expectConditionFinished,
                              boolean expectFinishedOld, boolean expectFinished) {
        long eventTime = taskParam.getEventTime() + (conditionIndex - 1) * taskParam.getSinglePeriod();
        TAddUserEventResponse addResp1 = addUserEvent(userId, taskParam.getChannelId(),
                taskParam.getEvent1(), bizId, false,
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
            Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                    getResp1.getData() != null && getResp1.getData().size() > 0);

            TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

            validateProgress(getProgress1, 0, 0, expectFinished);
            validateConditionProgress(getProgress1, taskParam.getConditionId(conditionIndex), expectConditionValue, 0,
                    expectConditionFinished, taskParam.event1, expectAddOk ? bizId : null);
    }

    private void testStartProgress(long userId, int taskId, int channelId) {
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(taskId, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertTrue("startUserTaskProgress failed, should not be empty, req: " + startReq + " resp: " + startResp,
                startResp != null && startResp.isSuccess() && startResp.getData() != null);

        TUserTaskProgress initProgress = startResp.getData();
        System.out.println("[---test---] initProgress: " + initProgress);

        TGetUserTaskProgressRequest firstGetReq = new TGetUserTaskProgressRequest(taskId, userId, channelId);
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

}
