package com.maoyan.movie.taskcenter.common.util;

import java.util.zip.CRC32;
import org.apache.commons.lang3.StringUtils;

/**
 * @Author wuwenliang
 * @Date 2020/7/6 下午3:34
 * @Email wuwenliang02@maoyan.com
 */
public class EncodeUtils {

    public static int getCrc32(String string) {
        int crc32Value = 0;
        if (StringUtils.isNotBlank(string)) {
            CRC32 crc32 = new CRC32();
            crc32.update(string.getBytes());
            crc32Value = (int) crc32.getValue();
        }
        return crc32Value;
    }
}
