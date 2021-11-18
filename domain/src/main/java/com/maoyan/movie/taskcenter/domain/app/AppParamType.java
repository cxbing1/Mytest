package com.maoyan.movie.taskcenter.domain.app;

/**
 * 应用变量的类型
 * @author yangying14
 */
public enum AppParamType {

    /**
     * 字符串
     */
    STRING(0, "string"),

    /**
     * 整数
     */
    LONG(1, "long"),

    /**
     * 浮点数
     */
    DOUBLE(1, "double"),

    /**
     * 电影ID
     */
    MOVIE_ID(1, "movieId");

    private final int code;
    private final String name;

    AppParamType(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }


    public static AppParamType getByName(String name) {
        for (AppParamType e : values()) {
            if (e.getName().equals(name)) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid AppParamType code: " + name);
    }
}
