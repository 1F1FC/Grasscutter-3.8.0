package emu.grasscutter.server.packet.recv;

import emu.grasscutter.game.entity.EntityVehicle;
import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.VehicleInteractReqOuterClass.VehicleInteractReq;
import emu.grasscutter.net.proto.VehicleInteractTypeOuterClass.VehicleInteractType;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketVehicleInteractRsp;

@Opcodes(PacketOpcodes.VehicleInteractReq)
public class HandlerVehicleInteractReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        var request = VehicleInteractReq.parseFrom(payload);
        var player = session.getPlayer();
        var entity = player.getScene() == null ? null : player.getScene().getEntityById(request.getEntityId());
        var type = request.getInteractType();
        if (!(entity instanceof EntityVehicle vehicle) || vehicle.getVehicleType() == 0
                || player.getTeamManager().getCurrentAvatarEntity() == null
                || (type != VehicleInteractType.VEHICLE_INTERACT_TYPE_IN
                    && type != VehicleInteractType.VEHICLE_INTERACT_TYPE_OUT)) {
            sendResponse(session, header, new PacketVehicleInteractRsp(request.getEntityId(), type, -1));
            return;
        }
        synchronized (vehicle) {
            var member = vehicle.getVehicleMembers().stream().filter(m -> m.getUid() == player.getUid()).findFirst();
            var current = player.getTeamManager().getCurrentAvatarEntity().getCurVehicleInfo();
            boolean invalid = type == VehicleInteractType.VEHICLE_INTERACT_TYPE_IN
                    ? request.getPos() < 0 || request.getPos() >= vehicle.getMaxSeatCount()
                        || vehicle.getVehicleMembers().stream().anyMatch(m -> m.getUid() != player.getUid() && m.getPos() == request.getPos())
                        || (current != null && current.getEntityId() != vehicle.getId()
                            && player.getScene().getEntityById(current.getEntityId()) instanceof EntityVehicle)
                    : member.isEmpty();
            if (invalid) {
                sendResponse(session, header, new PacketVehicleInteractRsp(request.getEntityId(), type, -1));
                return;
            }
            player.getStaminaManager().handleVehicleInteractReq(session, vehicle.getId(), type);
            sendResponse(session, header, new PacketVehicleInteractRsp(player, vehicle.getId(), type, request.getPos()));
        }
    }
}
