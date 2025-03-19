package com.maoyan.movie.taskcenter.common.util;

import org.joda.time.DateTime;

import java.time.*;
import java.util.Date;

/**
 * Created by zhenghao on 2018/7/21.
 */
public class TimeUtils {

    public static int getTodayRemainderSeconds() {
        LocalDateTime today_end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        LocalDateTime now = LocalDateTime.now();
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime today_end_zonetime = today_end.atZone(zoneId);
        ZonedDateTime now_zonetime = now.atZone(zoneId);
        return (int) (today_end_zonetime.toInstant().toEpochMilli() - now_zonetime.toInstant().toEpochMilli()) / 1000;

    }

    public static Date getTodayStartTime() {
        LocalDateTime today_start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        return localDateTimetoDate(today_start);
    }

    public static Date getTodayEndTime() {
        LocalDateTime today_end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        return localDateTimetoDate(today_end);
    }

    public static Date getDayStartTime(long time) {
        LocalDate localDate = Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDateTime today_start = LocalDateTime.of(localDate, LocalTime.MIN);
        return localDateTimetoDate(today_start);
    }

    public static Date getDayEndTime(long time) {
        LocalDate localDate = Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDateTime today_end = LocalDateTime.of(localDate, LocalTime.MAX);
        return localDateTimetoDate(today_end);
    }

    public static Date localDateTimetoDate(LocalDateTime localDateTime) {
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zonedDateTime = localDateTime.atZone(zoneId);
        return Date.from(zonedDateTime.toInstant());
    }

    public static int getTodayAsInt() {
        DateTime dt = new DateTime();
        return dt.getYear() * 10000 + dt.getMonthOfYear() * 100 + dt.getDayOfMonth();
    }

    /**
     * 获取当前时间的"年-月-日"
     *
     * @return
     */
    public static String getTodayYearMonthDay() {
        return Integer.toString(getTodayAsInt());
    }
}
