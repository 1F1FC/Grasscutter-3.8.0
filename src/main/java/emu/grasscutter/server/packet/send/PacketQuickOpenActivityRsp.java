package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.QuickOpenActivityRspOuterClass.QuickOpenActivityRsp;

public class PacketQuickOpenActivityRsp extends BasePacket {
    public PacketQuickOpenActivityRsp(int activityId, int retcode) {
        super(PacketOpcodes.QuickOpenActivityRsp);
        setData(QuickOpenActivityRsp.newBuilder().setActivityId(activityId).setRetcode(retcode));
    }
}
