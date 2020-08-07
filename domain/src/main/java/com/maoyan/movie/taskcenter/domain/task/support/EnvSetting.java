package com.maoyan.movie.taskcenter.domain.task.support;

import java.io.Serializable;
import java.util.List;

/**
 * 任务的环境设置
 * @author yangying14
 * @since 2020-08-05
 */
public class EnvSetting implements Serializable {

    private static final long serialVersionUID = 1291807276441765787L;

    // 线上环境是否禁用
    private boolean prodDisable;

    // 线上环境是否只计算
    private List<Long> prodWhiteList;

    public boolean getProdDisable() {
        return prodDisable;
    }

    public void setProdDisable(boolean prodDisable) {
        this.prodDisable = prodDisable;
    }

    public List<Long> getProdWhiteList() {
        return prodWhiteList;
    }

    public void setProdWhiteList(List<Long> prodWhiteList) {
        this.prodWhiteList = prodWhiteList;
    }

    @Override
    public String toString() {
        return "EnvSetting{" +
                "prodDisable=" + prodDisable +
                ", prodWhiteList=" + prodWhiteList +
                '}';
    }
}
