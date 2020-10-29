package com.maoyan.movie.taskcenter.domain.user.merge;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Author wuwenliang
 * @Date 2020/7/28 下午2:33
 * @Email wuwenliang02@maoyan.com
 */
public class MergeResult {

    private AtomicInteger updateTaskProgressCount = new AtomicInteger(0);

    private AtomicInteger addTaskProgressCount = new AtomicInteger(0);

    private AtomicInteger deleteTaskProgressCount = new AtomicInteger(0);

    private AtomicInteger updateConditionProgressCount = new AtomicInteger(0);

    private AtomicInteger addConditionProgressCount = new AtomicInteger(0);

    private AtomicInteger deleteConditionProgressCount = new AtomicInteger(0);

    private AtomicInteger updateConditionProgressRecordCount = new AtomicInteger(0);

    private AtomicInteger addConditionProgressRecordCount = new AtomicInteger(0);

    private AtomicInteger deleteConditionProgressRecordCount = new AtomicInteger(0);

    public void mergeResult(MergeResult newResult) {
        if (newResult == null) {
            return;
        }
        this.updateTaskProgressCount.addAndGet(newResult.getUpdateTaskProgressCount().get());
        this.addTaskProgressCount.addAndGet(newResult.getAddTaskProgressCount().get());
        this.deleteTaskProgressCount.addAndGet(newResult.getDeleteTaskProgressCount().get());
        this.updateConditionProgressCount.addAndGet(newResult.getUpdateConditionProgressCount().get());
        this.addConditionProgressCount.addAndGet(newResult.getAddConditionProgressCount().get());
        this.deleteConditionProgressCount.addAndGet(newResult.getDeleteConditionProgressCount().get());
        this.updateConditionProgressRecordCount.addAndGet(newResult.getUpdateConditionProgressRecordCount().get());
        this.addConditionProgressRecordCount.addAndGet(newResult.getAddConditionProgressRecordCount().get());
        this.deleteConditionProgressRecordCount.addAndGet(newResult.getDeleteConditionProgressRecordCount().get());
    }

    public AtomicInteger getUpdateTaskProgressCount() {
        return updateTaskProgressCount;
    }

    public AtomicInteger getAddTaskProgressCount() {
        return addTaskProgressCount;
    }

    public AtomicInteger getDeleteTaskProgressCount() {
        return deleteTaskProgressCount;
    }

    public AtomicInteger getUpdateConditionProgressCount() {
        return updateConditionProgressCount;
    }

    public AtomicInteger getAddConditionProgressCount() {
        return addConditionProgressCount;
    }

    public AtomicInteger getDeleteConditionProgressCount() {
        return deleteConditionProgressCount;
    }

    public AtomicInteger getUpdateConditionProgressRecordCount() {
        return updateConditionProgressRecordCount;
    }

    public AtomicInteger getAddConditionProgressRecordCount() {
        return addConditionProgressRecordCount;
    }

    public AtomicInteger getDeleteConditionProgressRecordCount() {
        return deleteConditionProgressRecordCount;
    }

    @Override
    public String toString() {
        return "MergeResult{" +
                "taskProgress更新" + updateTaskProgressCount.get() + "条" +
                ", 新增" + addTaskProgressCount.get() + "条" +
                ", 删除" + deleteTaskProgressCount.get() + "条" +
                ", conditionProgress更新" + updateConditionProgressCount.get() + "条" +
                ", 新增" + addConditionProgressCount.get() + "条" +
                ", 删除" + deleteConditionProgressCount.get() + "条" +
                ", record更新" + updateConditionProgressRecordCount.get() + "条" +
                ", 新增" + addConditionProgressRecordCount.get() + "条" +
                ", 删除" + deleteConditionProgressRecordCount.get() + "条" +
                '}';
    }
}
