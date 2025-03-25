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

    public AbTestVO(AbTest abTest, boolean isClone) {
        this.enable = abTest.isEnable();
        this.olapeId = abTest.getOlapeId();
        this.experimentId = abTest.getExperimentId();
    }
}
