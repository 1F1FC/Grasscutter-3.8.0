package emu.grasscutter.server.packet.recv;

import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.SetPlayerSignatureReqOuterClass.SetPlayerSignatureReq;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketSetPlayerSignatureRsp;

@Opcodes(PacketOpcodes.SetPlayerSignatureReq)
public class HandlerSetPlayerSignatureReq extends PacketHandler {

    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        // Auto template
        SetPlayerSignatureReq req = SetPlayerSignatureReq.parseFrom(payload);

        // An empty signature is a valid request to clear the existing text.
        session.getPlayer().setSignature(req.getSignature());
        session.getPlayer().save();
        sendResponse(session, header, new PacketSetPlayerSignatureRsp(session.getPlayer()));
    }
}
