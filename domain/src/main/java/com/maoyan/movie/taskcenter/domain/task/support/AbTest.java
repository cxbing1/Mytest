package com.maoyan.movie.taskcenter.domain.task.support;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * AB测试内容
 */
@Data
@NoArgsConstructor
public class AbTest implements Serializable {

    private static final long serialVersionUID = -2348252340548151287L;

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

    public AbTest(AbTest other) {
        this.enable = other.enable;
        this.olapeId = other.olapeId;
        this.experimentId = other.experimentId;
        this.process = other.process;
    }
}
