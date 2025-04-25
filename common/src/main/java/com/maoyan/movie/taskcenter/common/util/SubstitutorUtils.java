package com.maoyan.movie.taskcenter.common.util;

import com.maoyan.movie.taskcenter.domain.app.AppParam;
import com.maoyan.movie.taskcenter.domain.app.AppParamType;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 字符串变量替换工具
 */
public class SubstitutorUtils {

    public static final String VARIABLE_BEGIN = "{{";
    public static final String VARIABLE_END = "}}";

    public static StrSubstitutor createSubstitutor(List<AppParam> appParamList) {
        return createSubstitutor(appParamList, VARIABLE_BEGIN, VARIABLE_END);
    }

    public static StrSubstitutor createSubstitutor(List<AppParam> appParamList, String prefix, String suffix) {
        if (CollectionUtils.isEmpty(appParamList)) {
            return null;
        }
        Map<String, String> paramMap = new HashMap<>();
        appParamList.forEach(p -> {
            String value;
            if (p.getType() == AppParamType.MOVIE_ID) {
                value = String.valueOf(p.getValueMovieId());
            } else {
                value = p.getValue();
            }
            if (value != null) {
                paramMap.put(p.getName(), value);
            }
        });
        return new StrSubstitutor(paramMap, prefix, suffix);
    }

    public static String replaceVariable(StrSubstitutor substitutor, String content) {
        if (substitutor == null || StringUtils.isBlank(content)) {
            return content;
        }
        return substitutor.replace(content);
    }
}
