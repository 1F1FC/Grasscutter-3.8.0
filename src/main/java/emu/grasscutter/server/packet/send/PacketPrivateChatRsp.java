package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.PrivateChatRspOuterClass.PrivateChatRsp;

public final class PacketPrivateChatRsp extends BasePacket {
    public PacketPrivateChatRsp(int retcode) {
        super(PacketOpcodes.PrivateChatRsp);
        setData(PrivateChatRsp.newBuilder().setRetcode(retcode));
    }
}
