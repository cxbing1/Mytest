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
        strategyMap.put(rollbackDisableStrategy.getTaskRollbackType(), rollbackDisableStrategy);

        RollbackBeforeCompletedStrategy rollbackBeforeCompletedStrategy = new RollbackBeforeCompletedStrategy();
        strategyMap.put(rollbackBeforeCompletedStrategy.getTaskRollbackType(), rollbackBeforeCompletedStrategy);

        RollbackSingleStepTaskStrategy rollbackSingleStepTaskStrategy = new RollbackSingleStepTaskStrategy();
        strategyMap.put(rollbackSingleStepTaskStrategy.getTaskRollbackType(), rollbackSingleStepTaskStrategy);
    }

    public static AbstractRollbackStrategy getStrategy(TaskRollbackTypeEnum rollbackType) {
        return rollbackStrategyFactory.strategyMap.get(rollbackType);
    }
}
