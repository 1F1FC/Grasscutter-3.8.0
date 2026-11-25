package emu.grasscutter.server.packet.recv;

import emu.grasscutter.game.player.WidgetSlots;
import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.SetWidgetSlotReqOuterClass.SetWidgetSlotReq;
import emu.grasscutter.net.proto.WidgetSlotChangeNotifyOuterClass.WidgetSlotChangeNotify;
import emu.grasscutter.net.proto.WidgetSlotOpOuterClass.WidgetSlotOp;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketSetWidgetSlotRsp;
import emu.grasscutter.server.packet.send.PacketWidgetSlotChangeNotify;

@Opcodes(PacketOpcodes.SetWidgetSlotReq)
public class HandlerSetWidgetSlotReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        var request = SetWidgetSlotReq.parseFrom(payload);
        var player = session.getPlayer();
        synchronized (player) {
            var before = WidgetSlots.all(player);
            int retcode = WidgetSlots.apply(player, request);
            if (retcode == 0) {
                for (var tag : request.getTagListList().stream().distinct().toList()) {
                    var old = before.get(tag.getNumber());
                    var slot = WidgetSlots.get(player, tag);
                    if (old.getMaterialId() != 0 && old.getMaterialId() != slot.getMaterialId()) {
                        session.send(new PacketWidgetSlotChangeNotify(WidgetSlotChangeNotify.newBuilder()
                                .setOp(WidgetSlotOp.WIDGET_SLOT_OP_DETACH)
                                .setSlot(old.toBuilder().setIsActive(false)).build()));
                    }
                    session.send(new PacketWidgetSlotChangeNotify(WidgetSlotChangeNotify.newBuilder()
                            .setOp(request.getOp()).setSlot(slot).build()));
                }
            }
            sendResponse(session, header, new PacketSetWidgetSlotRsp(request, retcode));
        }
    }
}
