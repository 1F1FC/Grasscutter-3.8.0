package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.activity.ActivityManager;
import emu.grasscutter.game.activity.ActivityProtocol38;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.FeatureActivity38Proto.FeatureGetActivityInfoRsp;
import java.util.Objects;
import java.util.Set;

public class PacketGetActivityInfoRsp extends BasePacket {
    public PacketGetActivityInfoRsp(Set<Integer> activityIdList, ActivityManager activityManager) {
        super(PacketOpcodes.GetActivityInfoRsp);

        var proto = FeatureGetActivityInfoRsp.newBuilder();

        activityIdList.stream()
                .map(activityManager::getNativeInfoProtoByActivityId)
                .filter(Objects::nonNull)
                .forEach(proto::addActivityInfoList);

        this.setData(proto);
    }
}
