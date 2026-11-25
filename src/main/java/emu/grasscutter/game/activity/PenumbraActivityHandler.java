package emu.grasscutter.game.activity;

import emu.grasscutter.game.props.ActivityType;
import emu.grasscutter.net.proto.ActivityInfoOuterClass.ActivityInfo;

@GameActivity(ActivityType.NEW_ACTIVITY_PENUMBRA_ADVENTURE)
public class PenumbraActivityHandler extends ActivityHandler {
    @Override public void onInitPlayerActivityData(PlayerActivityData data) {
        data.setDetail(com.google.gson.JsonParser.parseString(PenumbraActivity38.initialSavedDetail()));
    }
    @Override public void onProtoBuild(PlayerActivityData data,ActivityInfo.Builder info) {
        // The supplied old Server/ActivityCondGroups.json does not contain group 202301.
        // Evaluate the pinned real 3.8 conditions instead of discarding unknown types.
        var ids=new java.util.TreeSet<>(info.getMeetCondListList());
        ids.addAll(PenumbraActivity38.metConditions(info.build(),data));
        info.clearMeetCondList().addAllMeetCondList(ids);
    }
}
