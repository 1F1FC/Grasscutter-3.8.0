package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.game.player.WidgetSlots;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.AllWidgetDataNotifyOuterClass.AllWidgetDataNotify;

public class PacketAllWidgetDataNotify extends BasePacket {
    public PacketAllWidgetDataNotify(Player player) {
        super(PacketOpcodes.AllWidgetDataNotify);
        setData(AllWidgetDataNotify.newBuilder().addAllSlotList(WidgetSlots.all(player)).build());
    }
}
