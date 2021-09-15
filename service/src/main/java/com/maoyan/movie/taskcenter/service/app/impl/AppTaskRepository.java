package com.maoyan.movie.taskcenter.service.app.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.dao.app.IAppTaskDAO;
import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.po.AppTaskPO;
import com.maoyan.movie.taskcenter.domain.task.TaskSrcType;
import com.maoyan.movie.taskcenter.domain.task.po.TaskRewardPO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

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
    
    /**
     * 保存应用任务信息
     */
    @Transactional(rollbackFor = Exception.class)
    void save(int innerAppId, List<AppTask> appTaskList) {
        Preconditions.checkArgument(innerAppId > 0, "任务ID必须大于0");

        // 修改照片列表
        if (appTaskList == null) {
            appTaskList = Lists.newArrayList();
        } else {
            appTaskList.forEach(appTask -> {
                appTask.getTask().setSrcType(TaskSrcType.APP_TASK);
                appTask.getTask().setSrcId(innerAppId);
            });
        }

        //Map<AppTaskPO, AppTask> poEntityMap = new HashMap<>();
        List<AppTaskPO> newList = appTaskList.stream().map(t -> {
            AppTaskPO p = transformToPO(t);
            //poEntityMap.put(p, t);
            return p;
        }).collect(Collectors.toList());
        List<AppTaskPO> oldList = appTaskDAO.getByAppId(innerAppId);
        if (oldList == null) {
            oldList = Collections.emptyList();
        }

        // 增
        List<AppTaskPO> addList = (List<AppTaskPO>) CollectionUtils.removeAll(newList, oldList, EQUATOR_APP_TASK);
        addList.forEach(t -> {
            taskRewardDAO.add(t);
            AppTask r = poEntityMap.get(t);
            if (r != null) {
                r.setId(t.getId());
            } else {
                LOGGER.error("found no reward by AppTaskPO in map because hashCode problem, should be fixed later po: {}, hashCode: {}", t, t.hashCode());
            }
        });

        // 删
        List<AppTaskPO> deleteList = (List<AppTaskPO>) CollectionUtils.removeAll(oldList, newList, EQUATOR_REWARD_ID);
        deleteList.forEach(t -> taskRewardDAO.delete(t));

        // 改
        List<AppTaskPO> updateList = (List<AppTaskPO>) CollectionUtils.retainAll(newList, oldList, EQUATOR_REWARD_ID);
        updateList.forEach(t -> taskRewardDAO.update(t));
    }

    /**
     * 获取应用相关的任务信息
     */
    List<AppTask> load(int innerAppId) {

    }

    private AppTaskPO transformToPO(AppTask appTask) {
        if (appTask == null) {
            return null;
        }
        AppTaskPO po = new AppTaskPO();
        po.setId(appTask.getId());
    }
}
