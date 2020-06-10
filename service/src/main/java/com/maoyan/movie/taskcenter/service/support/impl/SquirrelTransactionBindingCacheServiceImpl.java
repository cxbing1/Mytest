package com.maoyan.movie.taskcenter.service.support.impl;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.TransactionUtils;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("squirrelTransactionBindingCacheService")
public class SquirrelTransactionBindingCacheServiceImpl implements ISquirrelTransactionBindingCacheService {

    private Logger LOGGER = LoggerFactory.getLogger(SquirrelTransactionBindingCacheServiceImpl.class);

    @Resource
    private RedisStoreClient redisClient;

    @Override
    public <K, V> V getCache(K k, Fn<K, V> fn) {
        if (k == null) {
            return null;
        }
        V value = redisClient.get(new StoreKey(fn.category(), fn.key(k)));
        if (value != null) {
            return value;
        }
        return getWithPut(k, fn);
    }

    @Override
    public <K, V> V put(K k, V v, Fn<K, V> fn) {
        try {
            if (v != null) {
                TransactionUtils.appendAfterCommit(() -> redisClient.set(new StoreKey(fn.category(), fn.key(k)), v, fn.timeOut(v)));
                return v;
            }
        } catch (Exception e) {
            LOGGER.error("SquirrelTransactionBindingCacheServiceImpl.put", e);
        }
        LOGGER.error("SquirrelTransactionBindingCacheServiceImpl.put category: {}, key:{}, value:null", fn.category(), fn.key(k));
        return null;
    }

    @Override
    public <K, V> List<V> getCacheList(List<K> keys, Fn<K, V> fn) {
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }
        try {
            List<StoreKey> storeKeyList = keys.stream().map(key -> new StoreKey(fn.category(), fn.key(key))).collect(Collectors.toList());
            Map<StoreKey, V> map = redisClient.multiGet(storeKeyList);
            List<V> list = Lists.newArrayListWithExpectedSize(keys.size());
            keys.forEach(it -> {
                V v = map.get(it);
                if (v == null) {
                    v = getWithPut(it, fn);
                }
                if (v != null) {
                    list.add(v);
                }
            });
            return list;
        } catch (Exception e) {
            LOGGER.error("SquirrelTransactionBindingCacheServiceImpl.getCacheList", e);
        }
        return null;
    }

    @Override
    public <K, V> Map<K, V> getCacheMap(List<K> keys, Fn<K, V> fn) {
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }
        try {
            List<StoreKey> storeKeyList = Lists.newArrayList();
            Map<StoreKey, K> skeyMap = new HashMap<>();
            keys.forEach(key -> {
                StoreKey storeKey = new StoreKey(fn.category(), fn.key(key));
                storeKeyList.add(storeKey);
                skeyMap.put(storeKey, key);
            });
            Map<StoreKey, V> smap = redisClient.multiGet(storeKeyList);
            if (smap.size() != keys.size()) {
                smap.forEach((skey, value) -> {
                    V v = smap.get(skey);
                    if (v != null) {
                        return;
                    }
                    v = getWithPut(skeyMap.get(skey), fn);
                    if (v != null) {
                        smap.put(skey, v);
                    } else {
                        smap.remove(skey);
                    }
                });
            }
            return smap.entrySet().stream().collect(Collectors.toMap(e -> skeyMap.get(e.getKey()), Map.Entry::getValue));
        } catch (Exception e) {
            LOGGER.error("SquirrelTransactionBindingCacheServiceImpl.getCacheMap", e);
        }
        return null;
    }

    /**
     * 失效所有相关的key,包括自己
     * @param k
     * @param fn
     */
    @Override
    public <K, V> void evict(K k, Fn<K, V> fn) {
        try {
            List<String> keys = fn.evictKeys(k);
            if (keys == null || keys.isEmpty()) {
                return;
            }
            List<StoreKey> storeKeys = keys.stream().map(key -> new StoreKey(fn.category(), key)).collect(Collectors.toList());
            TransactionUtils.appendAfterCommit(() -> redisClient.multiDelete(storeKeys));
        } catch (Exception e) {
            LOGGER.error("SquirrelTransactionBindingCacheServiceImpl.evict", e);
        }
    }

    /**
     * 从fn中读取原始数据，写入缓存并返回
     * @param k
     * @param fn
     * @param <K>
     * @param <V>
     * @return
     */
    private <K, V> V getWithPut(K k, Fn<K, V> fn) {
        try {
            if (k == null) {
                return null;
            }
            V v = fn.get(k);
            if (v == null) {
                return null;
            }
            return put(k, v, fn);
        } catch (Exception e) {
            LOGGER.error("SquirrelTransactionBindingCacheServiceImpl.getCache", e);
        }
        LOGGER.error("SquirrelTransactionBindingCacheServiceImpl.put category: {}, key:{}, value:null", fn.category(), fn.key(k));
        return null;
    }
}
