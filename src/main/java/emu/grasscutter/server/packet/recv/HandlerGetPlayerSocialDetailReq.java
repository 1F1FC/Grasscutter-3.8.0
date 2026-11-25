package emu.grasscutter.server.packet.recv;

import static emu.grasscutter.config.Configuration.GAME_INFO;

import emu.grasscutter.GameConstants;
import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.GetPlayerSocialDetailReqOuterClass.GetPlayerSocialDetailReq;
import emu.grasscutter.net.proto.SocialDetailOuterClass.SocialDetail;
import emu.grasscutter.net.proto.ProfilePictureOuterClass.ProfilePicture;
import emu.grasscutter.net.proto.FriendOnlineStateOuterClass.FriendOnlineState;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.game.SceneHandshake;
import emu.grasscutter.server.packet.send.PacketGetPlayerSocialDetailRsp;

@Opcodes(PacketOpcodes.GetPlayerSocialDetailReq)
public class HandlerGetPlayerSocialDetailReq extends PacketHandler {

    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        GetPlayerSocialDetailReq req = GetPlayerSocialDetailReq.parseFrom(payload);

        SocialDetail.Builder detail;
        if (req.getUid() == GameConstants.SERVER_CONSOLE_UID) {
            var account = GAME_INFO.serverAccount;
            detail = SocialDetail.newBuilder()
                    .setUid(GameConstants.SERVER_CONSOLE_UID)
                    .setNickname(account.nickName)
                    .setLevel(account.adventureRank)
                    .setWorldLevel(account.worldLevel)
                    .setSignature(account.signature)
                    .setNameCardId(account.nameCardId)
                    .setProfilePicture(ProfilePicture.newBuilder().setAvatarId(account.avatarId))
                    .setOnlineState(FriendOnlineState.FRIEND_ONLINE_STATE_ONLINE);
        } else {
            detail = session.getServer().getSocialDetailByUid(req.getUid());
        }

        if (detail != null) {
            detail.setIsFriend(req.getUid() == GameConstants.SERVER_CONSOLE_UID
                    || session.getPlayer().getFriendsList().isFriendsWith(req.getUid()));
        }

        SceneHandshake.reply(session, new PacketGetPlayerSocialDetailRsp(detail), header);
    }
}
