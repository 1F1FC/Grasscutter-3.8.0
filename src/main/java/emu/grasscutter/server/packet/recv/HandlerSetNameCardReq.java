package emu.grasscutter.server.packet.recv;

import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.SetNameCardReqOuterClass.SetNameCardReq;
import emu.grasscutter.server.game.GameSession;

@Opcodes(PacketOpcodes.SetNameCardReq)
public class HandlerSetNameCardReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        SetNameCardReq req = SetNameCardReq.parseFrom(payload);

        var player = session.getPlayer();
        int retcode = player.getNameCardList().contains(req.getNameCardId()) ? 0 : 7014;
        if (retcode == 0) {
            player.setNameCardId(req.getNameCardId());
            player.save();
        }
        sendResponse(session, header, new emu.grasscutter.server.packet.send.PacketSetNameCardRsp(
                player.getNameCardId(), retcode));
    }
}
