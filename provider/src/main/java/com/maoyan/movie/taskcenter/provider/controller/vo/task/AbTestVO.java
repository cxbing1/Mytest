package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.maoyan.movie.taskcenter.domain.task.support.AbTest;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class AbTestVO {

    /**
     * 是否启用
     */
    private boolean enable;

    /**
     * 实验olape
     */
    private long olapeId;

    /**
     * 实现experimentId
     */
    private long experimentId;

    /**
     * 命中新策略时，是否执行，true执行，false不执行
     */
    private boolean process;

    public AbTestVO(AbTest abTest, boolean isClone) {
        this.enable = abTest.isEnable();
        this.olapeId = abTest.getOlapeId();
        this.experimentId = abTest.getExperimentId();
        this.process = abTest.isProcess();
    }

    public AbTest toAbTest() {
        AbTest abTest = new AbTest();
        abTest.setEnable(this.enable);
        abTest.setOlapeId(this.olapeId);
        abTest.setExperimentId(this.experimentId);
        abTest.setProcess(this.process);
        return abTest;
    }
}
