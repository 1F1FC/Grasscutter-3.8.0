package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.game.player.TeamInfo;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.SetUpAvatarTeamRspOuterClass.SetUpAvatarTeamRsp;
import emu.grasscutter.net.proto.RetcodeOuterClass.Retcode;

public class PacketSetUpAvatarTeamRsp extends BasePacket {

    public PacketSetUpAvatarTeamRsp(Player player, int teamId, TeamInfo teamInfo) {
        this(player, teamId, teamInfo, 0);
    }

    public PacketSetUpAvatarTeamRsp(Player player, int teamId, TeamInfo teamInfo, int sequence) {
        super(PacketOpcodes.SetUpAvatarTeamRsp, sequence);

        SetUpAvatarTeamRsp.Builder proto =
                SetUpAvatarTeamRsp.newBuilder()
                        .setTeamId(teamId)
                        .setCurAvatarGuid(player.getTeamManager().getCurrentCharacterGuid());

        for (int avatarId : teamInfo.getAvatars()) {
            proto.addAvatarTeamGuidList(player.getAvatars().getAvatarById(avatarId).getGuid());
        }

        this.setData(proto);
    }

    public PacketSetUpAvatarTeamRsp(Retcode retcode, int teamId, int sequence) {
        super(PacketOpcodes.SetUpAvatarTeamRsp, sequence);
        this.setData(SetUpAvatarTeamRsp.newBuilder().setRetcode(retcode.getNumber()).setTeamId(teamId));
    }
}
