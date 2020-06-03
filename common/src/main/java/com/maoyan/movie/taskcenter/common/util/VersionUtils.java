package com.maoyan.movie.taskcenter.common.util;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * sns项目复制粘贴过来
 *
 * @author zhangqiuying
 * @description
 * @date 2018/11/29
 */
public class VersionUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(VersionUtils.class);

    /**
     * 将字符串版本转为float形式
     *
     * @param version
     * @return
     */
    private static String convertVersionToFloatString(String version) {
        int index = version.indexOf(".");
        if (index == -1) {
            return version;
        }
        String mainVersion = version.substring(0, index);
        String branchVersion = version.substring(index).replace(".", "");
        return mainVersion + "." + branchVersion;
    }

    /**
     * version ∈ [lowVersion, highVersion] ?
     *
     * @param version
     * @param lowVersion
     * @param highVersion
     * @return
     */
    public static boolean isInRange(String version, String lowVersion, String highVersion) {
        try {
            BigDecimal v = new BigDecimal(convertVersionToFloatString(version));
            BigDecimal low = new BigDecimal(convertVersionToFloatString(lowVersion));
            BigDecimal high = new BigDecimal(convertVersionToFloatString(highVersion));
            return v.compareTo(low) >= 0 && v.compareTo(high) <= 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isHigherOrEqual(String version, String lowVersion) {
        try {
            BigDecimal v = new BigDecimal(convertVersionToFloatString(version));
            BigDecimal low = new BigDecimal(convertVersionToFloatString(lowVersion));
            return v.compareTo(low) >= 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static class VersionArray implements Comparable<VersionArray> {
        int[] verArray = null;

        public VersionArray() {
        }

        public boolean buildFrom(String dottedVersion) {
            if (StringUtils.isEmpty(dottedVersion)) {
                return false;
            }
            String[] vers = StringUtils.split(dottedVersion, ".");
            if (vers.length == 0) {
                return false;
            }
            try {
                this.verArray = new int[vers.length];
                for (int i = 0; i < vers.length; i++) {
                    int n = Integer.parseInt(vers[i]);
                    if (n < 0) {
                        return false;
                    }
                    this.verArray[i] = n;
                }
            } catch (NumberFormatException ex) {
                throw new RuntimeException(ex);
            }

            return true;
        }

        @Override
        public int compareTo(VersionArray o) {
            if (this == o) {
                return 0;
            }
            // 比较规则：从高到低位，取值不同则返回差值；末尾版本号为0等同于没有该位
            for (int i = 0; ; i++) {
                if (i >= this.verArray.length && i >= o.verArray.length) {
                    return 0;
                }
                if (i >= this.verArray.length && i < o.verArray.length) {
                    if (o.verArray[i] > 0) {
                        return -1;
                    }
                    return 0;
                }
                if (i < this.verArray.length && i >= o.verArray.length) {
                    if (this.verArray[i] > 0) {
                        return 1;
                    }
                    return 0;
                }
                if (this.verArray[i] != o.verArray[i]) {
                    return this.verArray[i] - o.verArray[i];
                }
            }
            // never reach here, always end by conditions in for
        }
    }

    /**
     * compareVersion 用于比较两个版本号，内部使用compreTo方法实现
     *
     * @param version1
     * @param version2
     * @return compareTo返回结果，负值、0值、正值分别表示version1小于、等于、大于version2
     */
//    public static Integer compareVersion(String version1, String version2) {
//        VersionArray v1 = new VersionArray();
//        if (!v1.buildFrom(version1)) {
//            return null;
//        }
//        VersionArray v2 = new VersionArray();
//        if (!v2.buildFrom(version2)) {
//            return null;
//        }
//        return v1.compareTo(v2);
//    }

    /**
     * compareVersion 用于比较两个版本号，内部使用compreTo方法实现
     *
     * @param version1
     * @param version2
     * @return compareTo返回结果，负值、0值、正值分别表示version1小于、等于、大于version2
     */
    public static int compareVersion(String version1, String version2) throws RuntimeException {
        VersionArray v1 = new VersionArray();
        if (!v1.buildFrom(version1))
            throw new RuntimeException("invalid version format: version1=" + version1);
        VersionArray v2 = new VersionArray();
        if (!v2.buildFrom(version2))
            throw new RuntimeException("invalid version format: version2=" + version2);
        return v1.compareTo(v2);
    }

}
