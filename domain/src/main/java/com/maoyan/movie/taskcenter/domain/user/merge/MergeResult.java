package com.maoyan.movie.taskcenter.domain.user.merge;

/**
 * @Author wuwenliang
 * @Date 2020/7/28 下午2:33
 * @Email wuwenliang02@maoyan.com
 */
public class MergeResult {

    private int updateTaskProgressCount;

    private int addTaskProgressCount;

    private int deleteTaskProgressCount;

    private int updateConditionProgressCount;

    private int addConditionProgressCount;

    private int deleteConditionProgressCount;

    private int updateConditionProgressRecordCount;

    private int addConditionProgressRecordCount;

    private int deleteConditionProgressRecordCount;

    public void mergeResult(MergeResult newResult) {
        this.updateTaskProgressCount += newResult.getUpdateTaskProgressCount();
        this.addTaskProgressCount += newResult.getAddTaskProgressCount();
        this.deleteTaskProgressCount += newResult.getDeleteTaskProgressCount();
        this.updateConditionProgressCount += newResult.getUpdateConditionProgressCount();
        this.addConditionProgressCount += newResult.getAddConditionProgressCount();
        this.deleteConditionProgressCount += newResult.getDeleteConditionProgressCount();
        this.updateConditionProgressRecordCount += newResult.getUpdateConditionProgressRecordCount();
        this.addConditionProgressRecordCount += newResult.getAddConditionProgressRecordCount();
        this.deleteConditionProgressRecordCount += newResult.getDeleteConditionProgressRecordCount();
    }

    public int getUpdateTaskProgressCount() {
        return updateTaskProgressCount;
    }

    public void setUpdateTaskProgressCount(int updateTaskProgressCount) {
        this.updateTaskProgressCount = updateTaskProgressCount;
    }

    public int getAddTaskProgressCount() {
        return addTaskProgressCount;
    }

    public void setAddTaskProgressCount(int addTaskProgressCount) {
        this.addTaskProgressCount = addTaskProgressCount;
    }

    public int getDeleteTaskProgressCount() {
        return deleteTaskProgressCount;
    }

    public void setDeleteTaskProgressCount(int deleteTaskProgressCount) {
        this.deleteTaskProgressCount = deleteTaskProgressCount;
    }

    public int getUpdateConditionProgressCount() {
        return updateConditionProgressCount;
    }

    public void setUpdateConditionProgressCount(int updateConditionProgressCount) {
        this.updateConditionProgressCount = updateConditionProgressCount;
    }

    public int getAddConditionProgressCount() {
        return addConditionProgressCount;
    }

    public void setAddConditionProgressCount(int addConditionProgressCount) {
        this.addConditionProgressCount = addConditionProgressCount;
    }

    public int getDeleteConditionProgressCount() {
        return deleteConditionProgressCount;
    }

    public void setDeleteConditionProgressCount(int deleteConditionProgressCount) {
        this.deleteConditionProgressCount = deleteConditionProgressCount;
    }

    public int getUpdateConditionProgressRecordCount() {
        return updateConditionProgressRecordCount;
    }

    public void setUpdateConditionProgressRecordCount(int updateConditionProgressRecordCount) {
        this.updateConditionProgressRecordCount = updateConditionProgressRecordCount;
    }

    public int getAddConditionProgressRecordCount() {
        return addConditionProgressRecordCount;
    }

    public void setAddConditionProgressRecordCount(int addConditionProgressRecordCount) {
        this.addConditionProgressRecordCount = addConditionProgressRecordCount;
    }

    public int getDeleteConditionProgressRecordCount() {
        return deleteConditionProgressRecordCount;
    }

    public void setDeleteConditionProgressRecordCount(int deleteConditionProgressRecordCount) {
        this.deleteConditionProgressRecordCount = deleteConditionProgressRecordCount;
    }
}
