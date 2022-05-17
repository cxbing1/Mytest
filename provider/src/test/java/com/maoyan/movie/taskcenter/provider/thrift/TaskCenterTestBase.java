package com.maoyan.movie.taskcenter.provider.thrift;

import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.export.task.enums.TUserEventStatusEnum;
import com.maoyan.movie.taskcenter.export.task.models.*;
import com.maoyan.movie.taskcenter.export.task.params.TAddUserEventRequest;
import com.maoyan.movie.taskcenter.export.task.params.TAddUserEventResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskResponse;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import org.apache.http.util.Asserts;
import org.junit.Assert;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author yangying14
 * @since 2020-07-29
 */
public class TaskCenterTestBase {

    @Autowired
    protected ITaskCenterRemoteService taskCenterRemoteService;
    @Resource
    protected ITaskBiz taskBiz;

    protected TTask getTask(int taskId) {
        TGetTaskResponse resp = taskCenterRemoteService.getTask(new TGetTaskRequest(taskId));
        Asserts.check(resp != null && resp.isSuccess(), "getTask failed");
        return resp.getData();
    }

    protected List<Integer> getTaskConditionIds(int taskId) {
        TTask task = getTask(taskId);
        Asserts.check(task != null, "task cannot be null");
        return task.getConditionComposer().getTaskConditionList().stream().map(TTaskCondition::getConditionId).collect(Collectors.toList());
    }

    protected void testAddUserEventTaskResult(TAddUserEventResponse addResp, int taskId, int conditionId,
                                              boolean expectProgressOldFinished, boolean expectProgressNewFinished,
                                              boolean expectConditionProgressOldFinished, boolean expectConditionProgressNewFinished,
                                              int expectConditionProgressOldValue, int expectConditionProgressNewValue,
                                              int expectConditionTargetValue) {
        testAddUserEventTaskResult(addResp, true, taskId, conditionId,
                expectProgressOldFinished, expectProgressNewFinished,
                expectConditionProgressOldFinished, expectConditionProgressNewFinished,
                expectConditionProgressOldValue, expectConditionProgressNewValue, expectConditionTargetValue);
    }

    protected void testAddUserEventTaskResult(TAddUserEventResponse addResp, boolean expectTaskId, int taskId, int conditionId,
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
            if (expectConditionTargetValue > 0) {
                Assert.assertEquals("addUserEvent wrong, getTaskConditionProgressTargetValue: " + addProgress1, expectConditionTargetValue, addProgress1.getTaskConditionProgressTargetValue());
            }

        } else {
            Assert.assertTrue("addUserEvent resp wrong, expect not contain taskId " + taskId + ", resp: " + addResp,
                    addResp != null && addResp.isSuccess() &&
                            (addResp.getData() == null ||
                                    addResp.getData().getUserTaskProcessResultMap() == null ||
                                    !addResp.getData().getUserTaskProcessResultMap().containsKey(taskId)));
        }
    }

    protected TAddUserEventResponse addUserEvent(long userId, int channelId, int eventId, String bizId, boolean rollback,
                                                 Map<String, String> extInfo, boolean expectOk) {
        return addUserEvent(userId, channelId, eventId, bizId, rollback, 0, extInfo, expectOk);
    }

    protected TAddUserEventResponse addUserEvent(long userId, int channelId, int eventId, String bizId, boolean rollback,
                                                 long eventTime, Map<String, String> extInfo, boolean expectOk) {
        return addUserEvent(userId, channelId, eventId, bizId, 1, rollback, eventTime, extInfo, expectOk);
    }

    protected TAddUserEventResponse addUserEvent(long userId, int channelId, int eventId, String bizId, long valueCount, boolean rollback,
                                                 long eventTime, Map<String, String> extInfo, boolean expectOk) {
        TUserEvent ue = new TUserEvent();
        ue.setUserId(userId);
        ue.setChannelId(channelId);
        ue.setEventId(eventId);
        ue.setBizId(bizId);
        ue.setValueCount(valueCount);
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

    protected void validateConditionProgress(TUserTaskProgress getProgress, int conditionId,
                                             int expectConditionProgressValue, int expectConditionProgressTargetValue,
                                             boolean expectedConditionProgressFinished, int bizType, String expectedConditionProgressBizId) {
        Assert.assertNotNull("conditionProgressMap wrong: not null", getProgress);
        TUserTaskConditionProgress cp1 = getProgress.getConditionProgressMap().get(conditionId);
        if (expectConditionProgressValue == 0) {
            Assert.assertTrue("conditionProgress wrong: should be null or 0", cp1 == null || cp1.getCurrentValue() == 0);
        } else {
            Assert.assertNotNull("conditionProgress wrong: not null", cp1);
            Assert.assertEquals("conditionProgress wrong: currentValue", expectConditionProgressValue, cp1.getCurrentValue());
            if (expectConditionProgressTargetValue > 0) {
                Assert.assertEquals("conditionProgress wrong: targetValue", expectConditionProgressTargetValue, cp1.getTargetValue());
            }
            Assert.assertEquals("conditionProgress wrong: isFinished", expectedConditionProgressFinished, cp1.isFinished());
            if (expectedConditionProgressBizId != null) {
                Assert.assertTrue("conditionProgress wrong: contain bizId",
                        cp1.getRelatedBizRecordList() != null && cp1.getRelatedBizRecordList().stream().anyMatch(record -> record.getBizId().equals(expectedConditionProgressBizId)));
            }
        }
    }

    protected void validateProgress(TUserTaskProgress getProgress,
                                    long expectedProgressId, int expectConditionProgressCount,
                                    boolean expectProgressFinished) {
        System.out.println("[---test---] getProgress: " + getProgress);
        if (expectedProgressId > 0) {
            Assert.assertEquals("progress not equal: id", expectedProgressId, getProgress.getTaskProgressId());
        }
        Assert.assertEquals("progress wrong: finished", expectProgressFinished, getProgress.isFinished());
        if (expectConditionProgressCount > 0) {
            int count = getProgress.getConditionProgressMap() != null ? getProgress.getConditionProgressMap().size() : 0;
            Assert.assertEquals("progress wrong: conditionProgressMap count", expectConditionProgressCount, count);
        }
        if (getProgress.isFinished()) {
            Assert.assertTrue("progress wrong: finishedTime", getProgress.getFinishedTime() > 0);
        } else {
            Assert.assertEquals("progress wrong: finishedTime", 0, getProgress.getFinishedTime());
        }
    }
}
