package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.ProfilePictureOuterClass.ProfilePicture;
import emu.grasscutter.net.proto.SetPlayerHeadImageRspOuterClass.SetPlayerHeadImageRsp;

public class PacketSetPlayerHeadImageRsp extends BasePacket {

    public PacketSetPlayerHeadImageRsp(Player player) {
        this(player, 0);
    }

    public PacketSetPlayerHeadImageRsp(Player player, int retcode) {
        super(PacketOpcodes.SetPlayerHeadImageRsp);

        SetPlayerHeadImageRsp proto =
                SetPlayerHeadImageRsp.newBuilder()
                        .setRetcode(retcode)
                        .setAvatarId(player.getHeadImage())
                        .setProfilePicture(ProfilePicture.newBuilder().setAvatarId(player.getHeadImage()))
                        .build();

        this.setData(proto);
    }
}
