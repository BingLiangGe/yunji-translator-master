package com.yunjivip.cloud.core.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 线程安全的日期时间工具类
 * @Author: PX
 * @Date: 2021/7/9 17:30
 */
public class DateUtilsPlus {
    /**
     * 以“/”相隔的日期格式，例如：0000/00/00
     */
    public static final String DATE_SLASH = "yyyy/MM/dd";
    /**
     * 以“-”相隔的日期格式，例如：0000-00-00
     */
    public static final String DATE_HYPHEN = "yyyy-MM-dd";

    /**
     * 日期格式，例如：000000
     */
    public static final String DATE_yyMMdd = "yyMMdd";
    /**
     * 中文日期格式，例如：0000年00月00
     */
    public static final String DATE_CHINESE = "yyyy年MM月dd日";
    /**
     * 以“-”相隔的日期+时间格式，例如：0000-00-00 00:00:00
     */
    public static final String DATETIME_HYPHEN = "yyyy-MM-dd HH:mm:ss";
    /**
     * 中文日期+时间格式，例如：0000年00月00 00:00:00
     */
    public static final String DATETIME_CHINESE = "yyyy年MM月dd日 HH:mm:ss";
    /**
     * 获取日期的时间
     */
    public static final String TIME = "HH:mm:ss";

    private static final DateTimeFormatter DATETIME_HYPHEN_DTF = DateTimeFormatter.ofPattern(DATETIME_HYPHEN);

    private static final DateTimeFormatter DATE_HYPHEN_DTF = DateTimeFormatter.ofPattern(DATE_HYPHEN);

    /**
     * 获取当前日期是一个星期的第几天
     *
     * @return 2
     */
    public static int getDayOfWeek() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        return cal.get(Calendar.DAY_OF_WEEK) - 1;
    }

    /**
     * 判断当前时间是否在[startTime, endTime]区间，注意时间格式要一致
     *
     * @param nowTime     当前时间
     * @param dateSection 时间区间   2018-01-08,2019-09-09
     * @return
     * @author jqlin
     */
    public static boolean isEffectiveDate(Date nowTime, String dateSection) {
        try {
            String[] times = dateSection.split(",");
            String format = "yyyy-MM-dd";
            Date startTime = new SimpleDateFormat(format).parse(times[0]);
            Date endTime = new SimpleDateFormat(format).parse(times[1]);
            if (nowTime.getTime() == startTime.getTime()
                    || nowTime.getTime() == endTime.getTime()) {
                return true;
            }
            Calendar date = Calendar.getInstance();
            date.setTime(nowTime);

            Calendar begin = Calendar.getInstance();
            begin.setTime(startTime);

            Calendar end = Calendar.getInstance();
            end.setTime(endTime);

            if (isSameDay(date, begin) || isSameDay(date, end)) {
                return true;
            }
            if (date.after(begin) && date.before(end)) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isSameDay(Calendar cal1, Calendar cal2) {
        if (cal1 != null && cal2 != null) {
            return cal1.get(0) == cal2.get(0) && cal1.get(1) == cal2.get(1) && cal1.get(6) == cal2.get(6);
        } else {
            throw new IllegalArgumentException("The date must not be null");
        }
    }

    /**
     * 根据时间、时区获取格式化时间
     *
     * @param time
     * @param format
     * @param timeZone
     * @return
     */
    public static String getLocalTime(Date time, String format, String timeZone) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        try {
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone(timeZone));
            String dateString = simpleDateFormat.format(time);
            //日期转时间戳（毫秒）
            return dateString;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    /**
     * 检查当前时间是否在某个时间范围内
     *
     * @param begin 起始时间 08:30:54
     * @param end   结束时间  12:30:54
     * @return 结果 在范围内true 反之false
     */
    public static boolean checkTimeRange(String begin, String end) {
        begin = begin.replace(" ", "");
        end = end.replace(" ", "");
        begin = begin.length() < 8 ? begin + ":00" : begin;
        end = end.length() < 8 ? end + ":00" : end;
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(TIME);
        LocalTime ltBegin = LocalTime.parse(begin, dtf);
        LocalTime ltEnd = LocalTime.parse(end, dtf);
        LocalTime now = LocalTime.now();
        return now.isAfter(ltBegin) && now.isBefore(ltEnd);
    }

    /**
     * 检查当前时间是否在某个时间范围内
     *
     * @param begin 起始时间 2019-10-5 08:30:54
     * @param end   结束时间   2019-10-5 12:30:54
     * @return 结果 在范围内true 反之false
     */
    public static boolean checkDateRange(String begin, String end) {
        try {
            SimpleDateFormat format = new SimpleDateFormat(DATETIME_HYPHEN);
            Date startTime = format.parse(begin);
            Date endTime = format.parse(end);
            return startTime.before(new Date()) && endTime.after(new Date());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 检查当前时间大于某个时间或者小于某个时间
     *
     * @param time 起始时间 2019-10-5 08:30:54
     * @return 结果 在范围内true 反之false
     */
    public static boolean checkDateRangeByAction(String time, String action) {
        try {
            SimpleDateFormat format = new SimpleDateFormat(DATETIME_HYPHEN);
            Date dateTime = format.parse(time);
            if (action.equals("before")) {
                return dateTime.before(new Date());
            }
            if (action.equals("after")) {
                return dateTime.after(new Date());
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 将店铺营业时间拆分成set集合 间隔半小时
     *
     * @param businessHours 店铺营业时间
     * @return set集合
     */
    public static Set<String> parseTimeListToHalfAnHour(String businessHours) {
        if (businessHours == null || "".equals(businessHours)) {
            return null;
        }
        String[] timeRangeArray = businessHours.split(",");
        Set<String> timeSet = new LinkedHashSet<>();
        for (String timeRange : timeRangeArray) {
            String[] hourArray = timeRange.split("-");
            String[] startTime = hourArray[0].split(":");
            int startHour = Integer.parseInt(startTime[0]) + 1;
            int startMinute = Integer.parseInt(startTime[1]);
            if (startMinute > 30) {
                startMinute = 0;
                startHour += 1;
            } else if (startMinute > 0) {
                startMinute = 30;
            }
            String[] endTime = hourArray[1].split(":");
            int endHour = Integer.parseInt(endTime[0]);
            int endMinute = Integer.parseInt(endTime[1]);
            endMinute = endMinute >= 30 ? 30 : 0;
            while (startHour <= endHour) {
                if (startHour == endHour && startMinute == endMinute) {
                    timeSet.add(DateUtilsPlus.parseTimeToString(startHour, startMinute));
                    break;
                }
                timeSet.add(DateUtilsPlus.parseTimeToString(startHour, startMinute));
                if (startMinute == 30) {
                    startMinute = 0;
                    startHour += 1;
                } else {
                    startMinute = 30;
                }
            }
        }
        return timeSet.stream().sorted().collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * 将数字时间拼接成字符串
     *
     * @param hour   小时
     * @param minute 分钟
     * @return 拼接结果
     */
    public static String parseTimeToString(int hour, int minute) {
        StringBuilder sb = new StringBuilder();
        if (hour < 10) {
            sb.append(0);
        }
        sb.append(hour).append(":");
        if (minute == 0) {
            sb.append(0);
        }
        sb.append(minute);
        return sb.toString();
    }

    /**
     * 查看当前时间是否在店铺的营业时间内
     *
     * @param shopTimeRange 店铺的营业时间段  "16:37-18:37,07:30-22:40"
     * @return 是营业时间返回true 不是false
     */
    public static boolean isBusinessHours(String shopTimeRange) {
        if (shopTimeRange == null || "".equals(shopTimeRange)) {
            return false;
        }
        String[] timeRange = shopTimeRange.split(",");
        for (String range : timeRange) {
            String[] ranges = range.split("-");
            if (DateUtilsPlus.checkTimeRange(ranges[0], ranges[1])) {
                return true;
            }
        }
        return false;
    }

    /**
     * 查看当前时间是否在售点的营业时间内
     *
     * @param storeTimeRange 售点的营业时间段  "16:37-18:37"
     * @return 是营业时间返回true 不是false
     */
    public static boolean isStoreBusinessHours(String storeTimeRange) {
        if (EmptyUtils.isEmpty(storeTimeRange)) {
            return false;
        }
        String[] ranges = storeTimeRange.split("-");
        if (DateUtilsPlus.checkTimeRange(ranges[0], ranges[1])) {
            return true;
        }
        return false;
    }

    /**
     * 讲日期类型转换成LocalDateTime
     *
     * @param date java.util.Date日期类型
     * @return LocalDateTime对象
     */
    private static TemporalAccessor dateToLocalDateTime(Date date) {
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        return LocalDateTime.ofInstant(instant, zone);
    }

    /**
     * 获取当前时间后多少天
     *
     * @param day 天数
     * @return yyyy-MM-dd
     */
    public static String getPlusDays(int day) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DATE_HYPHEN);
        return dtf.format(LocalDate.now().plusDays(day));
    }

    /**
     * 把mysql时间字符串转换成LocalDateTime类型
     *
     * @param date 时间字符串
     * @return LocalDateTime对象
     */
    public static Long parseDateToTimestamp(String date) {
        LocalDateTime localDateTime = parseDateToHyphen(date);
        return localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();
    }

    /**
     * 把mysql时间字符串转换成LocalDateTime类型
     *
     * @param date 时间字符串
     * @return LocalDateTime对象
     */
    public static LocalDateTime parseDateToHyphen(String date) {
        return LocalDateTime.parse(date, DATETIME_HYPHEN_DTF);
    }

    /**
     * 获取当前小时数（24小时制）
     *
     * @return 小时数
     */
    public static Integer getCurrentHour() {
        return DateUtilsPlus.getHour(LocalDateTime.now());
    }

    /**
     * 获取当前分钟数（每小时60分制）
     *
     * @return 分钟数
     */
    public static Integer getCurrentMinute() {
        return DateUtilsPlus.getMinute(LocalDateTime.now());
    }

    /**
     * 获取指定时间的分钟数（24小时制）
     *
     * @param localDateTime 时间对象
     * @return 小时数
     */
    private static Integer getMinute(LocalDateTime localDateTime) {
        if (EmptyUtils.isEmpty(localDateTime)) {
            return null;
        }
        return localDateTime.getMinute();
    }

    /**
     * 获取指定时间的小时数（24小时制）
     *
     * @param localDateTime 时间对象
     * @return 小时数
     */
    public static Integer getHour(LocalDateTime localDateTime) {
        if (EmptyUtils.isEmpty(localDateTime)) {
            return null;
        }
        return localDateTime.getHour();
    }

    /**
     * 把当前日期按指定格式转换成字符串
     *
     * @param pattern 转换格式
     * @return 结果字符串
     */
    public static String formatCurrentDate(String pattern) {
        if (pattern == null) {
            return null;
        }
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern);
        return dtf.format(LocalDate.now());
    }

    /**
     * 把当前日期按 yyyy-MM-dd 转换成字符串
     *
     * @return 结果字符串
     */
    public static String formatCurrentDate() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DATE_HYPHEN);
        return dtf.format(LocalDate.now());
    }

    /**
     * 把当前日期按 yyyy-MM-dd HH:mm:ss 转换成字符串
     *
     * @return 结果字符串
     */
    public static String formatCurrentDateTime() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DATETIME_HYPHEN);
        return dtf.format(LocalDateTime.now());
    }

    /**
     * 时间字符串转LocalDateTime
     * 2020-03-16 09:27:30
     *
     * @return
     */
    public static LocalDateTime timeStringToLocalDateTime(String timeStr) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATETIME_HYPHEN);
        LocalDateTime localDateTime = LocalDateTime.parse(timeStr, dateTimeFormatter);
        return localDateTime;
    }

    /**
     * 检查时间是否距离当前时间24小时之前
     *
     * @param time 某个时间 2019-10-5 08:30:54
     * @return 结果 是true 否false
     */
    public static boolean judgmentDate(String time) {
        try {
            SimpleDateFormat format = new SimpleDateFormat(DATETIME_HYPHEN);
            Date startTime = format.parse(time);
            Date nowTime = new Date();
            long cha = nowTime.getTime() - startTime.getTime();
            if (cha < 0) {
                return false;
            }
            double result = cha * 1.0 / (1000 * 60 * 60);
            if (result <= 24) {
                return false;
            } else {
                return true;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 获取当月的1号
     *
     * @return 返回当月1号的日期：2020-09-01
     */
    public static String getCurrentFirstDayOfMonth() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DATE_HYPHEN);
        LocalDate now = LocalDate.now();
        LocalDate with = now.with(TemporalAdjusters.firstDayOfMonth());
        return dtf.format(with);
    }

    /**
     * 获取当月
     * @return 返回当月的日期：2021-09
     */
    public static String getCurrentMonth() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DATE_HYPHEN);
        LocalDate now = LocalDate.now();
        LocalDate with = now.with(TemporalAdjusters.firstDayOfMonth());
        String format = dtf.format(with);
        return format.substring(0,7);
    }

    /**
     * 将字符串按其格式拆解成Date类型
     *
     * @param strDate 时间字符串
     * @param pattern 时间字符串的格式
     * @return 结果Date对象
     */
    public static Date getDateForString(String strDate, String pattern) {
        if (strDate == null || pattern == null) {
            return null;
        }
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern);
        LocalDateTime localDateTime = LocalDateTime.parse(strDate, dtf);
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = localDateTime.atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * 获取开始时间指定分钟后的格式化时间
     *
     * @param afterMinutes 指定分钟
     * @return 格式化时间
     */
    public static String getStartTimeAfterMinutes(String startTime, int afterMinutes) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(DATETIME_HYPHEN);
        LocalDateTime localDateTime = LocalDateTime.parse(startTime, df).plusMinutes(afterMinutes);
        return DateUtilsPlus.formatDate(localDateTime, DateUtilsPlus.DATETIME_HYPHEN);

    }

    /**
     * 获取当前时间指定分钟后的格式化时间
     *
     * @param afterMinutes 指定分钟
     * @return 格式化时间
     */
    public static String getCurrentAfterMinutesTime(Integer afterMinutes) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(DATETIME_HYPHEN);
        String currentDateTime = formatCurrentDateTime();
        LocalDateTime localDateTime = LocalDateTime.parse(currentDateTime, df).plusMinutes(afterMinutes);
        return DateUtilsPlus.formatDate(localDateTime, DateUtilsPlus.DATETIME_HYPHEN);

    }

    /**
     * 根据指定格式转换指定日期
     *
     * @param sourceDate 日期格式一般传入LocalDate或LocalDateTime
     * @param pattern
     * @return
     */
    public static String formatDate(Object sourceDate, String pattern) {
        if (sourceDate == null || pattern == null) {
            return null;
        }
        //jdk1.8的线程安全日期类型
        TemporalAccessor localDate;
        //如果传入的是Date类型
        if (sourceDate instanceof Date) {
            localDate = dateToLocalDateTime((Date) sourceDate);
        } else {
            localDate = (TemporalAccessor) sourceDate;
        }
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern);
        return dtf.format(localDate);
    }

    /**
     * 比较两个"yyyy-MM-dd HH:mm:ss"格式的日期，之间相差多少毫秒,time2-time1
     * 登录冻结后前端页面提示时间字符串
     *
     * @param time1
     * @return
     */
    public static String hintTimeStr(String time1) {
        Date d1 = getDateForString(time1, DATETIME_HYPHEN);
        //当前系统时间
        String currentTime = formatCurrentDateTime();
        Date d2 = getDateForString(currentTime, DATETIME_HYPHEN);
        //毫秒
        Long millisecond = d1.getTime() - d2.getTime();
        //秒
        Long secondNum = (millisecond) / 1000;
        //分
        Long minuteNum = secondNum / 60;
        //算分钟的余数
        int minuteRemainder = Math.toIntExact(secondNum % 60);
        String str = "";
        if (minuteNum == 0) {
            if (secondNum <= 0 && millisecond > 0) {
                str = "马上";
            }
            if (secondNum > 0) {
                str = "将于" + minuteNum + "分" + minuteRemainder + "秒后";
            }
        }
        if (minuteNum > 0) {
            str = "将于" + minuteNum + "分" + minuteRemainder + "秒后";
        }
        return str;
    }

    /**
     * 校验日期是否在当前日期之后
     * @param date
     * @return
     */
    public static boolean checkDateAfterCurrentDate(String date) {
        try {
            SimpleDateFormat format = new SimpleDateFormat(DATE_HYPHEN);
            Date dateTime = format.parse(date);
            return dateTime.after(new Date());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 日期转LocalDateTime
     * @param dateStr "2021-09-13"
     * @param type 1:起始时间，2结束时间
     * @return
     */
    public static LocalDateTime dateToLocalDateTime(String dateStr, int type) {
        if(EmptyUtils.allNotEmpty(dateStr, type)){
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATETIME_HYPHEN);
            if(type ==1){
                return LocalDateTime.parse(dateStr + " 00:00:00", dateTimeFormatter);
            }
            if(type ==2){
                return LocalDateTime.parse(dateStr + " 23:59:59", dateTimeFormatter);
            }
        }
        return null;
    }

    public static void main(String[] args) {
        /*Set<String> strings = parseTimeListToHalfAnHour("07:30-22:30");
        if(strings.size() >0){
            Object[] strArr = strings.toArray();
            List<String> hourList = new ArrayList<>();
            for (int i = 0; i < strArr.length -1; i++) {
                String str = strArr[i] + GlobalConstants.RANGE_SEPARATOR + strArr[i + 1];
                hourList.add(str);
            }
            System.out.println(hourList);
        }*/
        /*System.out.println(getCurrentHour());
        System.out.println(getCurrentMinute());
        List<String> storeDeliveryTimeList = getStoreDeliveryTimeList("12:00-16:45");
        for (String s : storeDeliveryTimeList) {
            System.out.println(s);
        }*/
       /* Map<String, LocalDateTime> deliveryTimeMap = getDeliveryTimeMap(GlobalConstants.DEFAULT_DELIVERY_TIME);
        System.out.println(deliveryTimeMap);*/
        // System.out.println(isStoreBusinessHours("09:00-22:00"));
        /*System.out.println(getCurrentAfterMinutesTime(10));
        System.out.println(hintTimeStr("2021-09-03 16:08:00"));*/
    }
}
