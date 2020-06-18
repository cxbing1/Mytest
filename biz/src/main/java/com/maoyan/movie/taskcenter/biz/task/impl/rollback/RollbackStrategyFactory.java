package com.maoyan.movie.taskcenter.biz.task.impl.rollback;

import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author wuwenliang
 * @Date 2020/6/18 下午1:14
 * @Email wuwenliang02@maoyan.com
 */
public class RollbackStrategyFactory {

    private static RollbackStrategyFactory rollbackStrategyFactory = new RollbackStrategyFactory();

    private Map<TaskRollbackTypeEnum, AbstractRollbackStrategy> strategyMap;

    private RollbackStrategyFactory() {
        strategyMap = new HashMap<>(TaskRollbackTypeEnum.values().length);
        RollbackDisableStrategy rollbackDisableStrategy = new RollbackDisableStrategy();
        RollbackBeforeCompletedStrategy rollbackBeforeCompletedStrategy = new RollbackBeforeCompletedStrategy();
        RollbackOnceConditionAndOnceTargetStrategy rollbackOnceConditionAndOnceTargetStrategy = new RollbackOnceConditionAndOnceTargetStrategy();
        strategyMap.put(rollbackDisableStrategy.getTaskRollbackType(), rollbackBeforeCompletedStrategy);
        strategyMap.put(rollbackBeforeCompletedStrategy.getTaskRollbackType(), rollbackBeforeCompletedStrategy);
        strategyMap.put(rollbackOnceConditionAndOnceTargetStrategy.getTaskRollbackType(), rollbackOnceConditionAndOnceTargetStrategy);
    }

    public static RollbackStrategyFactory getInstance() {
        return rollbackStrategyFactory;
    }

    public AbstractRollbackStrategy getStrategy(TaskRollbackTypeEnum rollbackType) {
        return strategyMap.get(rollbackType);
    }
}
