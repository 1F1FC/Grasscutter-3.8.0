package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.UpdatePlayerShowAvatarListRspOuterClass.UpdatePlayerShowAvatarListRsp;
import java.util.List;

public class PacketUpdatePlayerShowAvatarListRsp extends BasePacket {

    public PacketUpdatePlayerShowAvatarListRsp(boolean isShowAvatar, List<Integer> avatarIds) {
        this(isShowAvatar, avatarIds, 0);
    }

    public PacketUpdatePlayerShowAvatarListRsp(boolean isShowAvatar, List<Integer> avatarIds, int retcode) {
        super(PacketOpcodes.UpdatePlayerShowAvatarListRsp);

        UpdatePlayerShowAvatarListRsp proto =
                UpdatePlayerShowAvatarListRsp.newBuilder()
                        .setIsShowAvatar(isShowAvatar)
                        .addAllShowAvatarIdList(avatarIds)
                        .setRetcode(retcode)
                        .build();

        this.setData(proto);
    }
}
