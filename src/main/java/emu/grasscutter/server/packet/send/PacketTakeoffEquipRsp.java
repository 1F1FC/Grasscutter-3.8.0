package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.TakeoffEquipRspOuterClass.TakeoffEquipRsp;

public class PacketTakeoffEquipRsp extends BasePacket {

    public PacketTakeoffEquipRsp(long avatarGuid, int slot) {
        this(avatarGuid, slot, 0);
    }

    public PacketTakeoffEquipRsp(long avatarGuid, int slot, int retcode) {
        super(PacketOpcodes.TakeoffEquipRsp);

        TakeoffEquipRsp proto =
                TakeoffEquipRsp.newBuilder().setAvatarGuid(avatarGuid).setSlot(slot)
                        .setRetcode(retcode).build();

        this.setData(proto);
    }
}
