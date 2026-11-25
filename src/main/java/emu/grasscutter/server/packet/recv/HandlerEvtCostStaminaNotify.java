package emu.grasscutter.server.packet.recv;

import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.EvtCostStaminaNotifyOuterClass.EvtCostStaminaNotify;
import emu.grasscutter.server.game.GameSession;

@Opcodes(PacketOpcodes.EvtCostStaminaNotify)
public final class HandlerEvtCostStaminaNotify extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        var request = EvtCostStaminaNotify.parseFrom(payload);
        session.getPlayer().getStaminaManager().handleCostStaminaNotify(
                session, request.getSkillId(), request.getCostStamina());
    }
}
