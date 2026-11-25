package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.ChangeAvatarRspOuterClass.ChangeAvatarRsp;
import emu.grasscutter.net.proto.RetcodeOuterClass;

public class PacketChangeAvatarRsp extends BasePacket {

    public PacketChangeAvatarRsp(long guid) {
        this(guid, 0, RetcodeOuterClass.Retcode.RET_SUCC_VALUE, 0);
    }

    public PacketChangeAvatarRsp(long guid, int skillId, int retcode, int sequence) {
        super(PacketOpcodes.ChangeAvatarRsp, sequence);

        ChangeAvatarRsp p =
                ChangeAvatarRsp.newBuilder()
                        .setRetcode(retcode)
                        .setCurGuid(guid)
                        .setSkillId(skillId)
                        .build();

        this.setData(p);
    }
}
