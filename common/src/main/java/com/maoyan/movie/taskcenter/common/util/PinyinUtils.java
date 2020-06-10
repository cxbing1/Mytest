package com.maoyan.movie.taskcenter.common.util;

import net.sourceforge.pinyin4j.PinyinHelper;
import org.apache.commons.lang3.ArrayUtils;
import org.assertj.core.util.Lists;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * 拼音工具类
 */
public class PinyinUtils {

    /**
     * 按拼音比较字符串
     *
     * @param o1
     * @param o2
     * @return
     */
    public static int compare(String o1, String o2) {
        for (int i = 0; i < o1.length() && i < o2.length(); i++) {
            // 逐个获取字母
            char codePoint1 = o1.charAt(i);
            char codePoint2 = o2.charAt(i);
            // 确定字符是否在增补字符范围内,在范围内则跳过(确定指定字符是否为Unicode空白字符)
            if (Character.isSupplementaryCodePoint(codePoint1) || Character.isSupplementaryCodePoint(codePoint2)) {
                // 如果不相等则返回比较结果
                if (codePoint1 != codePoint2) {
                    return codePoint1 - codePoint2;
                } else {// 相等则比较下一个
                    continue;
                }
            }
            // 将汉字转换为拼音，不是汉子则为NULL
            String pinyin1 = pinyin(codePoint1);
            String pinyin2 = pinyin(codePoint2);
            // 不为汉字则与原英文比较
            if (pinyin1 == null) {
                pinyin1 = (codePoint1 + "");
            }
            if (pinyin2 == null) {
                pinyin2 = (codePoint2 + "");
            }
            // 忽略大小写比较
            if (!pinyin1.toLowerCase().equals(pinyin2.toLowerCase())) {
                return pinyin1.toLowerCase().compareTo(pinyin2.toLowerCase());
            } else {
                //不忽略大小写比较
                if (!pinyin1.equals(pinyin2)) {
                    return pinyin1.compareTo(pinyin2);
                }
            }
        }
        return o1.length() - o2.length();
    }

    /**
     * 字符的拼音，多音字就得到第一个拼音。不是汉字，就return null。
     */
    public static String pinyin(char c) {
        String[] pinyins = PinyinHelper.toHanyuPinyinStringArray(c);
        if (pinyins == null) {
            return null;
        }
        return pinyins[0];
    }

    /**
     * 对包含拼音字符串的对象进行排序
     * @param args
     */
    public static void main(String[] args) {
        // Collator 类是用来执行区分语言环境的 String 比较的，这里选择使用CHINA
        Comparator comparator = Collator.getInstance(Locale.CHINA);
        List<String> arrStrings = Lists.newArrayList("a", "Joe", "乔峰", "郭靖", "Yang", "杨过", "楊过", "张无忌", "韦小宝", "怡宝");

        String english = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        List<String> AZ = Lists.newArrayList(english.split(""));

        arrStrings.addAll(AZ);

        // 使根据指定比较器产生的顺序对指定对象数组进行排序。
        arrStrings.sort(comparator);
        System.out.println(ArrayUtils.toString(arrStrings));

        arrStrings.sort(PinyinUtils::compare);
        System.out.println(ArrayUtils.toString(arrStrings));
    }
}
