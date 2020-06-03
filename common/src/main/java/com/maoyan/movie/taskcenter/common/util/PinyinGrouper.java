package com.maoyan.movie.taskcenter.common.util;

import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PinyinGrouper {

    // 名字可能遇到的首字母或拼音首字母
    private static final char[] ALPHA_NUM_ARRAY = new char[]{'0','1','2','3','4','5','6','7','8','9',
            'A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q','R','S','T','U','V','W','X','Y','Z'};

    /**
     * 用于从类型T中读取出可用拼音表达的字符串，其中可以是字母或数字，不能包含标点符号
     * @param <T>
     */
    public interface Alphabetizer<T> {
        String key(T element);
    }

    private static class Element<T> {
        private T t;
        private boolean real;
        private String alphabetKey;

        Element(T t, boolean real, String alphabetKey) {
            this.t = t;
            this.real = real;
            this.alphabetKey = alphabetKey;
        }

        T getData() {
            return t;
        }

        boolean isReal() {
            return real;
        }

        String getAlphabetKey() {
            return alphabetKey;
        }
    }

    /**
     * 将列表按照拼音顺序排序后，分割为首字母的分组，按分组返回为Map，其中Key是分组的首字母大写，Value是该组内排序好的对象
     *
     * @param list 未排序的待分组的列表数据
     * @param alphabetizer 从list中的元素读取出用于拼音排序的字符串
     * @param <T> 待排序的列表内的元素的类型
     * @return 返回一个排序并分组好的Map，Key是分组的首字母大写，Value是该组内排序好的对象
     */
    public static <T> Map<String, List<T>> splitAlphabetGroup(List<T> list, Alphabetizer<T> alphabetizer) {
        if (list == null || list.isEmpty()) {
            return null;
        }

        List<Element<T>> elements = Lists.newArrayListWithCapacity(list.size() + ALPHA_NUM_ARRAY.length);
        for (T t : list) {
            if (t == null) {
                continue;
            }
            elements.add(new Element<>(t, true, alphabetizer.key(t)));
        }

        // 增加单字母的虚拟对象作为字母哨兵，用于后面拼音排序后，作为每组拼音的首个标示，以此将所有明星按首字母分割为组
        // 虽然不太可能有明星名字用数字开头的，但这里也做一个保底；这里依赖拼音排序也能处理数字顺序
        for (char index : ALPHA_NUM_ARRAY) {
            elements.add(new Element<>(null, false, String.valueOf(index)));
        }

        // 得到拼音顺序
        elements.sort((o1, o2) -> PinyinUtils.compare(o1.getAlphabetKey(), o2.getAlphabetKey()));

        Map<String, List<T>> dictionary = new HashMap<>();
        String currentGroupAlphabet = null;

        List<T> currentGroup = null;

        for (Element e : elements) {
            if (e.isReal()) {
                // 真实明星对象
                if (e.getData() != null) { // 这里在检查到isReal后，不会是null了
                    //noinspection unchecked,ConstantConditions
                    if (currentGroup != null) {
                        currentGroup.add((T) e.getData());
                    }
                }
            } else {
                // 遇到字母哨兵
                if (currentGroupAlphabet != null && CollectionUtils.isNotEmpty(currentGroup)) {
                    dictionary.put(currentGroupAlphabet, currentGroup);
                }
                currentGroupAlphabet = e.getAlphabetKey();
                currentGroup = Lists.newArrayList();
            }
        }
        // 处理分组中的最后一组
        if (CollectionUtils.isNotEmpty(currentGroup)) {
            dictionary.put(currentGroupAlphabet, currentGroup);
        }

        return dictionary;
    }

    /**
     * 对字符串数组进行排序
     *
     * @param args
     */
    public static void main(String[] args) {
        List<String> strs = Lists.newArrayList("AA", "zz", "这种", "CC", "单独");
        Map<String, List<String>> listMap = PinyinGrouper.splitAlphabetGroup(strs, s -> s);
        System.out.println(listMap);
    }
}
