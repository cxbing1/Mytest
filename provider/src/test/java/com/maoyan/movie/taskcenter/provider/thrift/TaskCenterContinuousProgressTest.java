package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.*;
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

    // 测试任务，ID=48 自动开启任务
    private static final ContinuousTaskParam testTaskParam48 = new ContinuousTaskParam(
            48, 
            1, 
            59, 
            49, 
            new Date(2020 - 1900, 6, 28, 16, 8, 5).getTime(),
            60L * 1000, 
            ImmutableMap.<String, String>builder().put("timeField", "1").build());

    // 测试任务，ID=51 手动开启任务
    private static final ContinuousTaskParam testTaskParam51 = new ContinuousTaskParam(
            51,
            1,
            61,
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
    public void test_start_ok_1_2_3() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        /*
            start
         */
        testStartProgress(userId, testTaskParam51.taskId, testTaskParam51.channelId);

        /*
            add ok
         */
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_start_fail_1_2_3() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testTaskParam51, userId, "biz1", 1, false, false, 0, false);
        testTaskStep(testTaskParam51, userId, "biz2", 2, false, false, 0, false);
        testTaskStep(testTaskParam51, userId, "biz3", 3, false, false, 0, false);
    }

    @Test
    public void test_single_1_2_3() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_single_1_3_2() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, false, 3, true);
    }

    @Test
    public void test_single_3_2_1() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, false, 3, true);
    }

    @Test
    public void test_single_3_1_2() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, false, 3, true);
    }

    @Test
    public void test_single_2_1_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, false, 3, true);
    }

    @Test
    public void test_single_2_3_1() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, false, 3, true);
    }

    @Test
    public void test_repeat_in_period_1_1_2_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz1", 1, false, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_repeat_in_period_1_2_2_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, false, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_repeat_in_period_1_2_3_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, false, 3, true);
    }
    
    @Test
    public void test_repeat_in_period_1_2_3_1() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz1", 1, false, 3, true);
    }

    @Test
    public void test_repeat_in_period_1_2_3_2() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz2", 2, false, 3, true);
    }

    @Test
    public void test_repeat_out_period_before_1_2_3_1() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz1", 0, false, 0, false);
    }

    @Test
    public void test_repeat_out_period_before_1_2_3_2() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz2", 0, false, 0, false);
    }

    @Test
    public void test_repeat_out_period_before_1_2_3_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 0, false, 0, false);
    }

    @Test
    public void test_repeat_out_period_after_1_2_3_1() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz1", 4, false, 0, false);
    }

    @Test
    public void test_repeat_out_period_after_1_2_3_2() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz2", 4, false, 0, false);
    }

    @Test
    public void test_repeat_out_period_after_1_2_3_3() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 4, false, 0, false);
    }


    @Test
    public void test_extra_1_2_3_0before() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz4", 0, true, 1, false);
    }

    @Test
    public void test_extra_1_2_3_4after() {
        final long userId = System.currentTimeMillis();

        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
    }

    @Test
    public void test_one_half_1_3_5_2_4() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 2, false);
    }

    @Test
    public void test_one_half_1_3_5_4_2() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
    }

    @Test
    public void test_double_1_2_3_4_5_6() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
    }

    @Test
    public void test_double_1_2_3_4_6_5() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 3, true);
    }

    @Test
    public void test_double_1_2_3_6_4_5() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 3, true);
    }

    @Test
    public void test_double_1_2_3_6_5_4() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 3, true);
    }

    @Test
    public void test_double_1_2_3_5_4_6() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
    }

    @Test
    public void test_double_1_2_3_5_6_4() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 3, true);
    }

    @Test
    public void test_double_1_2_3a_3b_4_5() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3a", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3b", 3, false, 3, true);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
    }

    @Test
    public void test_triple_1_2_4_5_7_8_3_6_9() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz7", 7, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz8", 8, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz9", 9, true, 3, true);
    }

    @Test
    public void test_triple_1_2_4_5_7_8_3_9_6() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz7", 7, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz8", 8, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz9", 9, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
    }

    @Test
    public void test_triple_1_2_4_5_7_8_9_6_3() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz7", 7, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz8", 8, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz9", 9, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_triple_1_2_4_5_7_8_9_3_6() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz7", 7, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz8", 8, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz9", 9, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
    }

    @Test
    public void test_triple_1_2_4_5_7_8_6_3_9() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz7", 7, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz8", 8, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz9", 9, true, 3, true);
    }

    @Test
    public void test_triple_1_2_4_5_7_8_6_9_3() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz7", 7, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz8", 8, true, 2, false);

        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz9", 9, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
    }

    @Test
    public void test_cross_1_2_4_5_3_6() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 3, true);
    }

    @Test
    public void test_cross_2_3_5_6_1_4() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 3, true);

    }

    @Test
    public void test_cross_2_3_5_6_4_1_7() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);

        testTaskStep(testTaskParam48, userId, "biz2", 2, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz3", 3, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz5", 5, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz6", 6, true, 2, false);
        testTaskStep(testTaskParam48, userId, "biz4", 4, true, 3, true);
        testTaskStep(testTaskParam48, userId, "biz1", 1, true, 1, false);
        testTaskStep(testTaskParam48, userId, "biz7", 7, true, 3, true);
    }


    private void testTaskStep(final ContinuousTaskParam continuousTaskParam, long userId,
                              String bizId, int step,
                              boolean expectAddOk,
                              int expectConditionValue, boolean expectFinished) {
        testTaskStep(continuousTaskParam, userId,
                bizId, step,
                expectAddOk, true,
                expectConditionValue, expectFinished);
    }

    private void testTaskStep(final ContinuousTaskParam continuousTaskParam, long userId,
                              String bizId, int step,
                              boolean expectAddOk, boolean expectProgressExist,
                              int expectConditionValue, boolean expectFinished) {
        long eventTime = continuousTaskParam.getEventTime() + (step - 1) * continuousTaskParam.getSinglePeriod();
        TAddUserEventResponse addResp1 = addUserEvent(userId, continuousTaskParam.getChannelId(), 
                continuousTaskParam.getEvent1(), bizId, false,
                eventTime, continuousTaskParam.getExtInfo(), expectAddOk);
        testAddUserEventTaskResult(addResp1,
                expectAddOk,
                continuousTaskParam.getTaskId(),
                continuousTaskParam.getConditionId1(),
                false,
                expectFinished,
                false,
                expectFinished,
                0,
                expectConditionValue,
                3);

        TGetUserTaskProgressRequest getReq1 = new TGetUserTaskProgressRequest(continuousTaskParam.getTaskId(), userId, 
                continuousTaskParam.getChannelId(), eventTime);
        TGetUserTaskProgressResponse getResp1 = taskCenterRemoteService.getUserTaskProgress(getReq1);
        Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                getResp1 != null && getResp1.isSuccess());
        if (expectProgressExist) {
            Assert.assertTrue("getUserTaskProgress failed, should be successful, req: " + getReq1 + " resp: " + getResp1,
                    getResp1.getData() != null && getResp1.getData().size() > 0);

            TUserTaskProgress getProgress1 = getResp1.getData().get(getResp1.getData().size() - 1);

            validateProgress(getProgress1, 0, 1, expectFinished);
            validateConditionProgress(getProgress1, continuousTaskParam.getConditionId1(), expectConditionValue, 3,
                    expectFinished, continuousTaskParam.event1, expectAddOk ? bizId : null);
        }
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
