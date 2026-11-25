package emu.grasscutter.server.packet.recv;

import emu.grasscutter.game.world.Position;
import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.CreateVehicleReqOuterClass;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketCreateVehicleRsp;

@Opcodes(PacketOpcodes.CreateVehicleReq)
public class HandlerCreateVehicleReq extends PacketHandler {

    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        CreateVehicleReqOuterClass.CreateVehicleReq req =
                CreateVehicleReqOuterClass.CreateVehicleReq.parseFrom(payload);
        var gadget = emu.grasscutter.data.GameData.getGadgetDataMap().get(req.getVehicleId());
        var player = session.getPlayer();
        if (player.getScene() == null || gadget == null
                || gadget.getType() != emu.grasscutter.game.props.EntityType.Vehicle
                || !req.hasPos() || !req.hasRot()
                || !isFinite(req.getPos()) || !isFinite(req.getRot())) {
            sendResponse(session, header, new PacketCreateVehicleRsp(req.getVehicleId(), -1));
            return;
        }
        sendResponse(session, header,
                new PacketCreateVehicleRsp(
                        player,
                        req.getVehicleId(),
                        req.getScenePointId(),
                        new Position(req.getPos()),
                        new Position(req.getRot())));
    }

    private static boolean isFinite(emu.grasscutter.net.proto.VectorOuterClass.Vector value) {
        return Float.isFinite(value.getX()) && Float.isFinite(value.getY()) && Float.isFinite(value.getZ());
    }
}
