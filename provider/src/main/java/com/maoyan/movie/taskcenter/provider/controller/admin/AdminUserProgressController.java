package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressBiz;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskSrcType;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardMiaoCoinDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.domain.user.reward.RewardCouponStatusEnum;
import com.maoyan.movie.taskcenter.domain.user.reward.UserCouponReward;
import com.maoyan.movie.taskcenter.domain.user.reward.UserMiaoCoinReward;
import com.maoyan.movie.taskcenter.domain.user.reward.UserReward;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgressStatusEnum;
import com.maoyan.movie.taskcenter.provider.controller.vo.user.UserTaskProgressDetailVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.user.c.UserProgressVO;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.provider.utils.web.Paging;
import com.maoyan.movie.taskcenter.service.user.IRewardRecordRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/taskcenter/user/progress")
public class AdminUserProgressController {

    @Resource
    private ITaskBiz taskBiz;
    @Resource
    private IAppBiz appBiz;
    @Resource
    private IUserProgressBiz userProgressBiz;
    @Resource
    private IRewardRecordRepository rewardRecordRepository;

    @RequestMapping(value = "/list.json", method = RequestMethod.GET)
    public ApiResponse getUserTaskProgressList(@RequestParam(value = "userId") long userId,
                                               @RequestParam(value = "appId", required = false, defaultValue = "") String appId,
                                               @RequestParam(value = "taskGid", required = false, defaultValue = "") String taskGid,
                                               @RequestParam(value = "taskId", required = false, defaultValue = "-1") int taskId,
                                               @RequestParam(value = "startTime", required = false, defaultValue = "-1") long startTime,
                                               @RequestParam(value = "endTime", required = false, defaultValue = "-1") long endTime,
                                               @RequestParam(value = "status", required = false, defaultValue = "-1") int status,
                                               @RequestParam(value = "offset", required = false, defaultValue = "0") int offset,
                                               @RequestParam(value = "limit", required = false, defaultValue = "10") int limit,
                                               @RequestParam("loginMis") String loginMis) throws IOException {
        List<UserTaskProgressDetailVO> taskProgressList = Lists.newArrayList();

        TaskUserProgressStatusEnum statusEnum = TaskUserProgressStatusEnum.getByCode(status);

        int total = 0;
        if (StringUtils.isNotEmpty(appId)) {
            AppWithTasks appWithTasks = appBiz.getAppWithTasks(appId);
            if (appWithTasks == null || appWithTasks.getApp() == null) {
                throw new BizException(403, "应用不存在");
            }
            List<Task> taskList = taskBiz.getTaskByAppId(appWithTasks.getApp().getId());
            if (CollectionUtils.isEmpty(taskList)) {
                throw new BizException(403, "未找到应用相关的任务");
            }
            keepAppTaskOrder(appWithTasks, taskList);
            for (Task task : taskList) {
                List<UserTaskProgressDetailVO> progressDetailList = getUserTaskProgressDetailList(userId, task, statusEnum, startTime, endTime, offset, limit);
                if (progressDetailList != null) {
                    taskProgressList.addAll(progressDetailList);
                }
            }
            // app的暂时用不到，先写成全量，后面再改造成传入多个任务id再排序的分页
            total = taskProgressList.size();
            taskProgressList = taskProgressList.stream().skip(offset).limit(limit).collect(Collectors.toList());

        } else if (StringUtils.isNotEmpty(taskGid)) {
            Task task = taskBiz.getTask(taskGid);
            if (task == null) {
                throw new BizException(403, "任务不存在");
            }
            List<UserTaskProgressDetailVO> progressDetailList = getUserTaskProgressDetailList(userId, task, statusEnum, startTime, endTime, offset, limit);
            if (progressDetailList != null) {
                taskProgressList.addAll(progressDetailList);
            }
            total = getUserTaskProgressDetailListTotal(userId, task, statusEnum, startTime, endTime);
        } else if (taskId > 0) {
            Task task = taskBiz.getTask(taskId);
            if (task == null) {
                throw new BizException(403, "任务不存在");
            }
            List<UserTaskProgressDetailVO> progressDetailList = getUserTaskProgressDetailList(userId, task, statusEnum, startTime, endTime, offset, limit);
            if (progressDetailList != null) {
                taskProgressList.addAll(progressDetailList);
            }
            total = getUserTaskProgressDetailListTotal(userId, task, statusEnum, startTime, endTime);
        } else {
            throw new BizException(403, "请填写任务或应用的ID");
        }

        return ApiResponse.buildSuccess(taskProgressList, new Paging(offset, limit, total, offset + limit < total));
    }

    private List<UserTaskProgressDetailVO> getUserTaskProgressDetailList(long userId, Task task,
                                                                         TaskUserProgressStatusEnum statusEnum,
                                                                         long startTime, long endTime,
                                                                         int offset, int limit) {
        Date startTimeDate = startTime > 0 ? new Date(startTime) : null;
        Date endTimeDate = endTime > 0 ? new Date(endTime) : null;
        List<TaskUserProgress> progressList = userProgressBiz.getProgressListInTimeRange(userId, task.getId(), statusEnum,
                startTimeDate, endTimeDate, offset, limit);
        if (CollectionUtils.isEmpty(progressList)) {
            return null;
        }
        Map<Integer, String> appNames = Collections.emptyMap();
        if (task.getSrcType() == TaskSrcType.APP_TASK) {
            appNames = appBiz.getAppNames(Lists.newArrayList(task.getSrcId()));
        }
        List<UserTaskProgressDetailVO> progressDetailList = Lists.newArrayList();
        for (TaskUserProgress progress : progressList) {
            UserTaskProgressDetailVO tpVO = new UserTaskProgressDetailVO();
            tpVO.setTaskProgressId(progress.getTaskProgressId());

            tpVO.setTaskId(task.getId());
            tpVO.setTaskName(task.getName());
            tpVO.setTaskGid(task.getGid());
            tpVO.setTaskSrcType(task.getSrcType().getCode());
            tpVO.setTaskSrcId(task.getSrcId());
            tpVO.setTaskSrcName(appNames.get(task.getSrcId()));

            tpVO.setUserId(userId);
            tpVO.setChannelId(progress.getChannelId());
            tpVO.setFinished(progress.isFinished());
            tpVO.setCreateTime(progress.getCreatedTime().getTime());
            tpVO.setFinishTime(progress.getFinishedTime() != null ? progress.getFinishedTime().getTime() : 0);

            if (progress.getConditionProgressMap() != null) {
                tpVO.setConditionProgressList(getUserTaskConditionProgressList(task, progress));
            }

            List<UserTaskProgressDetailVO.RewardDetailVO> rewardDetailList = getUserTaskRewardList(userId, task, progress);
            if (CollectionUtils.isNotEmpty(rewardDetailList)) {
                tpVO.setRewardList(rewardDetailList);
            }
            progressDetailList.add(tpVO);
        }
        return progressDetailList;
    }

    private int getUserTaskProgressDetailListTotal(long userId, Task task,
                                                   TaskUserProgressStatusEnum statusEnum,
                                                   long startTime, long endTime) {
        Date startTimeDate = startTime > 0 ? new Date(startTime) : null;
        Date endTimeDate = endTime > 0 ? new Date(endTime) : null;
        return userProgressBiz.getProgressListTotalInTimeRange(userId, task.getId(), statusEnum,
                startTimeDate, endTimeDate);
    }

    private List<UserTaskProgressDetailVO.RewardDetailVO> getUserTaskRewardList(long userId, Task task, TaskUserProgress progress) {
        List<UserReward> rewardList = rewardRecordRepository.getRecordList(task.getId(), progress.getTaskProgressId(), userId);
        if (rewardList == null) {
            rewardList = Lists.newArrayList();
        }
        // TODO 测试
        UserReward ur1 = new UserReward();
        ur1.setDeliverTime(new Date());
        UserMiaoCoinReward md = new UserMiaoCoinReward();
        md.setSendStatus(0);
        md.setFinalNum(10);
        md.setExpectNum(20);
        md.setBeforeNumDaily(50);
        ur1.setRewardDetail(md);
        rewardList.add(ur1);

        UserReward ur2 = new UserReward();
        ur2.setDeliverTime(new Date());
        UserCouponReward cd = new UserCouponReward();
        cd.setCouponProjectId(111);
        cd.setCouponProjectStatus(0);
        cd.setCouponProjectId(222);
        cd.setCouponProjectStatus(1);
        ur2.setRewardDetail(cd);
        rewardList.add(ur2);
        if (CollectionUtils.isEmpty(rewardList)) {
            return null;
        }
        return rewardList.stream().map(userReward -> {
            TaskReward taskReward = null;
            if (task.getRewardList() != null) {
                taskReward = task.getRewardList().stream().filter(r -> r.getType() == userReward.getRewardDetail().getType()).findFirst().orElse(null);
            }
            UserTaskProgressDetailVO.RewardDetailVO rdVO = new UserTaskProgressDetailVO.RewardDetailVO();
            if (taskReward != null) {
                rdVO.setTitle(taskReward.getTitle());
            }
            if (userReward.getDeliverStatus() == 0) {
                if (userReward.getDeliverTime() != null) {
                    rdVO.setDeliverTime(userReward.getDeliverTime().getTime());
                }
            }
            rdVO.setType(userReward.getRewardDetail().getType().getCode());
            if (userReward.getRewardDetail().getType() == TaskRewardTypeEnum.COUPON) {
                UserCouponReward cr = (UserCouponReward) userReward.getRewardDetail();
                rdVO.setDetailDesc(String.format("%s%d-%s%d",
                        RewardCouponStatusEnum.getByCode(cr.getCouponProjectStatus()).getDesc(),
                        cr.getCouponProjectId(),
                        RewardCouponStatusEnum.getByCode(cr.getRiskCouponProjectStatus()).getDesc(),
                        cr.getRiskCouponProjectId()));

            } else if (userReward.getRewardDetail().getType() == TaskRewardTypeEnum.MIAO_COIN) {
                UserMiaoCoinReward mr = (UserMiaoCoinReward) userReward.getRewardDetail();
                String sendDesc = String.format("%s%d/%d",
                        RewardCouponStatusEnum.getByCode(mr.getSendStatus()).getDesc(),
                        mr.getFinalNum(),
                        mr.getExpectNum()
                );
                if (taskReward != null && taskReward.getDetail() != null) {
                    TaskRewardMiaoCoinDetail tmDetail = (TaskRewardMiaoCoinDetail) taskReward.getDetail();
                    if (tmDetail.getLimitDaily() > 0) {
                        sendDesc = String.format("%s 发放前当日已发放%d", sendDesc, mr.getBeforeNumDaily());
                    }
                }
                rdVO.setDetailDesc(sendDesc);

            } else {
                rdVO.setDetailDesc("<未知奖励内容>");
            }
            return rdVO;
        }).collect(Collectors.toList());
    }

    private List<UserTaskProgressDetailVO.ConditionProgressVO> getUserTaskConditionProgressList(Task task, TaskUserProgress progress) {
        if (progress.getConditionProgressMap() == null || progress.getConditionProgressMap().isEmpty()) {
            return null;
        }
        return progress.getConditionProgressMap().values().stream().
                map(cp -> {
                    TaskCondition taskCondition = null;
                    if (task.getConditionComposer() != null && task.getConditionComposer().getTaskConditionList() != null) {
                        taskCondition = task.getConditionComposer().getTaskConditionList().stream().
                                filter(c -> c.getId() == cp.getTaskConditionId()).findFirst().orElse(null);
                    }

                    UserTaskProgressDetailVO.ConditionProgressVO cVO = new UserTaskProgressDetailVO.ConditionProgressVO();
                    cVO.setTaskConditionId(cp.getTaskConditionId());
                    if (taskCondition != null) {
                        cVO.setConditionTitle(taskCondition.getTitle());
                        cVO.setTargetValue(taskCondition.getTargetNum());
                    }

                    cVO.setTaskConditionProgressId(cp.getTaskConditionProgressId());
                    cVO.setFinished(cp.isFinished());
                    cVO.setFinishedTime(cp.getFinishedTime() != null ? cp.getFinishedTime().getTime() : 0);
                    cVO.setCurrentValue(cp.getCurrentValue());

                    if (cp.getRelatedBizRecordMap() != null && !cp.getRelatedBizRecordMap().isEmpty()) {
                        cVO.setRecordList(cp.getRelatedBizRecordMap().values().stream().
                                map(record -> {
                                    UserTaskProgressDetailVO.ConditionProgressRecordVO recordVO = new UserTaskProgressDetailVO.ConditionProgressRecordVO();
                                    recordVO.setBizType(record.getBizType());
                                    recordVO.setBizId(record.getBizId());
                                    recordVO.setCount(record.getCount());
                                    recordVO.setIdempotentKey(record.getIdempotentKey());
                                    recordVO.setEventTime(record.getEventTime() != null ? record.getEventTime().getTime() : 0);
                                    recordVO.setCreated(record.getCreated() != null ? record.getCreated().getTime() : 0);
                                    return recordVO;
                                }).collect(Collectors.toList()));
                    }
                    return cVO;
                })
                .collect(Collectors.toList());
    }

    private void keepAppTaskOrder(AppWithTasks appWithTasks, List<Task> taskList) {
        if (taskList.size() > 1) {
            Map<Integer, Integer> taskInstanceIdToPosition = Maps.newHashMap();
            for (int i = 0; i < appWithTasks.getTaskList().size(); i++) {
                taskInstanceIdToPosition.put(appWithTasks.getTaskList().get(i).getInstanceTaskId(), i);
            }
            taskList.sort(Comparator.comparingInt(o -> taskInstanceIdToPosition.get(o.getId())));
        }
    }
}
