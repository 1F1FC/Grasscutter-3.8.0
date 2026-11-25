package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.WearEquipRspOuterClass.WearEquipRsp;

public class PacketWearEquipRsp extends BasePacket {

    public PacketWearEquipRsp(long avatarGuid, long equipGuid) {
        this(avatarGuid, equipGuid, 0);
    }

    public PacketWearEquipRsp(long avatarGuid, long equipGuid, int retcode) {
        super(PacketOpcodes.WearEquipRsp);

        WearEquipRsp proto =
                WearEquipRsp.newBuilder().setAvatarGuid(avatarGuid).setEquipGuid(equipGuid)
                        .setRetcode(retcode).build();

        this.setData(proto);
    }
}
