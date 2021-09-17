package com.maoyan.movie.taskcenter.service.app.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.dao.app.IAppTaskDAO;
import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.po.AppTaskPO;
import com.maoyan.movie.taskcenter.service.app.ITaskRepositoryDelegate;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskSrcType;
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
            return o1.getInnerAppId() == o2.getInnerAppId() &&
                    o1.getInnerTaskId() == o2.getInnerTaskId();
        }

        @Override
        public int hash(AppTaskPO o) {
            return Objects.hash(o.getInnerAppId(), o.getInnerTaskId());
        }
    };

    @Resource
    private IAppTaskDAO appTaskDAO;

    @Resource
    private ITaskRepositoryDelegate taskRepositoryDelegate;

    /**
     * 保存应用任务信息
     */
    @Transactional(rollbackFor = Exception.class)
    void save(int innerAppId, List<AppTask> appTaskList, String mis, boolean forceUpdate) {
        Preconditions.checkArgument(innerAppId > 0, "任务ID必须大于0");

        // 修改照片列表
        if (appTaskList == null) {
            appTaskList = Lists.newArrayList();
        } else {
            for (int i = 0; i < appTaskList.size(); i++) {
                AppTask appTask = appTaskList.get(i);
                // 自动维护的sort
                appTask.setSort(i);
                appTask.getTask().setSrcType(TaskSrcType.APP_TASK);
                appTask.getTask().setSrcId(innerAppId);
            }
        }

        List<AppTaskPO> oldList = appTaskDAO.getByAppId(innerAppId);
        if (oldList == null) {
            oldList = Collections.emptyList();
        }

        // 增/改
        List<AppTaskPO> newList = Lists.newArrayList();
        for (AppTask appTask : appTaskList) {
            AppTaskPO po = transformToPO(innerAppId, appTask);
            boolean found = false;
            for (AppTaskPO o : oldList) {
                if (o.getInnerTaskId() == appTask.getTask().getId()) {
                    taskRepositoryDelegate.updateTask(appTask.getTask(), mis, forceUpdate);
                    appTaskDAO.update(po);
                    found = true;
                    break;
                }
            }
            if (!found) {
                taskRepositoryDelegate.addTask(appTask.getTask(), mis);
            }
            newList.add(po);
        }

        // 删
        List<AppTaskPO> deleteList = (List<AppTaskPO>) CollectionUtils.removeAll(oldList, newList, EQUATOR_APP_TASK);
        deleteList.forEach(t -> {
            taskRepositoryDelegate.removeTask(t.getInnerTaskId(), mis);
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
            if (po != null && po.getInnerTaskId() > 0) {
                Task task = taskRepositoryDelegate.getTask(po.getInnerTaskId());
                if (task != null) {
                    AppTask appTask = transformFromPO(po);
                    appTask.setTask(task);
                    appTaskList.add(appTask);
                }
            }
        });
        return appTaskList;
    }

    /*
    现在就一个字段，以后如果AppTask包含更多字段(类似于sort)，就加载这个方法里
     */
    private AppTask transformFromPO(AppTaskPO po) {
        AppTask appTask = new AppTask();
        appTask.setSort(po.getSort());
        return appTask;
    }

    private AppTaskPO transformToPO(int innerAppId, AppTask appTask) {
        if (appTask == null) {
            return null;
        }
        AppTaskPO po = new AppTaskPO();
        po.setInnerAppId(innerAppId);
        po.setInnerAppId(appTask.getTask().getId());
        po.setSort(appTask.getSort());
        return po;
    }
}
