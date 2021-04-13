package com.maoyan.movie.taskcenter.service.task.impl;


import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.task.ITaskPermissionsDAO;
import com.maoyan.movie.taskcenter.domain.task.TaskPermissions;
import com.maoyan.movie.taskcenter.domain.task.po.TaskPermissionsPO;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service("taskPermissionsRespository")
public class TaskPermissionsRepository {

    @Resource
    private ITaskPermissionsDAO taskPermissionsDAO;

    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 比较器：条件ID
    private static final Equator<TaskPermissionsPO> EQUATOR_RELATION_ID = new Equator<TaskPermissionsPO>() {
        @Override
        public boolean equate(TaskPermissionsPO o1, TaskPermissionsPO o2) {
            if (o1 == o2) return true;
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(TaskPermissionsPO o) {
            return Objects.hash(o.getId());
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
            return "task:adminMisList:"+taskId;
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

    // ID->任务权限
    private ISquirrelTransactionBindingCacheService.Fn<Integer, TaskPermissions> taskPermissionsFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, TaskPermissions>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer permissionId) {
            return "task:permissionsById:"+permissionId;
        }

        @Override
        public TaskPermissions get(Integer permissionId) {
            return transformFromPO(taskPermissionsDAO.getById(permissionId));
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };


    void save(int taskId, List<String> adminMisList) {
        Preconditions.checkArgument(taskId > 0, "任务ID无效");

        List<TaskPermissionsPO> oldPermissionsList = taskPermissionsDAO.getListByTaskId(taskId);
        if(oldPermissionsList != null) {
            oldPermissionsList = Collections.emptyList();
        }

        List<TaskPermissionsPO> newPermissionsList = Lists.newArrayList();
        boolean added = false;
        if (adminMisList != null) {
            for (String adminMis : adminMisList) {
                TaskPermissionsPO taskPermissionsPO = taskPermissionsDAO.getByTaskIdAndAdminMis(taskId, adminMis);
                if (taskPermissionsPO == null) {
                    taskPermissionsPO = transformToPO(taskId, adminMis);
                    taskPermissionsDAO.add(taskPermissionsPO);
                    added = true;
                }
                newPermissionsList.add(taskPermissionsPO);
            }
        }

        List<TaskPermissionsPO> deleteList = (List<TaskPermissionsPO>) CollectionUtils.removeAll(oldPermissionsList, newPermissionsList, EQUATOR_RELATION_ID);
        deleteList.forEach(taskPermissionsPO -> {
            taskPermissionsDAO.delete(taskPermissionsPO.getId());
            squirrelTransactionBindingCacheService.evict(taskPermissionsPO.getId(), taskPermissionsFn);
        });

        List<TaskPermissionsPO> updateList = (List<TaskPermissionsPO>) CollectionUtils.retainAll(oldPermissionsList, newPermissionsList, EQUATOR_RELATION_ID);
        updateList.forEach(taskPermissionsPO -> {
            taskPermissionsDAO.update(taskPermissionsPO);
            squirrelTransactionBindingCacheService.evict(taskPermissionsPO.getId(), taskPermissionsFn);
        });

        if (added || CollectionUtils.isNotEmpty(deleteList) || CollectionUtils.isNotEmpty(updateList)) {
            squirrelTransactionBindingCacheService.evict(taskId, taskToAdminMisListFn);
        }
    }

    List<String> getAdminMisList(int taskId) {
        return squirrelTransactionBindingCacheService.getCache(taskId, taskToAdminMisListFn);
    }

    List<Integer> getTaskIdByAdminMis(String adminMis) {
        return taskPermissionsDAO.getTaskIdListByAdminMis(adminMis);
    }

    private TaskPermissions transformFromPO(TaskPermissionsPO taskPermissionsPO) {
        TaskPermissions taskPermissions = new TaskPermissions();
        taskPermissions.setId(taskPermissionsPO.getId());
        taskPermissions.setAdminMis(taskPermissionsPO.getAdminMis());
        taskPermissions.setTaskId(taskPermissionsPO.getTaskId());
        taskPermissions.setCreated(taskPermissionsPO.getCreated());
        taskPermissions.setUpdated(taskPermissionsPO.getUpdated());
        return taskPermissions;
    }


    private TaskPermissionsPO transformToPO(int taskId, String adminMis) {
        TaskPermissionsPO taskPermissionsPO = new TaskPermissionsPO();
        taskPermissionsPO.setTaskId(taskId);
        taskPermissionsPO.setAdminMis(adminMis);
        return taskPermissionsPO;
    }
}
