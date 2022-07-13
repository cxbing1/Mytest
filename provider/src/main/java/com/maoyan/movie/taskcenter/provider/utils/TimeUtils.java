package com.maoyan.movie.taskcenter.provider.utils;

import com.google.common.collect.Lists;
import com.sankuai.meituan.common.time.TimeUtil;
import org.apache.commons.lang.time.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import static java.util.Calendar.*;

/**
 * 时间工具类
 */
public class TimeUtils {
    private static final Logger logger = LoggerFactory.getLogger(TimeUtils.class);

    public final static String YYYY_FORMAT = "yyyy";
    public final static String YYYY_MM__FORMAT = "yyyy-MM";
    public final static String YYYY_MM_DD_FORMAT = "yyyy-MM-dd";
    public final static String YYYY_MM_DD_HH_MM_SS_FORMAT = "yyyy-MM-dd hh:mm:ss";
    public final static long ONE_DAY = 1000L * 60 * 60 * 24;
    // 只符合“年-月” “年-月-日” “年-月-日 时:分:秒”
    private final static String DATE_PATTERN = "^(\\d){4}-(\\d){2}(-(\\d){2})?(\\s(\\d){2}:(\\d){2}:(\\d){2})?$";

    public static boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
                && cal1.get(Calendar.DATE) == cal2.get(Calendar.DATE);
    }

    public static boolean isSameHour(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
                && cal1.get(Calendar.DATE) == cal2.get(Calendar.DATE)
                && cal1.get(Calendar.HOUR_OF_DAY) == cal2
                .get(Calendar.HOUR_OF_DAY);
    }

    /**
     * 比较两个时间戳是否为同一天
     *
     * @param ts1 单位ms
     * @param ts2 单位ms
     * @return
     */
    public static boolean isSameDay(long ts1, long ts2) {
        return isSameDay(new Date(ts1), new Date(ts2));
    }

    private static final String DATE_FORMAT = "yyyy-MM-dd";

    @SuppressWarnings("rawtypes")
    private static ThreadLocal dateThreadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(DATE_FORMAT);
        }
    };

    public static DateFormat getDateFormat() {
        return (DateFormat) dateThreadLocal.get();
    }

    public static Date parseDate(String textDate) throws ParseException {
        return getDateFormat().parse(textDate);
    }

    public static String formatDate(Date date) {
        return getDateFormat().format(date);
    }

    public static String formatDate(long timeInMillis) {
        return getDateFormat().format(new Date(timeInMillis));
    }

    private static final String SIMPLE_DATE_FORMAT = "yyyyMMdd";

    @SuppressWarnings("rawtypes")
    private static ThreadLocal simpleDateThreadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(SIMPLE_DATE_FORMAT);
        }
    };

    public static DateFormat getSimpleDateFormat() {
        return (DateFormat) simpleDateThreadLocal.get();
    }

    public static String formatSimpleDate(Date date) {
        return getSimpleDateFormat().format(date);
    }

    public static Integer formatSimpleDateToInteger(Date date) {
        return Integer.parseInt(formatSimpleDate(date));
    }

    private static final String MIN_FORMAT = "yyyy-MM-dd HH:mm";

    @SuppressWarnings("rawtypes")
    private static ThreadLocal minThreadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(MIN_FORMAT);
        }
    };

    public static DateFormat getMinFormat() {
        return (DateFormat) minThreadLocal.get();
    }

    public static Date parseMin(String textDate) throws ParseException {
        return getMinFormat().parse(textDate);
    }

    public static String formatMin(Date date) {
        return getMinFormat().format(date);
    }

    public static String formatMin(long timeInMillis) {
        return getMinFormat().format(new Date(timeInMillis));
    }

    public final static String M_D_FORMAT = "M月d日";
    @SuppressWarnings("rawtypes")
    private static ThreadLocal mdThreadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(M_D_FORMAT);
        }
    };

    public static DateFormat getMdFormat() {
        return (DateFormat) mdThreadLocal.get();
    }

    public static Date parseMd(String textDate) throws ParseException {
        return getMdFormat().parse(textDate);
    }

    public static String formatMd(Date date) {
        return getMdFormat().format(date);
    }

    public final static String yy_MM_dd_FORMAT = "yy年MM月dd日";
    @SuppressWarnings("rawtypes")
    private static ThreadLocal yyMMddThreadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(yy_MM_dd_FORMAT);
        }
    };

    public static DateFormat getYyMMddFormat() {
        return (DateFormat) yyMMddThreadLocal.get();
    }

    public static Date parseYyMMdd(String textDate) throws ParseException {
        return getYyMMddFormat().parse(textDate);
    }

    public static String formatyyMMdd(Date date) {
        return getYyMMddFormat().format(date);
    }

    private static final String MONTH_MIN_FORMAT = "MM-dd HH:mm";

    @SuppressWarnings("rawtypes")
    private static ThreadLocal monthMinThreadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(MONTH_MIN_FORMAT);
        }
    };

    public static DateFormat getMonthMinFormat() {
        return (DateFormat) monthMinThreadLocal.get();
    }


    public static String formatMonthMin(Date date) {
        return getMonthMinFormat().format(date);
    }

    private static final String HHMM_FORMAT = "HH:mm";

    @SuppressWarnings("rawtypes")
    private static ThreadLocal threadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(HHMM_FORMAT);
        }
    };

    public static DateFormat getHHmmFormat() {
        return (DateFormat) threadLocal.get();
    }

    public static Date parseHHmm(String textDate) throws ParseException {
        return getHHmmFormat().parse(textDate);
    }

    public static String formatHHmm(Date date) {
        return getHHmmFormat().format(date);
    }

    public static String formatHHmm(long timeInMillis) {
        return getHHmmFormat().format(new Date(timeInMillis));
    }


    private static final String SEC_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String TIMESTAMP_FORMAT = "yyyyMMddHHmmss";

    @SuppressWarnings("rawtypes")
    private static ThreadLocal secThreadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(SEC_FORMAT);
        }
    };

    @SuppressWarnings("rawtypes")
    private static ThreadLocal timeStampThreadLocal = new ThreadLocal() {
        @Override
        protected Object initialValue() {
            return new SimpleDateFormat(TIMESTAMP_FORMAT);
        }
    };

    public static DateFormat getSecFormat() {
        return (DateFormat) secThreadLocal.get();
    }

    public static DateFormat getTimeStampFormat() {
        return (DateFormat) timeStampThreadLocal.get();
    }

    public static Date parseSec(String textDate) throws ParseException {
        return getSecFormat().parse(textDate);
    }

    public static Date parseTimeStamp(String textDate) throws ParseException {
        return getTimeStampFormat().parse(textDate);
    }

    public static String formatSec(Date date) {
        return getSecFormat().format(date);
    }

    public static String formatTimeStamp(Date date) {
        return getTimeStampFormat().format(date);
    }

    public static String formatSec(long timeInMillis) {
        return getSecFormat().format(new Date(timeInMillis));
    }

    public static boolean isTimeOverlapped(Date sourceBegin, Date sourceEnd, Date targetBegin, Date targetEnd) {
        if (sourceEnd.before(targetBegin) || targetEnd.before(sourceBegin)) {
            return false;
        }
        return true;
    }


    public static int getDay(Date date) {
        return Integer.parseInt(TimeUtils.formatTimeStamp(date).substring(0, 8));
    }

    public static boolean isSameMin(Date date1, Date date2) {

        DateTime dateTime1 = new DateTime(date1).minuteOfHour().roundFloorCopy();
        DateTime dateTime2 = new DateTime(date2).minuteOfHour().roundFloorCopy();
        return dateTime1.isEqual(dateTime2);
    }

    public static int minusSecondAbs(Date d1, Date d2) {
        if (d1 == null || d2 == null) {
            return 0;
        }
        return Math.abs((int) ((d1.getTime() - d2.getTime()) / 1000));
    }


    public static boolean isSameTime(Date d1, Date d2) {
        if (d1 == null) {
            return false;
        }
        if (d2 == null) {
            return false;
        }
        return d1.getTime() == d2.getTime();
    }

    public static boolean isNotSameTime(Date d1, Date d2) {
        return !isSameTime(d1, d2);
    }

    //是否是符合要求的模糊上映时间（yyyy 或者 yyyy-MM）
    public static boolean isValidTime(String dateStr) {
        String yearRegEx = "[0-9]{4}";
        String yearMonthRegEx = "[0-9]{4}-([1-9]|(0[1-9])|(1[0-2]))";
        Pattern pattern;
        if (dateStr.contains("-")) {
            pattern = Pattern.compile(yearMonthRegEx);
        } else {
            pattern = Pattern.compile(yearRegEx);
        }

        return pattern.matcher(dateStr).matches();
    }

    /**
     * 获取某天是多少时
     *
     * @return 星期几
     */
    public static int getHourOfDay(Date date) {
        Calendar cal = Calendar.getInstance();
        if (date != null) {
            cal.setTime(date);
        }
        return cal.get(Calendar.HOUR_OF_DAY);
    }


    /**
     * 获取距离给定日期之前(或之后)几个月几天的日期
     *
     * @param date  给定的日期
     * @param month 距离给定日期的月份数
     * @param day   距离给定日期的月份数往前(或往后)几天
     * @return
     */
    public static String getSpecifiedMonthDate(Date date, int month, int day) {
        if (date != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.add(Calendar.MONTH, month);
            cal.add(Calendar.DAY_OF_MONTH, day);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.format(cal.getTime());
        }
        return null;
    }

    /**
     * 获取日期的年份
     *
     * @param date
     * @return
     */
    public static String getYear(Date date) {
        try {
            return TimeUtils.formatDate(date).split("-")[0];
        } catch (Exception e) {
            logger.error("CommonUtils.getYear date: {}", date, e);
            return null;
        }
    }

    /**
     * date的时间是否早于当前时间N天前
     *
     * @param date 比较时间
     * @param N    N天前
     * @return
     */
    public static boolean isNDaysEarlier(Date date, int N) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_YEAR, -1 * N);
        return cal.after(Calendar.getInstance());
    }


    /**
     * 获取距离给定日期之前(或之后)几个月几天的日期,可以指定返回的格式
     *
     * @param dateStr    给定的日期
     * @param month      距离给定日期的月份数
     * @param day        距离给定日期的月份数往前(或往后)几天
     * @param dateFormat 返回的格式 “yyyy-MM-dd” 、 “yyyy-MM” 等
     * @return
     */
    public static String getSpecifiedFormatDate(String dateStr, int month, int day, String dateFormat) {
        if (dateStr != null) {
            Date date;
            try {
                date = parseDate(dateStr);
            } catch (Exception ex) {
                logger.warn("getSpecifiedFormatDate failed, data: {}", dateStr, ex);
                return null;
            }
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.add(Calendar.MONTH, month);
            cal.add(Calendar.DAY_OF_MONTH, day);
            SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
            return sdf.format(cal.getTime());
        }
        return null;
    }

    //获取当天的最后一秒
    public static Date getLastMillForSpecifiedDay(long specifiedTime) throws ParseException {
        String dateStr = formatDate(specifiedTime);
        int dayMis = 1000 * 60 * 60 * 24;// 一天的毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date d = sdf.parse(dateStr);
        return new Date(d.getTime() + dayMis - 1000);
    }

    /**
     * 一个字符串类型的日期转换成Data，并且变成对应月的最后一天
     *
     * @param time
     * @return
     */
    public static Date getLastDayOfDate(String time) throws ParseException {
        if (StringUtils.isBlank(time)) {
            return null;
        }

        // 2015
        // 2015-12
        time = StringUtils.trim(time);
        if (!StringUtils.isNumeric(time.replace("-", ""))) {
            return null;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int count = StringUtils.countMatches(time, "-");
        switch (count) {
            case 0:
                return sdf.parse(time + "-12-31 23:59:59");
            case 1:
                String[] ym = time.split("-");
                int month = Integer.parseInt(ym[1]);
                if (month > 12 || month < 0) {
                    return null;
                }
                if (month == 12) {
                    return sdf.parse(time + "-31 23:59:59");
                }
                Date nextDay = sdf.parse(String.format("%s-%d-1 23:59:59", ym[0], month + 1));
                return DateUtils.addDays(nextDay, -1);
            default:
                return null;
        }
    }

    //计算两个日期相隔天数，不看分秒时，精确到天。例如1990-07-08与1990-07-09相隔一天
    public static int difBetweenTwoDays(long startTime, long endTime) {
        LocalDate startDay = new LocalDate(startTime);
        LocalDate endDay = new LocalDate(endTime);
        return Math.abs(Days.daysBetween(startDay, endDay).getDays());
    }

    //计算根据时间戳，求出当天0点的时间戳。
    public static Date getDateZero(Long datetime) {
        Calendar date = Calendar.getInstance();
        date.setTime(new Date(datetime));
        date.set(Calendar.SECOND, 0);
        date.set(Calendar.HOUR_OF_DAY, 0);
        date.set(Calendar.MINUTE, 0);
        date.set(Calendar.MILLISECOND, 0);
        return date.getTime();
    }

    /**
     * 判断一个字符串list是否都符合时间格式
     *
     * @param strList
     * @return
     */
    public static List<String> dateList(List<String> strList) {
        List<String> resultList = Lists.newArrayList();
        for (String str : strList) {
            if (isDateMatchPattern(str)) {
                resultList.add(str);
            } else {
                logger.error("TimeUtils dateList failed, the str is not match date pattern, the str is:{}", str);
            }
        }
        return resultList;
    }

    /**
     * 判断一个字符串是否符合时间格式
     * "年-月" "年-月-日" "年-月-日 时:分:秒"
     * 满足其一即可
     *
     * @param str
     * @return
     */
    public static boolean isDateMatchPattern(String str) {
        if (StringUtils.isBlank(str)) {
            return false;
        }
        return str.matches(DATE_PATTERN);
    }

    public static String getPotFormatTime(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        return year + "." + month + "." + day;
    }

    public static String getPotFormatTimeWithWeek(Date date) {
        String yearMonthDay = getPotFormatTime(date);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        int week = calendar.get(Calendar.DAY_OF_WEEK);
        return yearMonthDay + " " + hour + ":" + getMinuteString(minute) + " " + getWeekByInt(week);
    }

    private static String getMinuteString(int minute) {
        if (minute < 10) {
            return "0" + minute;
        } else {
            return String.valueOf(minute);
        }
    }

    private static String getWeekByInt(int week) {
        switch (week) {
            case SUNDAY:
                return "周日";
            case MONDAY:
                return "周一";
            case TUESDAY:
                return "周二";
            case WEDNESDAY:
                return "周三";
            case THURSDAY:
                return "周四";
            case FRIDAY:
                return "周五";
            case SATURDAY:
                return "周六";
            default:
                return "";
        }

    }

    /**
     * 判断指定日期是否是今年
     *
     * @param date
     * @return
     */
    public static boolean isThisYear(Date date) {
        Calendar calendar = Calendar.getInstance();
        int thisYear = calendar.get(YEAR);
        calendar.setTime(date);
        // 获取指定date的年数
        int thatYear = calendar.get(YEAR);
        return thisYear == thatYear;
    }

    public static Date parseDateStr(String dateStr) {
        Date date = null;
        if (StringUtils.isBlank(dateStr)) {
            return null;
        }
        try {
            if (dateStr.length() < TimeUtil.DAY_FORMAT.length()) {
                date = getLastDayOfDate(dateStr);
            } else {
                date = TimeUtil.parse(dateStr);
            }
        } catch (Exception e) {
            logger.error("parseTime error,dateStr = {}", dateStr, e);
        }
        return date;

    }

    /**
     * 比较日期。若日期格式不正确或为空导致日期为null的，返回1，表示更大
     *
     * @param dateStr1 日期1
     * @param dateStr2 日期2
     * @return 比较结果
     */
    public static int compareDate(String dateStr1, String dateStr2) {
        Date date1 = parseDateStr(dateStr1);
        Date date2 = parseDateStr(dateStr2);
        if (date1 == null && date2 == null) {
            return 0;
        }
        if (date1 == null) {
            return 1;
        }
        if (date2 == null) {
            return -1;
        }
        return date1.compareTo(date2);
    }

    /**
     *
     *  根据时间戳转换成LocalDate
     */
    public static java.time.LocalDate getLocalDate(long timestamp){
        return Instant.ofEpochMilli(timestamp).atZone(ZoneOffset.ofHours(8)).toLocalDate();
    }

    /**
     * 获取两个日期差距的天数
     */
    public static long getDaysDiff(java.time.LocalDate beginDate, java.time.LocalDate endDate) {
        return ChronoUnit.DAYS.between(beginDate, endDate);
    }

}