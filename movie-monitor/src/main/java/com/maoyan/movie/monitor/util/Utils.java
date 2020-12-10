package com.maoyan.movie.monitor.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public class Utils {

    public static final Map<String, String> EMPTY_TAGS = Collections.<String, String>emptyMap();

    private Utils() {
    }

    public static boolean isBlank(String str) {
        return null == str || "".equals(str.trim());
    }

    @SuppressWarnings("rawtypes")
	public static boolean isEmpty(Collection coll) {
        return null == coll || coll.isEmpty();
    }
}
