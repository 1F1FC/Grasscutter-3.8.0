package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.SetPlayerNameRspOuterClass.SetPlayerNameRsp;

public class PacketSetPlayerNameRsp extends BasePacket {

    public PacketSetPlayerNameRsp(Player player) {
        this(player, 0);
    }

    public PacketSetPlayerNameRsp(Player player, int retcode) {
        super(PacketOpcodes.SetPlayerNameRsp);

        SetPlayerNameRsp proto =
                SetPlayerNameRsp.newBuilder().setNickName(player.getNickname()).setRetcode(retcode).build();

        this.setData(proto);
    }
}
