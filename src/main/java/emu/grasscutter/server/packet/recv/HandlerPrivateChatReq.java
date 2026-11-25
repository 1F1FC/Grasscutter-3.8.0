package emu.grasscutter.server.packet.recv;

import emu.grasscutter.GameConstants;
import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.PrivateChatReqOuterClass.PrivateChatReq;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.game.SceneHandshake;
import emu.grasscutter.server.packet.send.PacketPrivateChatRsp;
import emu.grasscutter.net.proto.RetcodeOuterClass.Retcode;

@Opcodes(PacketOpcodes.PrivateChatReq)
public class HandlerPrivateChatReq extends PacketHandler {

    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        PrivateChatReq req = PrivateChatReq.parseFrom(payload);
        PrivateChatReq.ContentCase content = req.getContentCase();
        if (req.getTargetUid() != GameConstants.SERVER_CONSOLE_UID
                && session.getServer().getPlayerByUid(req.getTargetUid()) == null) {
            SceneHandshake.reply(session, new PacketPrivateChatRsp(Retcode.RET_FAIL_VALUE), header);
            return;
        }

        if (content == PrivateChatReq.ContentCase.TEXT) {
            session
                    .getServer()
                    .getChatSystem()
                    .sendPrivateMessage(session.getPlayer(), req.getTargetUid(), req.getText());
        } else if (content == PrivateChatReq.ContentCase.ICON) {
            session
                    .getServer()
                    .getChatSystem()
                    .sendPrivateMessage(session.getPlayer(), req.getTargetUid(), req.getIcon());
        } else {
            SceneHandshake.reply(session, new PacketPrivateChatRsp(Retcode.RET_FAIL_VALUE), header);
            return;
        }
        SceneHandshake.reply(session, new PacketPrivateChatRsp(0), header);
    }
}
