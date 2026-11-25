package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.SetWidgetSlotReqOuterClass.SetWidgetSlotReq;
import emu.grasscutter.net.proto.SetWidgetSlotRspOuterClass.SetWidgetSlotRsp;

public class PacketSetWidgetSlotRsp extends BasePacket {
    public PacketSetWidgetSlotRsp(SetWidgetSlotReq request, int retcode) {
        super(PacketOpcodes.SetWidgetSlotRsp);
        setData(SetWidgetSlotRsp.newBuilder().setRetcode(retcode).setMaterialId(request.getMaterialId())
                .setOpValue(request.getOpValue()).addAllTagListValue(request.getTagListValueList()).build());
    }
}
