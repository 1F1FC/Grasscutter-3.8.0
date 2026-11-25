package emu.grasscutter.server.packet.recv;

import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.game.SceneHandshake;
import emu.grasscutter.server.packet.send.PacketGetPlayerFriendListRsp;

@Opcodes(PacketOpcodes.GetPlayerFriendListReq)
public class HandlerGetPlayerFriendListReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        // session.send(new PacketGetPlayerAskFriendListRsp(session.getPlayer()));
        SceneHandshake.reply(session, new PacketGetPlayerFriendListRsp(session.getPlayer()), header);
    }
}
