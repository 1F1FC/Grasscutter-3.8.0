package emu.grasscutter.server.packet.recv;

import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.UpdatePlayerShowAvatarListReqOuterClass;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketUpdatePlayerShowAvatarListRsp;

@Opcodes(PacketOpcodes.UpdatePlayerShowAvatarListReq)
public class HandlerUpdatePlayerShowAvatarListReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        UpdatePlayerShowAvatarListReqOuterClass.UpdatePlayerShowAvatarListReq req =
                UpdatePlayerShowAvatarListReqOuterClass.UpdatePlayerShowAvatarListReq.parseFrom(payload);

        var player = session.getPlayer();
        var ids = req.getShowAvatarIdListList();
        boolean valid = ids.size() <= 8
                && new java.util.HashSet<>(ids).size() == ids.size()
                && ids.stream().allMatch(id -> player.getAvatars().hasAvatar(id));
        if (valid) {
            player.setShowAvatars(req.getIsShowAvatar());
            player.setShowAvatarList(new java.util.ArrayList<>(ids));
            player.save();
        }
        sendResponse(session, header,
                new PacketUpdatePlayerShowAvatarListRsp(
                        player.isShowAvatars(), player.getShowAvatarList(), valid ? 0 : -1));
    }
}
