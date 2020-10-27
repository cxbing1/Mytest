package com.maoyan.movie.taskcenter.domain.user.merge;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Author wuwenliang
 * @Date 2020/7/28 下午2:33
 * @Email wuwenliang02@maoyan.com
 */
public class MergeResult {

    private AtomicInteger updateTaskProgressCount = new AtomicInteger();

    private AtomicInteger addTaskProgressCount = new AtomicInteger();

    private AtomicInteger deleteTaskProgressCount = new AtomicInteger();

    private AtomicInteger updateConditionProgressCount = new AtomicInteger();

    private AtomicInteger addConditionProgressCount = new AtomicInteger();

    private AtomicInteger deleteConditionProgressCount = new AtomicInteger();

    private AtomicInteger updateConditionProgressRecordCount = new AtomicInteger();

    private AtomicInteger addConditionProgressRecordCount = new AtomicInteger();

    private AtomicInteger deleteConditionProgressRecordCount = new AtomicInteger();

    public void mergeResult(MergeResult newResult) {
        this.updateTaskProgressCount.addAndGet(newResult.getUpdateTaskProgressCount());
        this.addTaskProgressCount.addAndGet(newResult.getAddTaskProgressCount());
        this.deleteTaskProgressCount.addAndGet(newResult.getDeleteTaskProgressCount());
        this.updateConditionProgressCount.addAndGet(newResult.getUpdateConditionProgressCount());
        this.addConditionProgressCount.addAndGet(newResult.getAddConditionProgressCount());
        this.deleteConditionProgressCount.addAndGet(newResult.getDeleteConditionProgressCount());
        this.updateConditionProgressRecordCount.addAndGet(newResult.getUpdateConditionProgressRecordCount());
        this.addConditionProgressRecordCount.addAndGet(newResult.getAddConditionProgressRecordCount());
        this.deleteConditionProgressRecordCount.addAndGet(newResult.getDeleteConditionProgressRecordCount());
    }

    public int getUpdateTaskProgressCount() {
        return updateTaskProgressCount.get();
    }

    public void setUpdateTaskProgressCount(int updateTaskProgressCount) {
        this.updateTaskProgressCount.set(updateTaskProgressCount);
    }

    public int getAddTaskProgressCount() {
        return addTaskProgressCount.get();
    }

    public void setAddTaskProgressCount(int addTaskProgressCount) {
        this.addTaskProgressCount.set(addTaskProgressCount);
    }

    public int getDeleteTaskProgressCount() {
        return deleteTaskProgressCount.get();
    }

    public void setDeleteTaskProgressCount(int deleteTaskProgressCount) {
        this.deleteTaskProgressCount.set(deleteTaskProgressCount);
    }

    public int getUpdateConditionProgressCount() {
        return updateConditionProgressCount.get();
    }

    public void setUpdateConditionProgressCount(int updateConditionProgressCount) {
        this.updateConditionProgressCount.set(updateConditionProgressCount);
    }

    public int getAddConditionProgressCount() {
        return addConditionProgressCount.get();
    }

    public void setAddConditionProgressCount(int addConditionProgressCount) {
        this.addConditionProgressCount.set(addConditionProgressCount);
    }

    public int getDeleteConditionProgressCount() {
        return deleteConditionProgressCount.get();
    }

    public void setDeleteConditionProgressCount(int deleteConditionProgressCount) {
        this.deleteConditionProgressCount.set(deleteConditionProgressCount);
    }

    public int getUpdateConditionProgressRecordCount() {
        return updateConditionProgressRecordCount.get();
    }

    public void setUpdateConditionProgressRecordCount(int updateConditionProgressRecordCount) {
        this.updateConditionProgressRecordCount.set(updateConditionProgressRecordCount);
    }

    public int getAddConditionProgressRecordCount() {
        return addConditionProgressRecordCount.get();
    }

    public void setAddConditionProgressRecordCount(int addConditionProgressRecordCount) {
        this.addConditionProgressRecordCount.set(addConditionProgressRecordCount);
    }

    public int getDeleteConditionProgressRecordCount() {
        return deleteConditionProgressRecordCount.get();
    }

    public void setDeleteConditionProgressRecordCount(int deleteConditionProgressRecordCount) {
        this.deleteConditionProgressRecordCount.set(deleteConditionProgressRecordCount);
    }
}
