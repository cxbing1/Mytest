package com.maoyan.movie.taskcenter.domain.user.taskprogress.support;

import org.apache.commons.lang3.tuple.Pair;

/**
 * 分表缓存key信息对
 *
 * @Author wuwenliang
 * @Date 2020/6/1 下午5:21
 * @Email wuwenliang02@maoyan.com
 */
public class ShardCacheKeyPair<L, R> extends Pair<L, R> {

    private static final long serialVersionUID = 4718937707978973978L;

    private L primaryKey;

    private R dimensionId;

    public ShardCacheKeyPair(L primaryKey, R dimensionId) {
        super();
        this.primaryKey = primaryKey;
        this.dimensionId = dimensionId;
    }

    @Override
    public L getLeft() {
        return primaryKey;
    }

    @Override
    public R getRight() {
        return dimensionId;
    }

    @Override
    public R setValue(R value) {
        R oldValue = dimensionId;
        dimensionId = value;
        return oldValue;
    }
}
