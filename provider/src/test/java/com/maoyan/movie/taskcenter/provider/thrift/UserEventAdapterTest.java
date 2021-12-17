package com.maoyan.movie.taskcenter.provider.thrift;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.biz.support.impl.UserEventAdapter;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressResponse;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import com.maoyan.movie.user.behavior.export.model.UserEventMsg;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Author wuwenliang
 * @Date 2020/6/16 下午1:43
 * @Email wuwenliang02@maoyan.com
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class UserEventAdapterTest {

    @Autowired
    private UserEventAdapter userEventAdapter;

    @Autowired
    private ITaskCenterRemoteService taskCenterRemoteService;

    @Test
    public void test_ShareEvent() {
        final int taskId = 491;
        TGetUserTaskProgressRequest firstGetReq = new TGetUserTaskProgressRequest(taskId, 2210268607L, 1);
        TGetUserTaskProgressResponse firstGetResp = taskCenterRemoteService.getUserTaskProgress(firstGetReq);
        Assert.assertNotNull(firstGetResp);
        Assert.assertTrue(firstGetResp.isSuccess());
        Assert.assertNotNull(firstGetResp.getData());
        List<TUserTaskProgress> data = firstGetResp.getData();
        System.out.println(data);

        UserEventMsg shareShortVideo = new UserEventMsg();
        shareShortVideo.setUserId(2210268607L);
        shareShortVideo.setChannelId(1);
        shareShortVideo.setEventId(503);
        shareShortVideo.setSubEventId(2);
        shareShortVideo.setBizId("1591255209000");
        shareShortVideo.setRollback(false);
        shareShortVideo.setStatus(0);
        shareShortVideo.setTimestamp(1591255209000L);
        shareShortVideo.setCount(1);
        shareShortVideo.setExtInfo(ImmutableMap.<String, String>builder().put("shareType", "2").put("shareFullUrl", "").put("contentId", "1111").build());
        userEventAdapter.process(JSON.toJSONString(shareShortVideo));


        TGetUserTaskProgressRequest secondGetReq = new TGetUserTaskProgressRequest(taskId, 2210268607L, 1);
        TGetUserTaskProgressResponse secondGetResp = taskCenterRemoteService.getUserTaskProgress(secondGetReq);
        Assert.assertNotNull(secondGetResp);
        Assert.assertTrue(secondGetResp.isSuccess());
        Assert.assertNotNull(secondGetResp.getData());
        List<TUserTaskProgress> secondData = secondGetResp.getData();
        System.out.println(secondData);
    }
}
