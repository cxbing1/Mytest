package com.maoyan.movie.taskcenter.service.app.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.dao.app.IAppTaskDAO;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.RepeatedPeriodUnitEnum;
import com.maoyan.movie.taskcenter.domain.app.po.AppTaskPO;
import com.maoyan.movie.taskcenter.domain.task.*;
import com.maoyan.movie.taskcenter.domain.task.condition.ConditionProgressTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.ContinuousRecordType;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.service.app.ITaskRepositoryDelegate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * 应用任务仓库
 */
@Service("appTaskRepository")
class AppTaskRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppTaskRepository.class);

    // 比较器：应用任务
    private static final Equator<AppTaskPO> EQUATOR_APP_TASK = new Equator<AppTaskPO>() {
        @Override
        public boolean equate(AppTaskPO o1, AppTaskPO o2) {
            if (o1 == o2) { return true; }
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(AppTaskPO o) {
            return Objects.hash(o.getId());
        }
    };

    @Resource
    private IAppTaskDAO appTaskDAO;

//    @Resource
//    private ITaskRepositoryDelegate taskRepositoryDelegate;

    /**
     * 保存应用任务信息
     */
    @Transactional(rollbackFor = Exception.class)
    void save(int innerAppId, List<AppTask> appTaskList, String mis, boolean forceUpdate) {
        Preconditions.checkArgument(innerAppId > 0, "任务ID必须大于0");

        // 修改照片列表
        if (appTaskList == null) {
            appTaskList = Lists.newArrayList();
        }

        List<AppTaskPO> oldList = appTaskDAO.getByAppId(innerAppId);
        if (oldList == null) {
            oldList = Collections.emptyList();
        }

        // 增/改
        List<AppTaskPO> newList = Lists.newArrayList();
        for (int i = 0; i < appTaskList.size(); i++) {
            AppTask appTask = appTaskList.get(i);
            AppTaskPO po = transformToPO(innerAppId, appTask);
            po.setSort(i);
            boolean found = false;
            for (AppTaskPO o : oldList) {
                if (o.getId() == appTask.getId()) {
                    //taskRepositoryDelegate.updateTask(appTask.getTask(), mis, forceUpdate);
                    appTaskDAO.update(po);
                    found = true;
                    break;
                }
            }
            if (!found) {
                //taskRepositoryDelegate.addTask(appTask.getTask(), mis);
                appTaskDAO.add(po);
                appTask.setId(po.getId());
            }
            newList.add(po);
        }

        // 删
        List<AppTaskPO> deleteList = (List<AppTaskPO>) CollectionUtils.removeAll(oldList, newList, EQUATOR_APP_TASK);
        deleteList.forEach(t -> {
            //taskRepositoryDelegate.removeTask(t.getInnerTaskId(), mis);
            appTaskDAO.delete(t);
        });
    }

    /**
     * 获取应用相关的任务信息
     */
    List<AppTask> load(int innerAppId) {
        List<AppTaskPO> poList = appTaskDAO.getByAppId(innerAppId);
        if (CollectionUtils.isEmpty(poList)) {
            return null;
        }
        poList.sort(Comparator.comparingInt(AppTaskPO::getSort));
        List<AppTask> appTaskList = Lists.newArrayList();
        poList.forEach(po -> {
            if (po != null) {
                //Task task = taskRepositoryDelegate.getTask(po.getInnerTaskId());
                AppTask appTask = transformFromPO(po);
                appTaskList.add(appTask);
            }
        });
        return appTaskList;
    }

    /*
    现在就一个字段，以后如果AppTask包含更多字段(类似于sort)，就加载这个方法里
     */
    private AppTask transformFromPO(AppTaskPO po) {
        AppTask appTask = new AppTask();
        appTask.setId(po.getId());
        appTask.setInstanceTaskId(po.getInstanceTaskId());
        appTask.setGid(po.getGid());
        appTask.setName(po.getName());
        appTask.setOnlineStatus(AppStatusEnum.getByCode(po.getOnlineStatus()));
        appTask.setStartTime(po.getStartTime());
        appTask.setEndTime(po.getEndTime());
        appTask.setAutoStart(po.getAutoStart() == 1);
        appTask.setRollbackType(TaskRollbackTypeEnum.getByCode(po.getRollbackType()));
        appTask.setTitle(po.getTitle());
        appTask.setSubTitle(po.getSubTitle());
        appTask.setImageUrl(po.getImageUrl());
        appTask.setRedirectDesc(po.getRedirectDesc());
        appTask.setRedirectUrl(po.getRedirectUrl());
        appTask.setRepeatablePeriodType(TaskPeriodTypeEnum.getByCode(po.getRepeatablePeriodType()));
        appTask.setRepeatablePeriod(po.getRepeatablePeriod());
        appTask.setRepeatablePeriodUnit(RepeatedPeriodUnitEnum.getByCode(po.getRepeatablePeriodUnit()));
        appTask.setRepeatableCountInPeriod(po.getRepeatableCountInPeriod());
        appTask.setRepeatableTotalCount(po.getRepeatableTotalCount());
        appTask.setComposeType(TaskConditionComposeTypeEnum.getByCode(po.getComposeType()));
        appTask.setProgressType(ConditionProgressTypeEnum.getByCode(po.getProgressType()));
        appTask.setContinuousRecordType(ContinuousRecordType.getByCode(po.getContinuousRecordType()));
        appTask.setConditionList(JSON.parseArray(po.getConditionList(), TaskCondition.class));
        appTask.setRewardList(JSON.parseArray(po.getRewardList(), TaskReward.class));
        appTask.setNoticeList(JSON.parseArray(po.getNoticeList(), TaskNotice.class));
        appTask.setTagList(JSON.parseArray(po.getTagList(), TaskTag.class));
        appTask.setCustomParam(appTask.getCustomParam());
        return appTask;
    }

    private AppTaskPO transformToPO(int innerAppId, AppTask appTask) {
        if (appTask == null) {
            return null;
        }
        AppTaskPO po = new AppTaskPO();
        po.setId(appTask.getId());
        po.setAppId(innerAppId);
        po.setInstanceTaskId(appTask.getInstanceTaskId());
        po.setGid(appTask.getGid());
        po.setName(appTask.getName());
        po.setOnlineStatus(appTask.getOnlineStatus().getCode());
        po.setStartTime(appTask.getStartTime());
        po.setEndTime(appTask.getEndTime());
        po.setAutoStart(appTask.getAutoStart() ? 1 : 0);
        po.setRollbackType(appTask.getRollbackType().getCode());
        po.setTitle(appTask.getTitle());
        po.setSubTitle(appTask.getSubTitle());
        po.setImageUrl(appTask.getImageUrl());
        po.setRedirectDesc(appTask.getRedirectDesc());
        po.setRedirectUrl(appTask.getRedirectUrl());
        po.setRepeatablePeriodType(appTask.getRepeatablePeriodType().getCode());
        po.setRepeatablePeriod(appTask.getRepeatablePeriod());
        po.setRepeatablePeriodUnit(appTask.getRepeatablePeriodUnit().getCode());
        po.setRepeatableCountInPeriod(appTask.getRepeatableCountInPeriod());
        po.setRepeatableTotalCount(appTask.getRepeatableTotalCount());
        po.setComposeType(appTask.getComposeType().getCode());
        po.setProgressType(appTask.getProgressType().getCode());
        po.setContinuousRecordType(appTask.getContinuousRecordType().getCode());
        po.setConditionList(JSON.toJSONString(appTask.getConditionList()));
        po.setRewardList(JSON.toJSONString(appTask.getRewardList()));
        po.setNoticeList(JSON.toJSONString(appTask.getNoticeList()));
        po.setTagList(JSON.toJSONString(appTask.getTagList()));
        po.setCustomParam(appTask.getCustomParam());

        return po;
    }
}
