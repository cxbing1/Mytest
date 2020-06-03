package com.maoyan.movie.taskcenter.biz.support.impl.processor;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户事件处理器的上下文，可以放入一些简单的自定义参数
 */
public class ProcessorContext {

    private Map<String, Object> parameters = new HashMap<>();

    public Object getParameter(String key) {
        return parameters.get(key);
    }

    public void setParameter(String key, Object value) {
        this.parameters.put(key, value);
    }
}
