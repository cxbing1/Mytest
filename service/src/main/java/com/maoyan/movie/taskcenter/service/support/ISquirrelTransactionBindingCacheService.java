package com.maoyan.movie.taskcenter.service.support;

import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

/**
 * 支持绑定事务的squirrel缓存服务
 */
public interface ISquirrelTransactionBindingCacheService {

    /**
     * 缓存数据的抽象类型，通过实现和实例化Fn，得到具体数据的缓存
     * @param <K>
     * @param <V> 值类型，必须实现Serializable
     */
    abstract class Fn<K, V> {

        protected static final int MinuteUnit = 60;
        protected static final int HourUnit = 60 * 60;
        protected static final int DayUnit = 60 * 60 * 24;
        protected static final int Forever = -1; // 不过期

        public abstract String category();

        /**
         * 缓存的key
         * @param id
         * @return
         */
        public abstract String key(K id);

        /**
         * 读取数据源
         * @param key
         * @return
         */
        public abstract V get(K key);

        /**
         * 缓存的失效时间，单位为秒
         * @return
         */
        public int timeOut() {
            return 30 * MinuteUnit;
        }

        /**
         * 缓存的失效时间，单位为秒
         * @return
         */
        public int timeOut(V value) {
            return timeOut();
        }

        /**
         * 主动清除key缓存时，一并清空的附属缓存的key
         * @param key
         * @return
         */
        public List<String> slaveKeys(K key) {
            return Lists.newArrayList();
        }

        /**
         * 清除key对应的缓存时，所有会实际失效的相关keys
         * @param key
         * @return
         */
        public final List<String> evictKeys(K key) {
            List<String> list = Lists.newArrayList();
            List<String> slaveKeys = slaveKeys(key);
            if (slaveKeys != null) {
                list.addAll(slaveKeys);
            }
            list.add(key(key));
            return list;
        }
    }

    /**
     * 清除缓存
     * @param k
     * @param fn
     * @param <K>
     * @param <V> 值类型，必须实现Serializable
     */
    <K, V> void evict(K k, Fn<K, V> fn);

    /**
     * 写入缓存
     * @param k
     * @param v
     * @param fn
     * @param <K>
     * @param <V> 值类型，必须实现Serializable
     * @return
     */
    <K, V> V put(K k, V v, Fn<K, V> fn);

    /**
     * 读取缓存
     * @param k
     * @param fn
     * @param <K>
     * @param <V> 值类型，必须实现Serializable
     * @return
     */
    <K, V> V getCache(K k, Fn<K, V> fn);

    /**
     * 读取缓存List集合
     * @param keys
     * @param fn
     * @param <K>
     * @param <V> 值类型，必须实现Serializable
     * @return
     */
    <K, V> List<V> getCacheList(List<K> keys, Fn<K, V> fn);

    /**
     * 读取缓存Map集合
     * @param keys
     * @param fn
     * @param <K>
     * @param <V> 值类型，必须实现Serializable
     * @return
     */
    <K, V> Map<K, V> getCacheMap(List<K> keys, Fn<K, V> fn);

}
