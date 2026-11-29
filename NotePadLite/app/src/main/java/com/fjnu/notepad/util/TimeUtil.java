package com.fjnu.notepad.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** 时间显示工具：把毫秒时间戳格式化成列表中的相对时间 */
public final class TimeUtil {

    private TimeUtil() {
    }

    /**
     * 列表中的时间戳文本：
     * 1 分钟内 -> 刚刚；1 小时内 -> x 分钟前；
     * 当天 -> 今天 HH:mm；昨天 -> 昨天 HH:mm；
     * 今年 -> M月d日 HH:mm；更早 -> yyyy年M月d日
     */
    public static String relative(long timeMillis) {
        long now = System.currentTimeMillis();
        long diff = Math.max(0, now - timeMillis);
        if (diff < 60 * 1000L) {
            return "刚刚";
        }
        if (diff < 60 * 60 * 1000L) {
            return (diff / (60 * 1000L)) + " 分钟前";
        }
        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(timeMillis);
        Calendar today = Calendar.getInstance();

        String hm = new SimpleDateFormat("HH:mm", Locale.CHINA).format(new Date(timeMillis));
        if (isSameDay(target, today)) {
            return "今天 " + hm;
        }
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(target, yesterday)) {
            return "昨天 " + hm;
        }
        if (target.get(Calendar.YEAR) == today.get(Calendar.YEAR)) {
            return new SimpleDateFormat("M月d日 HH:mm", Locale.CHINA).format(new Date(timeMillis));
        }
        return new SimpleDateFormat("yyyy年M月d日", Locale.CHINA).format(new Date(timeMillis));
    }

    /** 完整的日期时间，用于编辑器中的创建/修改时间 */
    public static String full(long timeMillis) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)
                .format(new Date(timeMillis));
    }

    private static boolean isSameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}
