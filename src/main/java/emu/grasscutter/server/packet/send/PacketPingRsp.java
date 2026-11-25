package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.PingRspOuterClass.PingRsp;

public class PacketPingRsp extends BasePacket {

    public PacketPingRsp(int clientSeq, int time) {
        this(clientSeq, time, 0);
    }

    public PacketPingRsp(int clientSeq, int time, int pingSeq) {
        super(PacketOpcodes.PingRsp, clientSeq);

        PingRsp p = PingRsp.newBuilder().setClientTime(time).setSeq(pingSeq).build();

        this.setData(p.toByteArray());
    }
}
