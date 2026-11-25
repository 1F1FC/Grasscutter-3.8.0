package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.game.player.WidgetSlots;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.GetWidgetSlotRspOuterClass.GetWidgetSlotRsp;

public class PacketGetWidgetSlotRsp extends BasePacket {
    public PacketGetWidgetSlotRsp(Player player) {
        super(PacketOpcodes.GetWidgetSlotRsp);
        setData(GetWidgetSlotRsp.newBuilder().addAllSlotList(WidgetSlots.all(player)).build());
    }
}
