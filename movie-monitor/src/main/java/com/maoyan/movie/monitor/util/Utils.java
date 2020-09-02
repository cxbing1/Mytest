package com.maoyan.movie.monitor.util;

import java.util.Collection;

public class Utils {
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
