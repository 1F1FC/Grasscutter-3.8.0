package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.RetcodeOuterClass.Retcode;
import emu.grasscutter.net.proto.SetOpenStateRspOuterClass.SetOpenStateRsp;

public class PacketSetOpenStateRsp extends BasePacket {
    public PacketSetOpenStateRsp(int openState, int value) {
        this(openState, value, 0);
    }

    public PacketSetOpenStateRsp(int openState, int value, int sequence) {
        super(PacketOpcodes.SetOpenStateRsp, sequence);

        SetOpenStateRsp proto = SetOpenStateRsp.newBuilder().setKey(openState).setValue(value).build();

        this.setData(proto);
    }

    public PacketSetOpenStateRsp(Retcode retcode) {
        this(retcode, 0);
    }

    public PacketSetOpenStateRsp(Retcode retcode, int sequence) {
        super(PacketOpcodes.SetOpenStateRsp, sequence);

        SetOpenStateRsp proto = SetOpenStateRsp.newBuilder().setRetcode(retcode.getNumber()).build();

        this.setData(proto);
    }
}
