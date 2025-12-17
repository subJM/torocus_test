package com.torocus23.im.utils;

import android.content.Context;

import com.torocus23.R;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TimeUtil {
    /**
     * String型时间戳格式化
     *
     * @return
     */
    public static String LongFormatTime(Context mContext,Long time) {
        Date date = new Date();
        date.setTime(time);
        if (isThisYear(date)) {//今年
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
            if (isToday(date)) { //今天
                int minute = minutesAgo(time);
                if (minute <= 60) {//半小时之内
                    if (minute <= 5) {//五分钟之内，显示刚刚
                        return mContext.getResources().getString(R.string.just);
                    } else {
                        return minute + mContext.getResources().getString(R.string.minutes_ago);
                    }
                }else if(minute >60 && minute <= 120){
                    return minute/60 + mContext.getResources().getString(R.string.hour_ago);
                } else {
                    return simpleDateFormat.format(date);
                }
            } else {
                if (isYestYesterday(date)) {//昨天，显示昨天
                    return mContext.getResources().getString(R.string.yesterday)+" " + simpleDateFormat.format(date);
                } else if (isThisWeek(date)) {//本周,显示周几
                    String weekday = null;
                    if (date.getDay() == 1) {
                        weekday = mContext.getResources().getString(R.string.monday);
                    }
                    if (date.getDay() == 2) {
                        weekday = mContext.getResources().getString(R.string.tuesday);
                    }
                    if (date.getDay() == 3) {
                        weekday = mContext.getResources().getString(R.string.wednesday);
                    }
                    if (date.getDay() == 4) {
                        weekday = mContext.getResources().getString(R.string.thursday);
                    }
                    if (date.getDay() == 5) {
                        weekday = mContext.getResources().getString(R.string.friday);
                    }
                    if (date.getDay() == 6) {
                        weekday = mContext.getResources().getString(R.string.saturday);
                    }
                    if (date.getDay() == 0) {
                        weekday = mContext.getResources().getString(R.string.sunday);
                    }
                    return weekday + " " + simpleDateFormat.format(date);
                } else {
                    SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm");
                    return sdf.format(date);
                }
            }
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            return sdf.format(date);
        }
    }

    private static int minutesAgo(long time) {
        return (int) ((System.currentTimeMillis() - time) / (60000));
    }

    private static boolean isToday(Date date) {
        Date now = new Date();
        return (date.getYear() == now.getYear()) && (date.getMonth() == now.getMonth()) && (date.getDate() == now.getDate());
    }

    private static boolean isYestYesterday(Date date) {
        Date now = new Date();
        return (date.getYear() == now.getYear()) && (date.getMonth() == now.getMonth()) && (date.getDate() + 1 == now.getDate());
    }

    private static boolean isThisWeek(Date date) {
        Date now = new Date();
        if ((date.getYear() == now.getYear()) && (date.getMonth() == now.getMonth())) {
            if (now.getDay() - date.getDay() < now.getDay() && now.getDate() - date.getDate() > 0 && now.getDate() - date.getDate() < 7) {
                return true;
            }
        }
        return false;
    }

    private static boolean isThisYear(Date date) {
        Date now = new Date();
        return date.getYear() == now.getYear();
    }
}
