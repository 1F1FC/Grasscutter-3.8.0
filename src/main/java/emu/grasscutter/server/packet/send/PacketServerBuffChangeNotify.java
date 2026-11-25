package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.game.player.PlayerBuffManager.PlayerBuff;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.ServerBuffChangeNotifyOuterClass.ServerBuffChangeNotify;
import emu.grasscutter.net.proto.ServerBuffChangeNotifyOuterClass.ServerBuffChangeNotify.ServerBuffChangeType;
import java.util.Collection;
import java.util.stream.Stream;

public class PacketServerBuffChangeNotify extends BasePacket {

    public PacketServerBuffChangeNotify(
            Player player, ServerBuffChangeType changeType, PlayerBuff buff) {
        this(player, changeType, Stream.of(buff), buff.getAvatarGuid());
    }

    public PacketServerBuffChangeNotify(
            Player player, ServerBuffChangeType changeType, Collection<PlayerBuff> buffs) {
        this(player, changeType, buffs.stream());
    }

    public PacketServerBuffChangeNotify(
            Player player, ServerBuffChangeType changeType, Stream<PlayerBuff> buffs) {
        this(player, changeType, buffs, 0L);
    }

    private PacketServerBuffChangeNotify(
            Player player, ServerBuffChangeType changeType, Stream<PlayerBuff> buffs, long avatarGuid) {
        super(PacketOpcodes.ServerBuffChangeNotify);

        var proto = ServerBuffChangeNotify.newBuilder();

        if (avatarGuid != 0L) {
            proto.addAvatarGuidList(avatarGuid);
        } else {
            player.getTeamManager().getActiveTeam().stream()
                    .mapToLong(entity -> entity.getAvatar().getGuid())
                    .forEach(proto::addAvatarGuidList);
        }

        proto.setServerBuffChangeType(changeType);
        buffs.map(PlayerBuff::toProto).forEach(proto::addServerBuffList);

        this.setData(proto);
    }
}
