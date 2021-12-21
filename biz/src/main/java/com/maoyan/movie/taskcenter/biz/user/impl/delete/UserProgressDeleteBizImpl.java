package com.maoyan.movie.taskcenter.biz.user.impl.delete;

import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressDeleteBiz;
import com.maoyan.movie.taskcenter.common.mcc.MccConfig;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.UserRecord;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import com.maoyan.movie.taskcenter.service.user.IUserConditionRecordRepository;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author wuwenliang
 * @Date 2021/11/22 下午2:57
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class UserProgressDeleteBizImpl implements IUserProgressDeleteBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserProgressDeleteBizImpl.class);

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private ITaskProgressRepository taskProgressRepository;

    @Resource
    private IUserConditionRecordRepository userConditionRecordRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTaskProgressAndRecordBeforeTime(long userId, Date beforeTime) {
        deleteTaskProgressBeforeTime(userId, beforeTime);
        deleteRecordBeforeTime(userId, beforeTime);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteRecordBeforeTime(long userId, Date beforeTime) {
        List<UserRecord> userRecordList = userConditionRecordRepository.getUserRecord(userId);
        if (CollectionUtils.isEmpty(userRecordList)) {
            return;
        }

        List<UserRecord> userRecordsBeforeTime = userRecordList.stream()
                .filter(userRecord ->
                        userRecord.getCreated().before(beforeTime))
                .collect(Collectors.toList());

        LOGGER.info("将删除用户{}以下备用用户记录:{}", userId, userRecordList);
        userConditionRecordRepository.remove(userRecordsBeforeTime);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteTaskProgressBeforeTime(long userId, Date beforeTime) {
        List<TaskUserProgress> allUserProgress = taskProgressRepository.getAllUserProgress(userId);
        if (CollectionUtils.isEmpty(allUserProgress)) {
            return;
        }

        List<TaskUserProgress> taskProgressesBeforeTime = allUserProgress.stream()
                .filter(taskUserProgress ->
                        taskUserProgress.getCreatedTime().before(beforeTime))
                .collect(Collectors.toList());

        List<Long> taskProgressesIds = taskProgressesBeforeTime.stream().map(TaskUserProgress::getTaskProgressId).collect(Collectors.toList());
        LOGGER.info("将删除用户{}以下任务进度taskProgressId:{}", userId, taskProgressesIds);
        taskProgressesBeforeTime.forEach(taskUserProgress ->
                taskProgressRepository.deleteProgress(taskUserProgress));
        if (MccConfig.deleteAssetErrorSwitch) {
            throw new RuntimeException();
        }
    }
}
