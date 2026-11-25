package emu.grasscutter.game.activity;

import emu.grasscutter.net.proto.ActivityInfoOuterClass.ActivityInfo;
import emu.grasscutter.net.proto.FeatureActivity38Proto.FeatureActivityInfo;
import emu.grasscutter.net.proto.FeatureActivity38Proto.FeatureActivityWatcherInfo;
import java.util.Set;

/** Maps the existing activity model into the verified 3.8 UI bootstrap fields. */
public final class ActivityProtocol38 {
    // This is UI/detail support, not a claim that every challenge is implemented.
    // Other activity types remain disabled until their native detail graph is verified.
    private static final Set<Integer> SUPPORTED_ACTIVITY_TYPES = Set.of(3800);

    private ActivityProtocol38() {}

    public static boolean supportsActivityType(int activityType) {
        return SUPPORTED_ACTIVITY_TYPES.contains(activityType) && PenumbraActivity38.isAvailable();
    }

    public static FeatureActivityInfo encode(ActivityInfo info) {
        return encode(info, false);
    }

    public static FeatureActivityInfo encode(ActivityInfo info, boolean quickOpened) {
        return encode(info, quickOpened, null);
    }

    public static FeatureActivityInfo encode(ActivityInfo info, boolean quickOpened, PlayerActivityData data) {
        var proto = FeatureActivityInfo.newBuilder()
                .setActivityId(info.getActivityId())
                .setActivityType(info.getActivityType())
                .setScheduleId(info.getScheduleId())
                .setBeginTime(info.getBeginTime())
                .setEndTime(info.getEndTime())
                .setFirstDayStartTime(info.getFirstDayStartTime())
                .setIsFinished(info.getIsFinished())
                .setIsQuickOpen(quickOpened);
        proto.addAllMeetCondList(info.getMeetCondListList());
        if (info.getActivityType() == 3800) {
            proto.setPenumbraInfo(PenumbraActivity38.encode(info, data));
        }
        for (var watcher : info.getWatcherInfoListList()) {
            proto.addWatcherInfoList(FeatureActivityWatcherInfo.newBuilder()
                    .setWatcherId(watcher.getWatcherId())
                    .setCurProgress(watcher.getCurProgress())
                    .setTotalProgress(watcher.getTotalProgress())
                    .setIsTakenReward(watcher.getIsTakenReward()));
        }
        return proto.build();
    }
}
