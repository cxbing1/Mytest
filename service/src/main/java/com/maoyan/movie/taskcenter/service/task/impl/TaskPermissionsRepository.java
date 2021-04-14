package com.maoyan.movie.taskcenter.service.task.impl;


import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.task.ITaskPermissionsDAO;
import com.maoyan.movie.taskcenter.domain.task.po.TaskPermissionsPO;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.commons.lang.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

@Service("taskPermissionsRespository")
public class TaskPermissionsRepository {

    @Resource
    private ITaskPermissionsDAO taskPermissionsDAO;

    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 比较器：比较AdminMis
    private static final Equator<TaskPermissionsPO> EQUATOR_ADMIN_MIS = new Equator<TaskPermissionsPO>() {
        @Override
        public boolean equate(TaskPermissionsPO o1, TaskPermissionsPO o2) {
            if (o1 == o2) return true;
            return StringUtils.equals(o1.getAdminMis(), o2.getAdminMis());
        }

        @Override
        public int hash(TaskPermissionsPO o) {
            return Objects.hash(o.getAdminMis());
        }
    };

    // 任务ID->管理员Mis列表
    private ISquirrelTransactionBindingCacheService.Fn<Integer, List<String>> taskToAdminMisListFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, List<String>>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer taskId) {
            return "task:adminMisList:" + taskId;
        }

        @Override
        public List<String> get(Integer taskId) {
            return taskPermissionsDAO.getAdminMisListByTask(taskId);
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    @Transactional
    void save(int taskId, List<String> adminMisList) {
        Preconditions.checkArgument(taskId > 0, "任务ID无效");

        List<TaskPermissionsPO> oldPermissionsList = taskPermissionsDAO.getListByTaskId(taskId);
        if (oldPermissionsList == null) {
            oldPermissionsList = Collections.emptyList();
        }

        List<TaskPermissionsPO> newPermissionsList = Lists.newArrayList();
        if (adminMisList != null) {
            for (String adminMis : adminMisList) {
                TaskPermissionsPO taskPermissionsPO = transformToPO(taskId, adminMis);
                newPermissionsList.add(taskPermissionsPO);
            }
        }

        List<TaskPermissionsPO> addList = (List<TaskPermissionsPO>) CollectionUtils.removeAll(newPermissionsList, oldPermissionsList, EQUATOR_ADMIN_MIS);
        addList.forEach(taskPermissionsPO -> {
            taskPermissionsDAO.add(taskPermissionsPO);
        });

        List<TaskPermissionsPO> deleteList = (List<TaskPermissionsPO>) CollectionUtils.removeAll(oldPermissionsList, newPermissionsList, EQUATOR_ADMIN_MIS);
        deleteList.forEach(taskPermissionsPO -> {
            taskPermissionsDAO.delete(taskPermissionsPO.getId());
        });

        if (CollectionUtils.isNotEmpty(addList) || CollectionUtils.isNotEmpty(deleteList)) {
            squirrelTransactionBindingCacheService.evict(taskId, taskToAdminMisListFn);
        }
    }

    List<String> getAdminMisList(int taskId) {
        return squirrelTransactionBindingCacheService.getCache(taskId, taskToAdminMisListFn);
    }

    List<Integer> getTaskIdByAdminMis(String adminMis) {
        return taskPermissionsDAO.getTaskIdListByAdminMis(adminMis);
    }


    private TaskPermissionsPO transformToPO(int taskId, String adminMis) {
        TaskPermissionsPO taskPermissionsPO = new TaskPermissionsPO();
        taskPermissionsPO.setTaskId(taskId);
        taskPermissionsPO.setAdminMis(adminMis);
        return taskPermissionsPO;
    }
}
