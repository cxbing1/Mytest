package com.maoyan.movie.taskcenter.domain.app;

import java.io.Serializable;

/**
 * 应用变量
 */
public class AppParam implements Serializable {

    private static final long serialVersionUID = 296814855853301168L;

    /**
     * 变量名
     */
    private String name;

    /**
     * 变量类型
     */
    private AppParamType type;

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
    private int valueMovieId;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AppParamType getType() {
        return type;
    }

    public void setType(AppParamType type) {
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

    public int getValueMovieId() {
        return valueMovieId;
    }

    public void setValueMovieId(int valueMovieId) {
        this.valueMovieId = valueMovieId;
    }

    @Override
    public String toString() {
        return "AppParam{" +
                "name='" + name + '\'' +
                ", type=" + type +
                ", desc='" + desc + '\'' +
                ", value='" + value + '\'' +
                ", valueMovieId=" + valueMovieId +
                '}';
    }
}
