package com.maoyan.movie.taskcenter.provider.thrift;

import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.export.task.params.TStartUserTaskProgressRequest;
import com.maoyan.movie.taskcenter.export.task.params.TStartUserTaskProgressResponse;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class StartProgressTest {

    @Autowired
    private ITaskCenterRemoteService taskCenterRemoteService;

    @Test
    public void test_noneFilter_start_ok_with_channel_1() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 1, 1015, true);
    }

    @Test
    public void test_noneFilter_start_ok_with_channel_0() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 0, 1015, true);
    }

    @Test
    public void test_all1filter_start_ok() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 70001, 1016, true);
    }

    @Test
    public void test_all1filter_start_fail() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 1, 1016, false);
    }

    @Test
    public void test_all2filter_start_ok_for_1st_condition() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 1, 1017, true);
    }

    @Test
    public void test_all2filter_start_ok_for_2nd_condition() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 70001, 1017, true);
    }

    @Test
    public void test_all2filter_start_fail_for_none_condition() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 2, 1017, false);
    }

    @Test
    public void test_half2filter_start_ok_for_1st_condition() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 70001, 1018, true);
    }

    @Test
    public void test_half2filter_start_ok_with_c1_for_2nd_condition() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 1, 1018, true);
    }

    @Test
    public void test_half2filter_start_ok_with_c2_for_2nd_condition() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 2, 1018, true);
    }

    @Test
    public void test_all2sameFilter_start_ok() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 70001, 1019, true);
    }

    @Test
    public void test_all2sameFilter_start_fail() {
        final long userId = System.currentTimeMillis();
        System.out.println("[---test---] userId: " + userId);
        doStartTask(userId, 1, 1019, false);
    }

    private void doStartTask(long userId, int channelId, int taskId, boolean expectStarted) {
        TStartUserTaskProgressRequest startReq = new TStartUserTaskProgressRequest(taskId, userId, channelId);
        TStartUserTaskProgressResponse startResp = taskCenterRemoteService.startUserTaskProgress(startReq);
        Assert.assertNotNull("startUserTaskProgress failed, response should not be null, req: " + startReq + " resp: " + startResp, startResp);
        if (expectStarted) {
            Assert.assertTrue("startUserTaskProgress failed, should start, req: " + startReq + " resp: " + startResp,
                    startResp.isSuccess() && startResp.getData() != null);
        } else {
            Assert.assertTrue("startUserTaskProgress failed, should NOT start, req: " + startReq + " resp: " + startResp,
                    !startResp.isSuccess() || startResp.getData() == null);
        }
    }
}
