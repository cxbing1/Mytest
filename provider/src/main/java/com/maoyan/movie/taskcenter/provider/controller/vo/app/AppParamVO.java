package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.maoyan.movie.taskcenter.domain.app.AppParam;
import com.maoyan.movie.taskcenter.domain.app.AppParamType;
import lombok.ToString;

@ToString
public class AppParamVO {

    /**
     * 变量名
     */
    private String name;

    /**
     * 变量类型
     * @see AppParamType
     */
    private String type;

    /**
     * 描述
     */
    private String desc;

    /**
     * 值：基础类型变量，包括string/long/double
     */
    private String value;

    /**
     * 值：电影ID类
     */
    private Integer valueMovieId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Integer getValueMovieId() {
        return valueMovieId;
    }

    public void setValueMovieId(Integer valueMovieId) {
        this.valueMovieId = valueMovieId;
    }

    public AppParamVO() {
    }

    public AppParamVO(AppParam p, boolean isClone) {
        this.name = p.getName();
        this.type = p.getType().getName();
        this.desc = p.getDesc();
        this.value = p.getValue();
        this.valueMovieId = p.getValueMovieId();
    }

    public AppParam toParam() {
        AppParam p = new AppParam();
        p.setName(this.name);
        p.setType(AppParamType.getByName(this.type));
        p.setDesc(this.desc);
        p.setValue(this.value);
        p.setValueMovieId(this.valueMovieId != null ? this.valueMovieId : 0);
        return p;
    }
}
