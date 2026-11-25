package emu.grasscutter.server.packet.recv;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.AbilityInvocationsNotifyOuterClass.AbilityInvocationsNotify;
import emu.grasscutter.net.proto.AbilityInvokeEntryOuterClass.AbilityInvokeEntry;
import emu.grasscutter.server.game.GameSession;

@Opcodes(PacketOpcodes.AbilityInvocationsNotify)
public class HandlerAbilityInvocationsNotify extends PacketHandler {

    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        AbilityInvocationsNotify notif = AbilityInvocationsNotify.parseFrom(payload);

        Player player = session.getPlayer();
        for (AbilityInvokeEntry entry : notif.getInvokesList()) {
            var active = player.getTeamManager().getCurrentAvatarEntity();
            if (active != null && entry.getEntityId() == active.getId()
                    && entry.getArgumentTypeValue() == 103) {
                // Only the native stamina mixin is migrated here. Other inner
                // ability payloads must not reach legacy modifier/action codecs.
                boolean isSwim = false;
                // The native mixin consists solely of the is_swim boolean;
                // inspect its value without interpreting a legacy field tag.
                var fields = com.google.protobuf.UnknownFieldSet.parseFrom(entry.getAbilityData()).asMap();
                for (var field : fields.values()) {
                    if (!field.getLengthDelimitedList().isEmpty() || !field.getFixed32List().isEmpty()
                            || !field.getFixed64List().isEmpty() || !field.getGroupList().isEmpty()) {
                        throw new com.google.protobuf.InvalidProtocolBufferException("Invalid stamina mixin payload");
                    }
                    for (long value : field.getVarintList()) isSwim |= value != 0;
                }
                player.getStaminaManager().handleMixinCostStamina(isSwim);
            }
            player.getAbilityInvokeHandler().addEntry(entry.getForwardType(), entry);
        }
    }
}
