package com.brsx.torocus.common.util;

import org.apache.commons.lang3.StringUtils;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class DateUtils {
    public static final String Format_Date = "yyyy-MM-dd";
    public static final String Format_Time = "HH:mm:ss";
    public static final String Format_DateTime = "yyyy-MM-dd HH:mm:ss";
    public static final String Format_HH_MM_Time = "HH:mm";

    public static int daysBetween(Date smdate, Date bdate) {
        SimpleDateFormat sdf = new SimpleDateFormat(Format_Date);
        try {
            smdate = sdf.parse(sdf.format(smdate));
        } catch (ParseException e1) {
            e1.printStackTrace();
        }
        try {
            bdate = sdf.parse(sdf.format(bdate));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(smdate);
        long time1 = cal.getTimeInMillis();
        cal.setTime(bdate);
        long time2 = cal.getTimeInMillis();
        long between_days = (time2 - time1) / (1000 * 3600 * 24);
        return Integer.parseInt(String.valueOf(between_days));
    }

    public static long secondsBetween(Date smdate, Date bdate) {
        SimpleDateFormat sdf = new SimpleDateFormat(Format_DateTime);
        try {
            smdate = sdf.parse(sdf.format(smdate));
        } catch (ParseException e1) {
            e1.printStackTrace();
        }
        try {
            bdate = sdf.parse(sdf.format(bdate));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(smdate);
        long time1 = cal.getTimeInMillis();
        cal.setTime(bdate);
        long time2 = cal.getTimeInMillis();
        long between_seconds = (time2 - time1) / 1000;
        return between_seconds;
    }

    public static int daysBetween(long smdate, long bdate) {
        long between_days = (bdate - smdate) / (1000 * 3600 * 24);
        return Integer.parseInt(String.valueOf(between_days));
    }

    /**
     * @param @return
     * @return String
     * @throws
     * @Title: getCurrentDate
     * @Description: 获取当前日期 yyyy-MM-dd
     */
    public static String getCurrentDate() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    /**
     * @param @return
     * @return String
     * @throws
     * @Title: getCurrentDate2
     * @Description: 获取当前日期yyyyMMdd
     */
    public static String getCurrentDate2() {
        return new SimpleDateFormat("yyyyMMdd").format(new Date());
    }

    /**
     * @param @return
     * @return String
     * @throws
     * @Title: getCurrentDate3
     * @Description: 获取当前日期yyyyMMddHHmmss
     */
    public static String getCurrentDate3() {
        return new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    }

    public static String getCurrentDate(String format) {
        SimpleDateFormat t = new SimpleDateFormat(format);
        return t.format(new Date());
    }

    public static String getCurrentTime() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    public static String getCurrentTime(String format) {
        SimpleDateFormat t = new SimpleDateFormat(format);
        return t.format(new Date());
    }

    public static String getCurrentDateTime() {
        String format = "yyyy-MM-dd HH:mm:ss";
        return getCurrentDateTime(format);
    }

    public static int getDayOfWeek() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.DAY_OF_WEEK);
    }

    public static int getDayOfWeek(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.DAY_OF_WEEK);
    }

    public static int getDayOfMonth() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.DAY_OF_MONTH);
    }

    public static int getDayOfMonth(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.DAY_OF_MONTH);
    }

    public static int getMaxDayOfMonth(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    public static Date getFirstDayForDate(String date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(parse(date));
        cal.set(Calendar.DAY_OF_MONTH, 1);
        return cal.getTime();
    }

    public static Date getLastDayForDate(String date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(parse(date));
        cal.add(Calendar.MONTH, 1);
        cal.set(Calendar.DAY_OF_MONTH, 0);
        return cal.getTime();
    }

    public static int getDayOfYear() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.DAY_OF_YEAR);
    }

    public static int getDayOfYear(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.DAY_OF_YEAR);
    }

    public static int getDayOfWeek(String date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(parse(date));
        return cal.get(7);
    }

    public static int getDayOfMonth(String date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(parse(date));
        return cal.get(Calendar.DAY_OF_MONTH);
    }

    public static int getDayOfYear(String date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(parse(date));
        return cal.get(Calendar.DAY_OF_YEAR);
    }

    public static String getCurrentDateTime(String format) {
        SimpleDateFormat t = new SimpleDateFormat(format);
        return t.format(new Date());
    }

    public static String toString(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    public static String toDateTimeString(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }

    public static String toString(Date date, String format) {
        if (date == null) {
            return "";
        }
        SimpleDateFormat t = new SimpleDateFormat(format);
        return t.format(date);
    }

    public static String toTimeString(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("HH:mm:ss").format(date);
    }

    public static int compare(String date1, String date2) {
        return compare(date1, date2, "yyyy-MM-dd");
    }

    public static int compareTime(String time1, String time2) {
        return compareTime(time1, time2, "HH:mm:ss");
    }

    public static int compare(String date1, String date2, String format) {
        if (StringUtils.isEmpty(date1) || StringUtils.isEmpty(date2)) {
            return 0;
        }
        Date d1 = parse(date1, format);
        Date d2 = parse(date2, format);
        return d1.compareTo(d2);
    }

    public static int compare(Date date1, Date date2, String format) {
        return compare(toString(date1, format), toString(date2, format), format);
    }

    public static int compare(Date date1, Date date2) {
        return compare(toString(date1, Format_DateTime), toString(date2, Format_DateTime), Format_DateTime);
    }

    public static int compareTime(String time1, String time2, String format) {
        String[] arr1 = time1.split(":");
        String[] arr2 = time2.split(":");
        if (arr1.length < 2) {
            throw new RuntimeException("错误的时间值:" + time1);
        }
        if (arr2.length < 2) {
            throw new RuntimeException("错误的时间值:" + time2);
        }
        int h1 = Integer.parseInt(arr1[0]);
        int m1 = Integer.parseInt(arr1[1]);
        int h2 = Integer.parseInt(arr2[0]);
        int m2 = Integer.parseInt(arr2[1]);
        int s1 = 0;
        int s2 = 0;
        if (arr1.length == 3) {
            s1 = Integer.parseInt(arr1[2]);
        }
        if (arr2.length == 3) {
            s2 = Integer.parseInt(arr2[2]);
        }
        if ((h1 < 0) || (h1 > 23) || (m1 < 0) || (m1 > 59) || (s1 < 0) || (s1 > 59)) {
            throw new RuntimeException("错误的时间值:" + time1);
        }
        if ((h2 < 0) || (h2 > 23) || (m2 < 0) || (m2 > 59) || (s2 < 0) || (s2 > 59)) {
            throw new RuntimeException("错误的时间值:" + time2);
        }
        if (h1 != h2) {
            return h1 > h2 ? 1 : -1;
        }
        if (m1 == m2) {
            if (s1 == s2) {
                return 0;
            }
            return s1 > s2 ? 1 : -1;
        }
        return m1 > m2 ? 1 : -1;
    }

    public static boolean isTime(String time) {
        String[] arr = time.split(":");
        if (arr.length < 2) {
            return false;
        }
        try {
            int h = Integer.parseInt(arr[0]);
            int m = Integer.parseInt(arr[1]);
            int s = 0;
            if (arr.length == 3) {
                s = Integer.parseInt(arr[2]);
            }
            if ((h < 0) || (h > 23) || (m < 0) || (m > 59) || (s < 0) || (s > 59)) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    public static boolean isValidDate(String str) {
        if (StringUtils.isEmpty(str)) {
            return true;
        }
        boolean convertSuccess = true;
        // 指定日期格式为四位年/两位月份/两位日期，注意yyyy/MM/dd区分大小写；
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        try {
            // 设置lenient为false.
            // 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
            format.setLenient(false);
            format.parse(str);
        } catch (ParseException e) {
            // e.printStackTrace();
            // 如果throw java.text.ParseException或者NullPointerException，就说明格式不对
            convertSuccess = false;
        }
        return convertSuccess;
    }

    public static boolean isDate(String date) {
        String[] arr = date.split("-");
        if (arr.length < 3) {
            return false;
        }
        try {
            int y = Integer.parseInt(arr[0]);
            int m = Integer.parseInt(arr[1]);
            int d = Integer.parseInt(arr[2]);
            if ((y < 0) || (m > 12) || (m < 0) || (d < 0) || (d > 31)) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    /**
     * yyyy-MM格式的日期字符串
     *
     * @param date
     * @return
     */
    public static boolean isYMDate(String date) {
        String[] arr = date.split("-");
        if (arr.length != 2) {
            return false;
        }
        try {
            int y = Integer.parseInt(arr[0]);
            int m = Integer.parseInt(arr[1]);
            if ((y < 0) || (m > 12) || (m < 0)) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    public static boolean isWeekend(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int t = cal.get(7);
        return (t == 7) || (t == 1);
    }

    public static boolean isWeekend(String str) {
        return isWeekend(parse(str));
    }

    public static Date parse(String str) {
        if (StringUtils.isEmpty(str)) {
            return null;
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(str);
        } catch (ParseException e) {
        }
        return null;
    }

    public static Date parse(String str, String format) {
        if (StringUtils.isEmpty(str)) {
            return null;
        }
        try {
            SimpleDateFormat t = new SimpleDateFormat(format);
            return t.parse(str);
        } catch (ParseException e) {
        }
        return null;
    }

    public static Date parseDateTime(String str) {
        if (StringUtils.isEmpty(str)) {
            return null;
        }
        if (str.length() <= 10) {
            return parse(str);
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(str);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Date parseDateTime(String str, String format) {
        if (StringUtils.isEmpty(str)) {
            return null;
        }
        try {
            SimpleDateFormat t = new SimpleDateFormat(format);
            return t.parse(str);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Date addMinute(Date date, int count) {
        if (date == null) {
            return null;
        }
        return new Date(date.getTime() + 60000L * count);
    }

    public static Date addHour(Date date, int count) {
        if (date == null) {
            return null;
        }
        return new Date(date.getTime() + 3600000L * count);
    }

    public static Date addDay(Date date, int count) {
        if (date == null) {
            return null;
        }
        return new Date(date.getTime() + 86400000L * count);
    }

    public static Date subDay(Date date, int count) {
        if (date == null) {
            return null;
        }
        return new Date(date.getTime() - 86400000L * count);
    }

    public static Date addWeek(Date date, int count) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(3, count);
        return c.getTime();
    }

    public static Date addMonth(Date date, int count) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(2, count);
        return c.getTime();
    }

    public static Date addYear(Date date, int count) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(1, count);
        return c.getTime();
    }

    public static String toDisplayDateTime(String date) {
        if (StringUtils.isEmpty(date)) {
            return null;
        }
        try {
            if (isDate(date)) {
                return toDisplayDateTime(parse(date));
            }
            SimpleDateFormat t = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date d = t.parse(date);
            return toDisplayDateTime(d);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return "不是标准格式时间!";
    }

    public static String toDisplayDateTime(Date date) {
        long minite = (System.currentTimeMillis() - date.getTime()) / 60000L;
        if (minite < 60L) {
            return toString(date, "MM-dd") + " " + minite + "分钟前";
        }
        if (minite < 1440L) {
            return toString(date, "MM-dd") + " " + minite / 60L + "小时前";
        }
        return toString(date, "MM-dd") + " " + minite / 1440L + "天前";
    }

    public static String formatDateTime(long mss) {
        String DateTimes = null;
        long days = mss / (60 * 60 * 24);
        long hours = (mss % (60 * 60 * 24)) / (60 * 60);
        long minutes = (mss % (60 * 60)) / 60;
        long seconds = mss % 60;
        if (days > 0) {
            DateTimes = days + "天" + hours + "小时" + minutes + "分钟" + seconds + "秒";
        } else if (hours > 0) {
            DateTimes = hours + "小时" + minutes + "分钟" + seconds + "秒";
        } else if (minutes > 0) {
            DateTimes = minutes + "分钟" + seconds + "秒";
        } else {
            DateTimes = seconds + "秒";
        }
        return DateTimes;
    }

    /**
     * 当前时间的 一号
     *
     * @return 得到的时间格式 xxxx-xx-01
     */
    public static String getMouthFirstOne() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal_1 = Calendar.getInstance();// 获取当前日期
        cal_1.set(Calendar.DAY_OF_MONTH, 1);// 设置为1号,当前日期既为本月第一天
        String firstDay = format.format(cal_1.getTime());
        return firstDay;
    }

    /**
     * 格式化时间
     *
     * @param date
     * @param format
     * @return
     */
    public static String getFromToString(Date date, String format) {
        if (date == null) {
            return null;
        }
        if (StringUtils.isEmpty(format)) {
            format = "yyyy-MM-dd";
        }
        SimpleDateFormat s = new SimpleDateFormat(format);
        return s.format(date);
    }

    /**
     * 格式化时间
     *
     * @param time
     * @param format
     * @return
     */
    public static String getFormToString(Long time, String format) {
        if (time == null) {
            return null;
        }
        if (StringUtils.isEmpty(format)) {
            format = Format_Date;
        }
        SimpleDateFormat s = new SimpleDateFormat(format);
        return s.format(new Date(time));
    }

    /**
     * 格式化时间
     *
     * @param time
     * @return
     */
    public static String getFormToString(Long time) {
        if (time == null) {
            return null;
        }
        SimpleDateFormat s = new SimpleDateFormat(Format_Date);
        return s.format(new Date(time));
    }

    /**
     * 格式化时间
     *
     * @param date
     * @param format
     * @return
     */
    public static String getFromToString(String date, String format) {
        Date date2 = null;
        if (date == null) {
            return null;
        } else {
            date2 = parse(date);
        }
        if (StringUtils.isEmpty(format)) {
            format = "yyyy-MM-dd";
        }
        SimpleDateFormat s = new SimpleDateFormat(format);
        return s.format(date2);
    }

    /**
     * 获得当前时间的 后面第几天的时间
     *
     * @param nowDate 当前时间
     * @param days    后面第几天
     * @return
     */
    public static String getNextDay(String nowDate, Integer days) {
        if (StringUtils.isBlank(nowDate) || days == null) {
            return null;
        }
        Date date = parse(nowDate, "yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return getFromToString(calendar.getTime(), "yyyy-MM-dd");
    }

    /**
     * 得到传入时间是星期几
     *
     * @param date
     * @return
     */
    public static String getWeekDayTime(Date date) {
        String str[] = {"星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六"};// 字符串数组
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int day = calendar.get(Calendar.DAY_OF_WEEK);// 获取时间
        return str[day - 1];
    }

    /**
     * 返回两个日期段中包含的所有日期 如果两个日期相同则返回其中一个日期<br/>
     * 包含结束日期
     *
     * @param begDate 开始日期
     * @param endDate 结束日期
     * @return
     */
    public static String[] getDiffDateStrs(String begDate, String endDate) {
        String dateArr[] = null;
        if (begDate.equals(endDate)) {
            dateArr = new String[]{begDate};
        } else {
            Date sdate = parse(begDate);
            Date edate = parse(endDate);
            int day = daysBetween(sdate, edate) + 1;
            int dayNum = Math.abs(day);
            dateArr = new String[dayNum];
            if (day >= 0) {
                for (int i = 0; i < day; i++) {
                    String date = getNextDay(begDate, i);
                    dateArr[i] = date;
                }
            } else {
                for (int i = day; i < 0; i++) {
                    String date = getNextDay(begDate, i);
                    int abs = Math.abs(i);
                    dateArr[abs - 1] = date;
                }
            }
        }
        return dateArr;
    }

    /**
     * 返回两个日期段中包含的所有日期 如果两个日期相同则返回其中一个日期<br/>
     * 不包含结束日期
     *
     * @param begDate 开始日期
     * @param endDate 结束日期
     * @return
     */
    public static String[] getDiffDateStrAll(String begDate, String endDate) {
        String dateArr[] = null;
        if (begDate.equals(endDate)) {
            dateArr = new String[]{begDate};
        } else {
            Date sdate = parse(begDate);
            Date edate = parse(endDate);
            int day = daysBetween(sdate, edate);
            int dayNum = Math.abs(day);
            dateArr = new String[dayNum];
            if (day >= 0) {
                for (int i = 0; i < day; i++) {
                    String date = getNextDay(begDate, i);
                    dateArr[i] = date;
                }
            } else {
                for (int i = day; i < 0; i++) {
                    String date = getNextDay(begDate, i);
                    int abs = Math.abs(i);
                    dateArr[abs - 1] = date;
                }
            }
        }
        return dateArr;
    }

    /**
     * 对给定的两个日期之间的日期进行遍历
     *
     * @param startDate yyyy-MM-dd
     * @param endDate   yyyy-MM-dd
     * @return
     * @throws Exception
     * @date 2016-1-29 - 下午2:43:59
     */
    public static List<Date> getDiffDateSplit(String startDate, String endDate) throws Exception {
        return getDiffDateSplit(parse(startDate), parse(endDate));
    }

    /**
     * 对给定的两个日期之间的日期进行遍历
     *
     * @param startDate
     * @param endDate
     * @return
     * @throws Exception
     * @date 2016-1-29 - 下午2:43:59
     */
    public static List<Date> getDiffDateSplit(Date startDate, Date endDate) throws Exception {
        List<Date> dateList = new ArrayList<Date>();
        if (startDate.compareTo(endDate) == 0) {
            dateList.add(endDate);
        } else {
            if (!startDate.before(endDate)) {
                throw new Exception("开始时间应该在结束时间之后");
            }
            // long nd = 1000*24*60*60;//一天的毫秒数
            // long nh = 1000*60*60;//一小时的毫秒数
            // long nm = 1000*60;//一分钟的毫秒数
            // long ns = 1000;//一秒钟的毫秒数
            Long spi = endDate.getTime() - startDate.getTime();
            Long step = spi / (24 * 60 * 60 * 1000);// 相隔天数

            dateList.add(endDate);
            for (int i = 1; i <= step; i++) {
                dateList.add(new Date(dateList.get(i - 1).getTime() - (24 * 60 * 60 * 1000)));// 比上一天减一
            }

        }
        // Collections.sort(dateList, new ComparatorDate());
        return dateList;
    }

    /**
     * 对给定的两个日期之间的日期进行遍历
     *
     * @param startDate
     * @param endDate
     * @return
     */
    public static List<Date> getDiffDateList(String startDate, String endDate) {
        return getDiffDateList(parse(startDate), parse(endDate));
    }

    /**
     * 对给定的两个日期之间的日期进行遍历
     *
     * @param startDate
     * @param endDate
     * @return
     */
    public static List<Date> getDiffDateList(Date startDate, Date endDate) {
        List<Date> dateList = new ArrayList<>();

        while (startDate.compareTo(endDate) < 0) {
            dateList.add(startDate);

            // 加一天 24 * 60 * 60 * 1000
            startDate.setTime(startDate.getTime() + 86400000);
        }
        dateList.add(endDate);
        return dateList;
    }

    /**
     * 对给定的两个日期之间的日期进行遍历
     *
     * @param startDate
     * @param endDate
     * @return
     */
    public static List<String> getDiffFormatDateList(String startDate, String endDate) {
        return getDiffFormatDateList(parse(startDate), parse(endDate));
    }

    /**
     * 对给定的两个日期之间的日期进行遍历
     *
     * @param startDate
     * @param endDate
     * @return
     */
    public static List<String> getDiffFormatDateList(Date startDate, Date endDate) {
        Calendar startCal = Calendar.getInstance();
        Calendar endCal = Calendar.getInstance();
        startCal.setTime(startDate);
        endCal.setTime(endDate);

        List<String> dateList = new ArrayList<>();

        while (startCal.compareTo(endCal) < 0) {
            dateList.add(toString(startCal.getTime()));
            startCal.add(Calendar.DAY_OF_MONTH, 1);
        }
        dateList.add(toString(endCal.getTime()));
        return dateList;
    }

    /**
     * 计算两个日期相差多少月
     *
     * @param startDate
     * @param endDate
     * @return
     * @date 2017年12月18日 - 上午11:53:33
     */
    public static int getDiffMonths(Date startDate, Date endDate) {
        Calendar bef = Calendar.getInstance();
        Calendar aft = Calendar.getInstance();
        bef.setTime(startDate);
        aft.setTime(endDate);
        int result = aft.get(Calendar.MONTH) - bef.get(Calendar.MONTH);
        int month = (aft.get(Calendar.YEAR) - bef.get(Calendar.YEAR)) * 12;
        // System.out.println(Math.abs(month + result));
        return Math.abs(month + result);
    }

    /**
     * 计算两个日期相差多少天，推荐使用
     *
     * @param
     * @param endDate
     * @return
     * @date 2017年12月18日 - 上午11:48:48
     */
    public static int getDiffDaysPriority(Date beginDate, Date endDate) {
        Calendar beginCalendar = Calendar.getInstance();
        beginCalendar.setTime(beginDate);
        Calendar endCalendar = Calendar.getInstance();
        endCalendar.setTime(endDate);
        long beginTime = beginCalendar.getTime().getTime();
        long endTime = endCalendar.getTime().getTime();
        int betweenDays = (int) ((endTime - beginTime) / (1000 * 60 * 60 * 24));// 先算出两时间的毫秒数之差大于一天的天数

        endCalendar.add(Calendar.DAY_OF_MONTH, -betweenDays);// 使endCalendar减去这些天数，将问题转换为两时间的毫秒数之差不足一天的情况
        endCalendar.add(Calendar.DAY_OF_MONTH, -1);// 再使endCalendar减去1天
        if (beginCalendar.get(Calendar.DAY_OF_MONTH) == endCalendar.get(Calendar.DAY_OF_MONTH))// 比较两日期的DAY_OF_MONTH是否相等
        {
            return betweenDays + 1; // 相等说明确实跨天了
        } else {
            return betweenDays + 0; // 不相等说明确实未跨天
        }
    }

    /**
     * 计算两个日期是否是同一天
     *
     * @param date1
     * @param date2
     * @return
     */
    public static boolean isDayEqual(Date date1, Date date2) {
        return 0 == getDiffDays(date1, date2);
    }

    /**
     * 计算两个日期相差多少天，以天为单位计算
     *
     * @param startDate
     * @param endDate
     * @return
     * @date 2017年12月18日 - 上午11:48:48
     */
    public static int getDiffDays(Date startDate, Date endDate) {
        Calendar aCalendar = Calendar.getInstance();
        aCalendar.setTime(startDate);
        int day1 = aCalendar.get(Calendar.DAY_OF_YEAR);
        aCalendar.setTime(endDate);
        int day2 = aCalendar.get(Calendar.DAY_OF_YEAR);
        return day2 - day1;
    }

    /**
     * 计算两个日期相差多少天，以小时为单位计算
     *
     * @param endDate
     * @param startDate
     * @return
     * @date 2017年8月7日 - 下午2:47:37
     */
    public static long getDiffDay(Date endDate, Date startDate) {
        long nd = 1000 * 24 * 60 * 60;
        // long nh = 1000 * 60 * 60;
        // long nm = 1000 * 60;
        // long ns = 1000;
        // 获得两个时间的毫秒时间差异
        long diff = endDate.getTime() - startDate.getTime();
        // 计算差多少天
        long day = diff / nd;
        // 计算差多少小时
        // long hour = diff % nd / nh;
        // 计算差多少分钟
        // long min = diff % nd % nh / nm;
        // 计算差多少秒//输出结果
        // long sec = diff % nd % nh % nm / ns;
        return day;
    }

    /**
     * 计算两个日期相差多少小时
     *
     * @param endDate
     * @param startDate
     * @return
     * @date 2017年8月7日 - 下午2:47:37
     */
    public static long getDiffHour(Date endDate, Date startDate) {
        long nd = 1000 * 24 * 60 * 60;
        long nh = 1000 * 60 * 60;
        // long nm = 1000 * 60;
        // long ns = 1000;
        // 获得两个时间的毫秒时间差异
        long diff = endDate.getTime() - startDate.getTime();
        // 计算差多少天
        // long day = diff / nd;
        // 计算差多少小时
        long hour = diff % nd / nh;
        return hour;
    }

    /**
     * 计算两个日期相差多少分钟
     *
     * @param endDate
     * @param startDate
     * @return
     * @date 2017年8月7日 - 下午2:47:37
     */
    public static long getDiffMinute(Date endDate, Date startDate) {
        long nd = 1000 * 24 * 60 * 60;
        long nh = 1000 * 60 * 60;
        long nm = 1000 * 60;
        long dm = 24 * 60;
        // 获得两个时间的毫秒时间差异
        long diff = endDate.getTime() - startDate.getTime();
        // 计算差多少天
        long day = diff / nd;
        if (day > 0) {
            return day * dm;
        } else {
            // 计算一天内差多少小时
            long hour = diff % nd / nh;
            if (hour > 0) {
                return hour * 60;
            } else {
                // 计算一天内某一个小时内差多少分钟
                long hour_min = diff % nd % nh / nm;
                return hour_min;
            }
        }
    }

    /**
     * 计算两个日期相差多少秒
     *
     * @param endDate
     * @param startDate
     * @return
     * @date 2017年8月7日 - 下午2:47:37
     */
    public static long getDiffSecond(Date endDate, Date startDate) {

        long nd = 1000 * 24 * 60 * 60;
        long nh = 1000 * 60 * 60;
        long nm = 1000 * 60;
        long ns = 1000;
        long dm = 24 * 60;
        // 获得两个时间的毫秒时间差异
        long diff = endDate.getTime() - startDate.getTime();
        // 计算差多少天
        long day = diff / nd;
        if (day > 0) {
            return day * dm * 60;
        } else {
            // 计算一天内差多少小时
            long hour = diff % nd / nh;
            if (hour > 0) {
                return hour * 60 * 60;
            } else {
                // 计算一天内某一个小时内差多少分钟
                long min = diff % nd % nh / nm;
                if (min > 0) {
                    return min * 60;
                } else {
                    // 计算差多少秒//输出结果
                    long sec = diff % nd % nh % nm / ns;
                    return sec;
                }
            }
        }

    }

    /**
     * 格式化时间
     * 返回 yyyy-MM-dd HH:mm:ss 字符串
     *
     * @param date
     * @return
     */
    public static String getyyyyMMddHHmmss(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat s = new SimpleDateFormat(Format_DateTime);
        return s.format(date);
    }

    /**
     * 格式化时间的0点0分0秒
     *
     * @param date
     * @return
     */
    public static Date getFormatStartData(Date date) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        return calendar.getTime();
    }

    /**
     * 格式化时间的0点0分0秒
     *
     * @param date
     * @return
     */
    public static Date getFormatStartDate2(Date date) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * 格式化时间的23点59分59秒
     *
     * @param date
     * @return
     */
    public static Date getFormatEndDate(Date date) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        return calendar.getTime();
    }

    /**
     * 格式化时间的23点59分59秒
     *
     * @param date
     * @return
     */
    public static Date getFormatEndDate2(Date date) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    /**
     * 格式化时间为当前月的开始时间
     *
     * @param date
     * @return
     */
    public static Date getFormatMonthStartEndDate(Date date) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);

        calendar.set(Calendar.DATE, calendar.getActualMinimum(Calendar.DATE));

        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * 格式化时间为当前月的结束时间
     *
     * @param date
     * @return
     */
    public static Date getFormatMonthEndDate(Date date) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);

        calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DATE));

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    /**
     * 格式化时间的秒数到59秒
     *
     * @param date
     * @return
     */
    public static Date getFormatSecondEndDate(Date date) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.SECOND, 59);
        return calendar.getTime();
    }

    /**
     * 指定时间加second秒
     *
     * @param date
     * @param second
     * @return
     */
    public static Date addSecond(Date date, int second) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.SECOND, calendar.get(Calendar.SECOND) + second);
        return calendar.getTime();
    }

    /**
     * 为指定时间设置小时为hour
     *
     * @param date
     * @param hour
     * @return
     */
    public static Date setHour(Date date, int hour) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        return calendar.getTime();
    }

    /**
     * 为指定时间设置分钟为minute
     *
     * @param date
     * @param minute
     * @return
     */
    public static Date setMinute(Date date, int minute) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.MINUTE, minute);
        return calendar.getTime();
    }

    /**
     * 为指定时间设置秒为second
     *
     * @param date
     * @param second
     * @return
     */
    public static Date setSecond(Date date, int second) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.SECOND, second);
        return calendar.getTime();
    }

    /**
     * 为指定时间设置小时为hour，分钟为minute
     *
     * @param date
     * @param hour
     * @param minute
     * @return
     */
    public static Date setHourAndMinute(Date date, int hour, int minute) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        return calendar.getTime();
    }

    /**
     * 为指定时间上增加时、分
     *
     * @param date
     * @param hour
     * @param minute
     * @return
     * @date 2019年1月4日 下午6:10:09
     */
    public static Date setDateAddHourOrMinute(Date date, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hour);
        calendar.add(Calendar.MINUTE, minute);
        return calendar.getTime();
    }

    /**
     * 获取字符串中的"时"、"分" 格式HH:mm
     *
     * @param dateStr
     * @return
     */
    public static Map<String, Integer> getHourAndMinute(String dateStr) {
        Date parseDate = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Format_HH_MM_Time);
            parseDate = sdf.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        assert parseDate != null;

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(parseDate);

        Map<String, Integer> hmMap = new HashMap<>(2);
        hmMap.put("hour", calendar.get(Calendar.HOUR_OF_DAY));
        hmMap.put("minute", calendar.get(Calendar.MINUTE));
        return hmMap;
    }

    /**
     * 获取当天开始时间
     *
     * @return
     */
    public static Date getDayBegin() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);//0点
        cal.set(Calendar.MINUTE, 0);//0分
        cal.set(Calendar.SECOND, 0);//0秒
        cal.set(Calendar.MILLISECOND, 0);//0毫秒
        return cal.getTime();
    }

    /**
     * 获取昨天开始时间
     *
     * @return
     */
    public static Date getBeginDayOfYesterday() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(getDayBegin());//当天开始时间
        cal.add(Calendar.DAY_OF_MONTH, -1);//当天月份天数减1
        return cal.getTime();
    }


    /**
     * 获取当天结束时间
     *
     * @return
     */
    public static Date getDayEnd() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);//23点
        cal.set(Calendar.MINUTE, 59);//59分
        cal.set(Calendar.SECOND, 59);//59秒
        return cal.getTime();
    }


    /**
     * 获取昨天结束时间
     *
     * @return
     */
    public static Date getEndDayOfYesterday() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(getDayEnd());//当天结束时间
        cal.add(Calendar.DAY_OF_MONTH, -1);//当天月份天数减1
        return cal.getTime();
    }

    /**
     * 获取前n月或者后n月
     *
     * @return
     */
    public static Date getStepMonth(int step) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.MONTH, step);
        return c.getTime();
    }

    /**
     * 将"2015-08-31 21:08:06"型字符串转化为Date
     *
     * @param str
     * @return
     * @throws ParseException
     */
    public static Date StringToDate(String str) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = (Date) formatter.parse(str);
        return date;
    }

    /**
     * 获取某个日期的开始时间
     */
    public static Timestamp getDayStartTime(Date d) {
        Calendar calendar = Calendar.getInstance();
        if (null != d)
            calendar.setTime(d);
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return new Timestamp(calendar.getTimeInMillis());
    }


    /**
     * 获取某个日期的结束时间
     */
    public static Timestamp getDayEndTime(Date d) {
        Calendar calendar = Calendar.getInstance();
        if (null != d)
            calendar.setTime(d);
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH), 23, 59, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return new Timestamp(calendar.getTimeInMillis());
    }

    /**
     * 获取本周开始时间
     */
    public static Date getBeginDayOfWeek() {
        Date date = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int dayofweek = cal.get(Calendar.DAY_OF_WEEK);
        if (dayofweek == 1) {
            dayofweek += 7;
        }
        cal.add(Calendar.DATE, 2 - dayofweek);
        return getDayStartTime(cal.getTime());
    }

    /**
     * 获取本周结束时间
     */
    public static Date getEndDayOfWeek() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(getBeginDayOfWeek());
        cal.add(Calendar.DAY_OF_WEEK, 6);
        Date weekEndSta = cal.getTime();
        return getDayEndTime(weekEndSta);
    }

    /**
     * 获取当前时间三个月内开始时间
     */
    public static Date getThreeMonth() {
        Date dNow = new Date();   //当前时间
        Date dBefore = new Date();
        Calendar calendar = Calendar.getInstance(); //得到日历
        calendar.setTime(dNow);//把当前时间赋给日历
        calendar.add(Calendar.MONTH, -3);  //设置为前3月
        dBefore = calendar.getTime();   //得到前3月的时间
        return getDayStartTime(dBefore);
    }

    /**
     * 获取当前时间半年内开始时间
     */
    public static Date getHalfYears() {
        Date dNow = new Date();   //当前时间
        Date dBefore = new Date();
        Calendar calendar = Calendar.getInstance(); //得到日历
        calendar.setTime(dNow);//把当前时间赋给日历
        calendar.add(Calendar.MONTH, -6);  //设置为前6月
        dBefore = calendar.getTime();   //得到前3月的时间
        return getDayStartTime(dBefore);
    }

    public static void main(String[] args) throws ParseException {

//        Date currentDate = new Date();
//        System.out.println(toString(getBeginDayOfWeek(), Format_DateTime));
        System.out.println(toString(getHalfYears(), Format_DateTime));
    }
}
