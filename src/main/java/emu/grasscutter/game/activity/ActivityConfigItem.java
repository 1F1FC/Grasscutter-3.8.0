package emu.grasscutter.game.activity;

import java.util.Date;
import java.util.List;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActivityConfigItem {
    int activityId;
    int activityType;
    int scheduleId;
    /** Resource-backed entry quest accepted by the quick-experience button. */
    int quickOpenMainQuestId;
    /** Optional permanent-replay day; zero keeps the configured calendar unchanged. */
    int fixedOpenDay;
    List<Integer> meetCondList;
    Date beginTime;
    Date openTime;
    Date closeTime;
    Date endTime;

    transient ActivityHandler activityHandler;

    public int getFirstDayStartTime() {
        if (fixedOpenDay <= 0) {
            return emu.grasscutter.utils.helpers.DateHelper.getUnixTime(beginTime);
        }
        long today = Math.floorDiv(java.time.Instant.now().getEpochSecond(), 86400) * 86400;
        return Math.toIntExact(today - (fixedOpenDay - 1L) * 86400);
    }

    void onLoad() {
        if (openTime == null) {
            this.openTime = beginTime;
        }

        if (closeTime == null) {
            this.closeTime = endTime;
        }
    }
}
