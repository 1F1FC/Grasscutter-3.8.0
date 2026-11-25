package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.ActivityInfoNotifyOuterClass;
import emu.grasscutter.net.proto.ActivityInfoOuterClass;
import emu.grasscutter.game.activity.ActivityProtocol38;
import emu.grasscutter.net.proto.FeatureActivity38Proto.FeatureActivityInfoNotify;

public class PacketActivityInfoNotify extends BasePacket {

    public PacketActivityInfoNotify(ActivityInfoOuterClass.ActivityInfo activityInfo) {
        this(activityInfo, false);
    }

    public PacketActivityInfoNotify(ActivityInfoOuterClass.ActivityInfo activityInfo, boolean quickOpened) {
        this(ActivityProtocol38.encode(activityInfo, quickOpened));
    }

    public PacketActivityInfoNotify(emu.grasscutter.net.proto.FeatureActivity38Proto.FeatureActivityInfo activityInfo) {
        super(PacketOpcodes.ActivityInfoNotify);

        var proto = FeatureActivityInfoNotify.newBuilder();

        proto.setActivityInfo(activityInfo);

        this.setData(proto);
    }
}
