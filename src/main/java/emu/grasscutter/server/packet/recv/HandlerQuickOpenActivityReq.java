package emu.grasscutter.server.packet.recv;

import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.QuickOpenActivityReqOuterClass.QuickOpenActivityReq;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketActivityInfoNotify;
import emu.grasscutter.server.packet.send.PacketQuickOpenActivityRsp;

@Opcodes(PacketOpcodes.QuickOpenActivityReq)
public class HandlerQuickOpenActivityReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        var request = QuickOpenActivityReq.parseFrom(payload);
        var manager = session.getPlayer().getActivityManager();
        int result = manager.quickOpen(request.getActivityId());
        if (result == 0) {
            var info = manager.getNativeInfoProtoByActivityId(request.getActivityId());
            if (info != null) session.send(new PacketActivityInfoNotify(info));
        }
        sendResponse(session, header, new PacketQuickOpenActivityRsp(request.getActivityId(), result));
    }
}
