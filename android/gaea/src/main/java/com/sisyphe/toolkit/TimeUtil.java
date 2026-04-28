package com.sisyphe.toolkit;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

@Deprecated
public class TimeUtil {

    public static final SimpleDateFormat MYYYY_MM_DD_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
    public static final SimpleDateFormat MYYYYM_MDDHHMMSS_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
    public static final SimpleDateFormat MYYYYM_MDDHHMM_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);

    /**
     * 双击退出应用提示
     *
     * @param context
     * @return
     */
    public static long firstTime = 0;

    private TimeUtil() {
    }

    public static Date convertTimeStampToDate(long timeStamp) {
        return new Date(timeStamp * 1000L);
    }

    public static String convertDateToString(Date date, SimpleDateFormat simpleDateFormat) {
        return simpleDateFormat.format(date);
    }

    public static Date convertStringToDate(String dateStr, SimpleDateFormat simpleDateFormat) {
        return simpleDateFormat.parse(dateStr, new ParsePosition(0));
    }

    public static String convertTimeStampToString(long timeStamp, SimpleDateFormat simpleDateFormat) {
        return simpleDateFormat.format(convertTimeStampToDate(timeStamp / 1000));
    }

    /**
     * 日期转化时间戳
     */

    public static long getStringToDate(String dateString, SimpleDateFormat dateFormat) {
        Date date = new Date();
        try {
            date = dateFormat.parse(dateString);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date.getTime();
    }

    public static String getDateFromDate(@NonNull String time, SimpleDateFormat format) {
        long stringToDate = TimeUtil.getStringToDate(time, TimeUtil.MYYYYM_MDDHHMM_FORMAT);
        String homeDate = TimeUtil.convertTimeStampToString(stringToDate, format);
        return homeDate;
    }

    public static String getDateFromDate2(@NonNull String time, SimpleDateFormat format) {
        long stringToDate = TimeUtil.getStringToDate(time, TimeUtil.MYYYYM_MDDHHMMSS_FORMAT);
        String homeDate = TimeUtil.convertTimeStampToString(stringToDate, format);
        return homeDate;
    }

    public static String getDateFromDate(@NonNull String dateString, String format) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat(format);
            Date date = new Date(Long.parseLong(dateString));
            return dateFormat.format(date);
        } catch (Exception e) {
            return dateString;
        }
    }

    public static String getYMD(long time, int type) {
        Calendar cd = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"));
        cd.setTime(new Date(time));
        String value = "";
        switch (type) {
            case 1:
                //获取年份;
                value = cd.get(Calendar.YEAR) + "";
                break;
            case 2:
                //获取月份
                value = cd.get(Calendar.MONTH) + 1 + "";
                break;
            case 3:
                //获取日期
                value = cd.get(Calendar.DAY_OF_MONTH) + "";
                break;
            case 4:
                //获取月份（英文）
                Date d = new Date(time);
                SimpleDateFormat sf = new SimpleDateFormat("MMM", Locale.ENGLISH);
                value = sf.format(d);
                break;
            default:
                break;
        }


        return value;
    }

    /**
     * 分享日期
     */
    public static String getShareDate(long time, int type) {
        Calendar cd = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"));
        cd.setTime(new Date(time));
        String value = "";
        switch (type) {
            case 1:
                //获取年份;
                value = cd.get(Calendar.YEAR) + "";
                break;
            case 2:
                value = (cd.get(Calendar.MONTH) + 1) + "";
                if (value.length() == 1) {
                    value = "0" + value;
                }
                break;
            case 3:
                //获取日期
                value = cd.get(Calendar.DAY_OF_MONTH) + "";
                if (value.length() == 1) {
                    value = "0" + value;
                }
                break;
            default:
                break;
        }

        return value;
    }

    /**
     * 分享日期
     */
    public static String getShareDateTwo(long time, int type) {
        Calendar cd = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"));
        cd.setTime(new Date(time));
        String value = "";
        switch (type) {
            case 1:
                //获取年份;
                value = cd.get(Calendar.YEAR) + "";
                break;
            case 2:
                value = (cd.get(Calendar.MONTH) + 1) + "";
                break;
            case 3:
                //获取日期
                value = cd.get(Calendar.DAY_OF_MONTH) + "";
                break;
            default:
                break;
        }

        return value;
    }

    /**
     * 分享星期
     */
    public static String getShareWeek(long time) {

        Calendar cd = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"));
        cd.setTime(new Date(time));
        int week = cd.get(Calendar.DAY_OF_WEEK); //获取星期
        String weekString;
        switch (week) {
            case Calendar.SUNDAY:
                weekString = "周\n日";
                break;
            case Calendar.MONDAY:
                weekString = "周\n一";
                break;
            case Calendar.TUESDAY:
                weekString = "周\n二";
                break;
            case Calendar.WEDNESDAY:
                weekString = "周\n三";
                break;
            case Calendar.THURSDAY:
                weekString = "周\n四";
                break;
            case Calendar.FRIDAY:
                weekString = "周\n五";
                break;
            default:
                weekString = "周\n六";
                break;

        }

        return weekString;
    }


    /**
     * 是否星期六/星期日
     */
    public static boolean isWeekend(long time) {

        Calendar cd = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"));
        cd.setTime(new Date(time));
        int week = cd.get(Calendar.DAY_OF_WEEK); //获取星期
        return week == Calendar.SUNDAY || week == Calendar.SATURDAY;
    }

    public static String getWeekEnglish(long time) {
        Calendar cd = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"));
        cd.setTime(new Date(time));
        int week = cd.get(Calendar.DAY_OF_WEEK); //获取星期

        String weekString;
        switch (week) {
            case Calendar.SUNDAY:
                weekString = "Sun.";
                break;
            case Calendar.MONDAY:
                weekString = "Mon.";
                break;
            case Calendar.TUESDAY:
                weekString = "Tues.";
                break;
            case Calendar.WEDNESDAY:
                weekString = "Wed.";
                break;
            case Calendar.THURSDAY:
                weekString = "Thur.";
                break;
            case Calendar.FRIDAY:
                weekString = "Fri.";
                break;
            default:
                weekString = "Sat.";
                break;

        }

        return weekString;
    }

    public static boolean isExitApp(Context context) {
        long secondTime = System.currentTimeMillis();
        if (secondTime - firstTime > 2000) {
            Toast.makeText(context, "再按一次回到桌面", Toast.LENGTH_SHORT).show();
            firstTime = secondTime;
            return false;
        } else {
            return true;
        }
    }

    /**
     * 将格式化时间转换为时间戳
     *
     * @param time      格式化时间
     * @param formatStr 格式
     * @return 时间戳
     * @throws Exception
     */
    public static Long formatDataToData(String time, String formatStr) throws Exception {
        Date parse = new SimpleDateFormat(formatStr).parse(time);
        Long time1 = parse.getTime();
        return time1;
    }

    /**
     * 将时间戳转换为格式化时间
     *
     * @param time      时间戳
     * @param formatStr 格式
     * @return 格式化时间
     * @throws Exception
     */
    public static String dataToFormatData(Long time, String formatStr) throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat(formatStr);
        String time1 = sdf.format(new Date(time));
        return time1;
    }

    /**
     * 将格式化时间转换为时间戳
     *
     * @param time      格式化时间
     * @param formatStr 格式
     * @return 时间戳
     * @throws Exception
     */
    public static String formatDataToFormatData(String time, String formatStr, String toFormatData) throws Exception {
        Long time1 = formatDataToData(time, formatStr);
        String time2 = dataToFormatData(time1, toFormatData);
        return time2;
    }

}
