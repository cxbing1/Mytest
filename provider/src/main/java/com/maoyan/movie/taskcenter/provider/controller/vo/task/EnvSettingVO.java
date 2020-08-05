package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;

import java.util.List;

/**
 * 任务的环境设置
 * @author yangying14
 * @since 2020-08-05
 */
public class EnvSettingVO {

    // 线上环境是否启用
    private boolean prodEnable;

    // 线上环境是否只计算
    private List<Long> prodWhiteList;

    public EnvSettingVO(EnvSetting envSetting, boolean isClone) {
        this.prodEnable = envSetting.getProdDisable();
        this.prodWhiteList = envSetting.getProdWhiteList();
    }

    public EnvSetting toEnvSetting() {
        EnvSetting envSetting = new EnvSetting();
        envSetting.setProdDisable(this.prodEnable);
        envSetting.setProdWhiteList(this.prodWhiteList);
        return envSetting;
    }

    public boolean getProdEnable() {
        return prodEnable;
    }

    public void setProdEnable(boolean prodEnable) {
        this.prodEnable = prodEnable;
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
                "prodEnable=" + prodEnable +
                ", prodWhiteList=" + prodWhiteList +
                '}';
    }
}
