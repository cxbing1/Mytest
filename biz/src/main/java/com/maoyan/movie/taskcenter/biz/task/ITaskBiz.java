package com.maoyan.movie.taskcenter.biz.task;

import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskSrcType;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.TaskRunningStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;

import java.util.Date;
import java.util.List;

/**
 * 对应任务的处理
 * 实际上是将任务的各种方法，挪到了这个任务模块上
 */
public interface ITaskBiz {

    void addTask(Task task, String mis, TaskSrcType addType);

    void updateTask(Task task, String mis, boolean forceUpdate, TaskSrcType updateSource);

    void removeTask(int taskId, String mis, TaskSrcType updateSource);

    void setTaskStatus(Task task, TaskStatusEnum status, String mis, TaskSrcType updateSource);

    Task getTask(int taskId);

    Task getTask(String gid);

    /**
     * 是否在线上环境跳过该用户的任务处理
     */
    boolean isSkippingProdEnv(Task task, long userId);

    @Deprecated
    Task getTaskDetail(int taskId);

    /**
     * 获取标签相关的任务
     * @param tagId 标签id
     * @param tagKey 标签副键
     * @param isRunningOnly 是否仅查询运行中的任务
     * @return 任务列表
     */
    List<Task> getTaskByTags(int tagId, String tagKey, boolean isRunningOnly);

    /**
     * 搜索任务ID列表
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     *
     * @param searchTaskRequest
     * @return
     */
    List<Task> searchTaskList(SearchTaskRequest searchTaskRequest);

    /**
     * 搜索任务数量
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     * @param searchTaskRequest
     * @return
     */
    int searchTaskCount(SearchTaskRequest searchTaskRequest);

    /**
     * 获取任务当前详细的运行状态
     * @return
     */
    TaskRunningStatusEnum getTaskRunningStatus(Task task);

    /**
     * 获取任务在指定时间的详细的运行状态
     * @return
     */
    TaskRunningStatusEnum getTaskRunningStatus(Task task, Date atDate);

    /**
     * 判断任务是否在进行中
     * @return
     */
    boolean isTaskRunning(Task task);

    /**
     * 判断任务在date时间时，是否处于进行中
     * @return
     */
    boolean isTaskRunning(Task task, Date atDate);

    /**
     * 获取taskId对应的在进行中的任务
     * @param taskId
     * @return
     */
    Task getRunningTask(int taskId);

    /**
     * 获取taskId对应的在某时刻进行中的任务
     * @param taskId
     * @param atDate
     * @return
     */
    Task getRunningTask(int taskId, Date atDate);

    /**
     * 判断任务是否需要该用户事件
     * @param task
     * @param userEvent
     * @return
     */
    boolean checkTaskCustomRules(Task task, UserEvent userEvent);

    /**
     * 尝试通过事件计算任务
     */
    UserTaskProcessResult processTaskByEvent(Task task, UserEvent userEvent, Event event);

    /**
     * 计算用户的未完成的动态任务进度，一个时间点仅存在一个
     * @param userId
     * @param task
     * @param progressAtTime 未完成的动态进度对应的时间点
     * @return
     */
    TaskUserProgress getCurrentDynamicProgress(long userId, int channelId, Task task, long progressAtTime);

    Date calculateTaskThisPeriodStartTime(Task task, long eventTime);

    Date calculateTaskThisPeriodEndTime(Task task, long eventTime);

    /**
     * 获取应用相关的任务
     * @param appId
     * @return
     */
    List<Task> getTaskByAppId(int appId);
}
