package emu.grasscutter.server.packet.recv;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.ReadPrivateChatReqOuterClass.ReadPrivateChatReq;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.game.SceneHandshake;

@Opcodes(PacketOpcodes.ReadPrivateChatReq)
public final class HandlerReadPrivateChatReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        ReadPrivateChatReq request = ReadPrivateChatReq.parseFrom(payload);
        session.getServer().getChatSystem()
                .markPrivateChatRead(session.getPlayer(), request.getTargetUid());
        SceneHandshake.reply(session, new BasePacket(PacketOpcodes.ReadPrivateChatRsp), header);
    }
}
