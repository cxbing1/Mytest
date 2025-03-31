package com.maoyan.movie.taskcenter.service.task.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.task.ITaskDAO;
import com.maoyan.movie.taskcenter.domain.task.*;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNoticeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.po.TaskNoticeWrapperPO;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.po.TaskPO;
import com.maoyan.movie.taskcenter.domain.task.support.AbTest;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.service.support.ITransactionCacheService;
import com.maoyan.movie.taskcenter.service.task.ITaskRepository;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service("taskRepository")
public class TaskRepositoryImpl implements ITaskRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskRepositoryImpl.class);

    private static final Pattern GID_PATTERN = Pattern.compile("^[0-9a-zA-Z_-]+$");
    private static final Pattern MIS_PATTERN = Pattern.compile("^[a-z]+[0-9]*$");

    @Resource
    private ITaskDAO taskDAO;

    @Resource
    private TaskConditionRepository taskConditionRepository;

    @Resource
    private TaskRewardRepository taskRewardRepository;

    @Resource
    private TaskTagRepository taskTagRepository;

    @Resource
    private TaskPermissionsRepository taskPermissionsRepository;

    @Resource
    private ITransactionCacheService cacheService;

    // 任务ID->任务
    private ITransactionCacheService.Fn<Integer, Task> taskCacheFn = new ITransactionCacheService.Fn<Integer, Task>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer taskId) {
            return "task:v3:"+taskId;
        }

        @Override
        public Task get(Integer taskId) {
            return getFromDB(taskId);
        }

        @Override
        public int timeOut() {
            return 180 * MinuteUnit;
        }
    };

    // 任务唯一ID->任务
    private ITransactionCacheService.Fn<String, Task> taskGidCacheFn = new ITransactionCacheService.Fn<String, Task>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(String gid) {
            return "task:gid:v2"+gid;
        }

        @Override
        public Task get(String gid) {
            return getFromDB(gid);
        }

        @Override
        public int timeOut() {
            return 180 * MinuteUnit;
        }
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Task task) {
        validate(task);
        TaskPO taskPO = transformToPO(task);
        taskDAO.add(taskPO);
        task.setId(taskPO.getId());
        taskPermissionsRepository.save(task.getId(), task.getAdminMisList());
        taskConditionRepository.save(task.getId(), task.getConditionComposer());
        taskRewardRepository.save(task.getId(), task.getRewardList());
        taskTagRepository.save(task.getId(), task.getTaskTagList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Task task) {
        Preconditions.checkArgument(task.getId() > 0, "任务ID必须大于0");
        validate(task);
        TaskPO taskPO = transformToPO(task);
        Preconditions.checkArgument(taskPO.getDeleted() == 0, "任务不存在");
        taskDAO.update(taskPO);
        taskPermissionsRepository.save(task.getId(), task.getAdminMisList());
        taskConditionRepository.save(task.getId(), task.getConditionComposer());
        taskRewardRepository.save(task.getId(), task.getRewardList());
        taskTagRepository.save(task.getId(), task.getTaskTagList());
        cacheService.evict(task.getId(), taskCacheFn);
        if (StringUtils.isNotBlank(task.getGid())) {
            cacheService.evict(task.getGid(), taskGidCacheFn);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Task task) {
        Preconditions.checkArgument(task != null, "任务不能为null");
        Preconditions.checkArgument(task.getId() > 0, "任务ID必须大于0");
        TaskPO taskPO = transformToPO(task);
        Preconditions.checkArgument(taskPO.getDeleted() == 0, "任务不存在或已删除");
        taskDAO.delete(taskPO);
        taskPermissionsRepository.save(task.getId(), null);
        taskConditionRepository.save(task.getId(), null);
        taskRewardRepository.save(task.getId(), null);
        taskTagRepository.save(task.getId(), null);
        cacheService.evict(task.getId(), taskCacheFn);
    }

    @Override
    public Task getById(int taskId) {
        return cacheService.getCache(taskId, taskCacheFn);
    }

    @Override
    public Task getById(String gid) {
        return cacheService.getCache(gid, taskGidCacheFn);
    }

    private Task getFromDB(int taskId) {
        TaskPO taskPO = taskDAO.get(taskId);
        if (taskPO == null || taskPO.getDeleted() != 0) {
            return null;
        }
        TaskConditionComposer taskConditionComposer = taskConditionRepository.load(taskId);
        List<TaskReward> taskRewardList = taskRewardRepository.load(taskId);
        List<TaskTag> taskTagList = taskTagRepository.getTaskTagList(taskId);
        List<String> adminMisList = taskPermissionsRepository.getAdminMisList(taskId);

        return buildTask(taskPO, taskRewardList, taskConditionComposer, taskTagList, adminMisList);
    }

    private Task getFromDB(String gid) {
        Integer taskId = taskDAO.getByGid(gid);
        if (taskId == null || taskId <= 0) {
            return null;
        }
        return getFromDB(taskId);
    }

    // 合并任务ID小工具，直接使用第一个非空列表，然后并集合并
    private static class MergeTaskList {
        private List<Integer> currentList = null;
        private boolean firstMerge = true;

        void merge(List<Integer> targetList) {
            if (firstMerge) {
                this.currentList = targetList;
                firstMerge = false;
            } else {
                if (this.currentList == null) {
                    this.currentList = Collections.emptyList();
                }
                if (targetList == null) {
                    targetList = Collections.emptyList();
                }
                this.currentList = (List<Integer>) CollectionUtils.retainAll(this.currentList, targetList);
            }
        }

        List<Integer> get() {
            return currentList;
        }
    }

    @Override
    public List<Task> searchTaskList(SearchTaskRequest searchTaskRequest) {
        List<Integer> idList = searchTaskIds(searchTaskRequest);
        if (CollectionUtils.isEmpty(idList)) {
            return null;
        }
        return cacheService.getCacheList(idList, taskCacheFn);
    }

    /*
      * 其他存在sql注入的字段，都可以在这写检测，比如：
      * 1 sql用$
      * 2 dao用provider手工拼接字符串而非用#或concat
      * 修复方法除了提前检测，还有：
      * 1 如果拼接参数是SQL的查询参数都可以使用mybatis的变量占位符的#替换$，包括
      *   1.将 WHERE `some_field` = '${变量}' 替换为 WHERE `some_field` = #{param}
      *   2.将 like '%${变量}%' 替换为 like concat('%', #{变量}, '%')
      *   3.将 like concat('%', ${变量}, '%') 替换成 like concat('%', #{变量}, '%')
      *   4.将 WHERE `some_field` IN (${变量}) 替换为 WHERE `some_field` IN #{item}
      * 2 jdbc的预编译，如：
      *   String sql = "update user set username=? where id = ?";
      *   PreparedStatement preparedStatement = connection.prepareStatement(sql);
      *   preparedStatement.setString(1,"Fant.J");
      *   preparedStatement.setInt(2,27);
      *   ResultSet resultSet = preparedStatement.executeQuery()
      * 3 安全工具的检测方法，如：
      *   1. pom 引入安全SDK依赖 https://km.sankuai.com/page/234776924#id-3.2.2SQL%E6%B3%A8%E5%85%A5
      *   2. 代码中检查输入的变量的值是否是合法的标识符。
      *   if (!SecSdk.isValidSqlIdentifier(stringField)) {
      *       // 危险，可能有SQL注入，
      *       // return or throw exception
      *   }
      * 4 使用安全sdk中的encodeForSQL 方法对输入字符串变量进行SQL注入转义，如：
      *   String sql = "select * from users where username='"+SecSdk.encodeForSQL(username)+"';";
      */
    private void validateSearchRequest(SearchTaskRequest searchTaskRequest) {
        if (CollectionUtils.isNotEmpty(searchTaskRequest.getTaskGidList())) {
            searchTaskRequest.getTaskGidList().forEach(this::validGid);
        }
        validMis(searchTaskRequest.getAdminMis());
        validMis(searchTaskRequest.getMineMis());
        validMis(searchTaskRequest.getCreatorMis());
        validMis(searchTaskRequest.getUpdaterMis());
    }

    private List<Integer> searchTaskIds(SearchTaskRequest searchTaskRequest) {
        validateSearchRequest(searchTaskRequest);

        MergeTaskList mergeTaskIds = new MergeTaskList();
        if (searchTaskRequest.isValidTag()) {
            List<Integer> idByTag = taskTagRepository.getTaskIdByTag(searchTaskRequest.getTagId(), searchTaskRequest.getTagKey());
            mergeTaskIds.merge(idByTag);
        }
        if (StringUtils.isNotBlank(searchTaskRequest.getMineMis())) {
            List<Integer> idByMineMis = taskPermissionsRepository.getTaskIdByAdminMis(searchTaskRequest.getMineMis());
            mergeTaskIds.merge(idByMineMis);
        }
        if (StringUtils.isNotBlank(searchTaskRequest.getAdminMis())) {
            List<Integer> idByAdminMis = taskPermissionsRepository.getTaskIdByAdminMis(searchTaskRequest.getAdminMis());
            mergeTaskIds.merge(idByAdminMis);
        }
        if (searchTaskRequest.isValidBasic() || searchTaskRequest.isAll()) {
            // 优化：如果tag已经查到了一些内容，则把他们加进下面的查询中，能够利用到主键索引
            List<Integer> currentTaskList = mergeTaskIds.get();
            if (CollectionUtils.isNotEmpty(currentTaskList)) {
                if (searchTaskRequest.getTaskIdList() == null) {
                    searchTaskRequest.setTaskIdList(Lists.newArrayList(currentTaskList));
                } else {
                    List<Integer> crossIdList = (List<Integer>)CollectionUtils.retainAll(searchTaskRequest.getTaskIdList(), currentTaskList);
                    searchTaskRequest.setTaskIdList(crossIdList);
                }
            }
            List<Integer> idByBasic = taskDAO.searchTaskList(searchTaskRequest);
            mergeTaskIds.merge(idByBasic);
        }
        List<Integer> result = mergeTaskIds.get();
        if (CollectionUtils.isNotEmpty(result)) {
            result = result.stream().filter(Objects::nonNull).collect(Collectors.toList());
            result.sort((o1, o2) -> o1.compareTo(o2) * -1);
            int offset = searchTaskRequest.getOffset() != null ? searchTaskRequest.getOffset() : 0;
            int limit = searchTaskRequest.getLimit() != null ? searchTaskRequest.getLimit() : 0;
            if (offset > result.size()) {
                return null;
            }
            if (offset > 0) {
                result = result.subList(offset, result.size());
            }
            if (limit > 0 && limit != result.size()) {
                result = result.subList(0, Math.min(limit, result.size()));
            }
        }
        return result;
    }

    @Override
    public int searchTaskCount(SearchTaskRequest searchTaskRequest) {
        SearchTaskRequest req = null;
        try {
            req = (SearchTaskRequest) BeanUtils.cloneBean(searchTaskRequest);
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException("bad SearchTaskRequest", e);
        }
        req.setOffset(null);
        req.setLimit(null);
        List<Integer> idList = searchTaskIds(req);
        return idList == null ? 0 : idList.size();
    }

    @Override
    public List<Task> getByAppId(int appId) {
        SearchTaskRequest searchTaskRequest = new SearchTaskRequest();
        searchTaskRequest.setSrcType(TaskSrcType.APP_TASK.getCode());
        searchTaskRequest.setSrcId(appId);
        List<Integer> ids = taskDAO.searchTaskList(searchTaskRequest);
        if (CollectionUtils.isEmpty(ids)) {
            return null;
        }
        return cacheService.getCacheList(ids, taskCacheFn);
    }


    private void validate(Task task) {

        Preconditions.checkArgument(task != null, "任务不能为空");
        if (StringUtils.isNotBlank(task.getGid())) {
            validGid(task.getGid());
            Integer existTaskId = taskDAO.getByGid(task.getGid());
            Preconditions.checkArgument(existTaskId == null || task.getId() == existTaskId, "任务唯一ID已被占用，任务ID: %s", existTaskId);
        }
        if (task.getSrcType() == TaskSrcType.STANDALONE) {
            Preconditions.checkArgument(StringUtils.isNotBlank(task.getName()), "任务名不能为空");
        }

        Preconditions.checkArgument(task.getOnlineStatus() != null, "无效的任务上线状态: %s", task.getOnlineStatus());
        Preconditions.checkArgument(task.getStartTime() != null, "任务上线时间不能为空");
        Preconditions.checkArgument(task.getEndTime() == null || task.getEndTime().getTime() == 0 || task.getEndTime().after(task.getStartTime()),
                "任务结束时间必须为空或晚于开始时间");
        Preconditions.checkArgument(task.getRepeatablePeriodType() != null, "任务的周期类型不能为空");

        Set<String> adminMisSet = Sets.newHashSet(task.getAdminMisList());
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(adminMisSet), "任务管理员不能为空");
        Preconditions.checkArgument(adminMisSet.size() >= 2, "任务管理员至少包含2人");
        adminMisSet.forEach(mis -> {
            Preconditions.checkArgument(StringUtils.isNotBlank(mis), "任务管理员不能包含空白mis");
            validMis(mis);
        });
        task.setAdminMisList(Lists.newArrayList(adminMisSet));

        Preconditions.checkArgument(StringUtils.isNotBlank(task.getCreatorMis()), "任务创建人不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(task.getLastUpdaterMis()), "任务更新人不能为空");
        Preconditions.checkArgument(task.getConditionComposer() != null, "任务条件组合不能为空");

        taskConditionRepository.validate(task.getConditionComposer());
        taskRewardRepository.validate(task.getRewardList());
        taskTagRepository.validate(task.getTaskTagList());

        if (CollectionUtils.isNotEmpty(task.getTaskNoticeList())) {
            for (TaskNotice taskNotice : task.getTaskNoticeList()) {
                Preconditions.checkArgument(taskNotice != null, "任务的通知列表不能包含空");
                taskNotice.validate();
            }
        }

        validateAbTest(task.getAbTest());
    }

    private void validateAbTest(AbTest abTest) {
        if (abTest != null && abTest.isEnable()) {
            Preconditions.checkArgument(abTest.getOlapeId() > 0, "不合法的AB测试olapeId: %s", abTest.getOlapeId());
            Preconditions.checkArgument(abTest.getExperimentId() > 0, "不合法的AB测试experimentId: %s", abTest.getExperimentId());
        }
    }

    private void validGid(String gid) {
        if (StringUtils.isNotBlank(gid)) {
            Preconditions.checkArgument(GID_PATTERN.matcher(gid).matches(), "任务唯一ID无效，仅支持字母、数字、横线和下划线");
        }
    }

    private void validMis(String mis) {
        if (StringUtils.isNotBlank(mis)) {
            Preconditions.checkArgument(MIS_PATTERN.matcher(mis).matches(), "任务管理员无效，仅支持字母数字: %s", mis);
        }
    }

    private Task buildTask(TaskPO taskPO, List<TaskReward> taskRewardList,
                           TaskConditionComposer taskConditionComposer,
                           List<TaskTag> taskTagList, List<String> adminMisList) {
        Task task = transformFromPO(taskPO);
        task.setRewardList(taskRewardList);
        task.setConditionComposer(taskConditionComposer);
        task.setTaskTagList(taskTagList);
        task.setAdminMisList(adminMisList);
        return task;
    }

    private Task transformFromPO(TaskPO taskPO) {
        Task task = new Task();
        task.setId(taskPO.getId());
        task.setGid(taskPO.getGid());
        task.setName(taskPO.getName());
        task.setOnlineStatus(TaskStatusEnum.getByCode(taskPO.getOnlineStatus()));
        task.setStartTime(taskPO.getStartTime());
        task.setEndTime(taskPO.getEndTime());
        task.setAutoStart(taskPO.getAutoStart() == 1);
        task.setRollbackType(TaskRollbackTypeEnum.getByCode(taskPO.getRollbackType()));
        task.setTitle(taskPO.getTitle());
        task.setSubTitle(taskPO.getSubTitle());
        task.setImageUrl(taskPO.getImageUrl());
        task.setRedirectDesc(taskPO.getRedirectDesc());
        task.setRedirectUrl(taskPO.getRedirectUrl());
        task.setRepeatablePeriodType(TaskPeriodTypeEnum.getByCode(taskPO.getRepeatablePeriodType()));
        task.setRepeatablePeriod(taskPO.getRepeatablePeriod());
        task.setRepeatableCountInPeriod(taskPO.getRepeatableCountInPeriod());
        task.setRepeatableTotalCount(taskPO.getRepeatableTotalCount());
        task.setTaskNoticeList(transformNoticeFromPO(taskPO.getTaskNoticeList()));
        task.setCustomParam(taskPO.getCustomParam());
        task.setAdminMisList(JSON.parseArray(taskPO.getAdminMisList(), String.class));
        if (StringUtils.isNotBlank(taskPO.getEnvSetting())) {
            task.setEnvSetting(JSON.parseObject(taskPO.getEnvSetting(), EnvSetting.class));
        }
        if (StringUtils.isNotBlank(taskPO.getAbTest())) {
            task.setAbTest(JSON.parseObject(taskPO.getAbTest(), AbTest.class));
        }
        task.setSrcType(TaskSrcType.getByCode(taskPO.getSrcType()));
        task.setSrcId(taskPO.getSrcId());
        task.setCreatorMis(taskPO.getCreatorMis());
        task.setLastUpdaterMis(taskPO.getLastUpdaterMis());
        task.setCreated(taskPO.getCreated());
        task.setUpdated(taskPO.getUpdated());
        return task;
    }

    private TaskPO transformToPO(Task task) {
        TaskPO taskPO = new TaskPO();

        taskPO.setId(task.getId());
        taskPO.setGid(StringUtils.defaultIfEmpty(task.getGid(), ""));
        taskPO.setName(StringUtils.defaultIfEmpty(task.getName(), ""));
        taskPO.setOnlineStatus(task.getOnlineStatus().getCode());
        taskPO.setStartTime(task.getStartTime());
        taskPO.setEndTime(task.getEndTime());
        taskPO.setAutoStart(task.isAutoStart() ? 1 : 0);
        taskPO.setRollbackType(task.getRollbackType().getCode());
        taskPO.setTitle(StringUtils.defaultIfEmpty(task.getTitle(), ""));
        taskPO.setSubTitle(StringUtils.defaultIfEmpty(task.getSubTitle(), ""));
        taskPO.setImageUrl(StringUtils.defaultIfEmpty(task.getImageUrl(), ""));
        taskPO.setRedirectDesc(StringUtils.defaultIfEmpty(task.getRedirectDesc(), ""));
        taskPO.setRedirectUrl(StringUtils.defaultIfEmpty(task.getRedirectUrl(), ""));
        taskPO.setRepeatablePeriodType(task.getRepeatablePeriodType().getCode());
        taskPO.setRepeatablePeriod(task.getRepeatablePeriod());
        taskPO.setRepeatableCountInPeriod(task.getRepeatableCountInPeriod());
        taskPO.setRepeatableTotalCount(task.getRepeatableTotalCount());
        taskPO.setTaskNoticeList(ObjectUtils.defaultIfNull(transformNoticeToPO(task.getTaskNoticeList()), Collections.<TaskNoticeWrapperPO>emptyList()));
        taskPO.setCustomParam(StringUtils.defaultIfEmpty(task.getCustomParam(), ""));
        taskPO.setAdminMisList(JSON.toJSONString(task.getAdminMisList()));
        if (task.getEnvSetting() != null) {
            taskPO.setEnvSetting(JSON.toJSONString(task.getEnvSetting()));
        }
        if (task.getAbTest() != null) {
            taskPO.setAbTest(JSON.toJSONString(task.getAbTest()));
        }
        taskPO.setSrcType(task.getSrcType() == null ? TaskSrcType.STANDALONE.getCode(): task.getSrcType().getCode());
        taskPO.setSrcId(task.getSrcId());
        taskPO.setCreatorMis(task.getCreatorMis());
        taskPO.setLastUpdaterMis(task.getLastUpdaterMis());
        taskPO.setCreated(task.getCreated());
        taskPO.setUpdated(task.getUpdated());

        return taskPO;
    }

    private List<TaskNoticeWrapperPO> transformNoticeToPO(List<TaskNotice> taskNoticeList) {
        if (CollectionUtils.isEmpty(taskNoticeList)) {
            return null;
        }
        List<TaskNoticeWrapperPO> wrapperList = Lists.newArrayList();
        for (TaskNotice taskNotice : taskNoticeList) {
            if (taskNotice == null) {
                continue;
            }
            TaskNoticeWrapperPO po = new TaskNoticeWrapperPO();
            po.setType(taskNotice.getType().getCode());
            po.setJson(JSON.toJSONString(taskNotice));
            wrapperList.add(po);
        }
        return wrapperList;
    }

    private List<TaskNotice> transformNoticeFromPO(List<TaskNoticeWrapperPO> taskNoticeWrapperList) {
        if (CollectionUtils.isEmpty(taskNoticeWrapperList)) {
            return null;
        }
        List<TaskNotice> taskNoticeList = Lists.newArrayList();
        for (TaskNoticeWrapperPO wrapperPO : taskNoticeWrapperList) {
            if (wrapperPO == null) {
                continue;
            }
            TaskNotice notice = null;
            try {
                TaskNoticeTypeEnum noticeTypeEnum = TaskNoticeTypeEnum.getByCode(wrapperPO.getType());
                if (noticeTypeEnum != null) {
                    notice = JSON.parseObject(wrapperPO.getJson(), noticeTypeEnum.getNoticeClass());
                } else {
                    LOGGER.error("not supported notice type, notice: {}", wrapperPO);
                }
            } catch (Exception e) {
                LOGGER.error("parse task notice failed, noticeWrapper: {}", wrapperPO, e);
            }
            if (notice != null) {
                taskNoticeList.add(notice);
            }
        }
        return taskNoticeList;
    }

}
