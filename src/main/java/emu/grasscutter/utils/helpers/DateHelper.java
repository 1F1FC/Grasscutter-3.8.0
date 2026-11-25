package emu.grasscutter.utils.helpers;

import java.util.Calendar;
import java.util.Date;

public interface DateHelper {
    static Date onlyYearMonthDay(Date now) {
        var calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    static int getUnixTime(Date localDateTime) {
        // Configs use 1900/2999 as unbounded activity dates. A narrowing cast
        // wraps them into unrelated future/past dates and hides active events.
        // Keep timestamps within the server's signed Unix-second range.
        long seconds = localDateTime.getTime() / 1000L;
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, seconds));
    }
}
