package com.maoyan.movie.taskcenter.common.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.List;

/**
 * @Author wuwenliang
 * @Date 2019/7/11 上午10:38
 * @Email wuwenliang02@maoyan.com
 */
public class GsonUtil {
    // 定义一个json对象
    public static final Gson GSON = new Gson();

    // 将json数据转换成对应的类型数据
    public static <T> T parseJsonWithClass(String jsonData, Class<T> type) {
        T result = GSON.fromJson(jsonData, type);
        return result;
    }

    // 将其他类型数据转换成json数据
    public static String parseToJson(Object jsonData) {
        String result = GSON.toJson(jsonData);
        return result;
    }

    // 将json数据转换成list集合
    public static <T> List<T> parseJsonArrayWithGson(String jsonData, Class<T> type) {
        List<T> result = GSON.fromJson(jsonData, new TypeToken<List<T>>() {
        }.getType());
        return result;
    }
}
