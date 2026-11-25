package emu.grasscutter.server.packet.recv;

import emu.grasscutter.data.GameData;
import emu.grasscutter.data.binout.ScenePointEntry;
import emu.grasscutter.game.world.Position;
import emu.grasscutter.game.world.data.TeleportProperties;
import emu.grasscutter.net.proto.EnterTypeOuterClass.EnterType;
import emu.grasscutter.game.props.EnterReason;
import emu.grasscutter.server.event.player.PlayerTeleportEvent.TeleportType;
import emu.grasscutter.net.packet.Opcodes;
import emu.grasscutter.net.packet.PacketHandler;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.PersonalSceneJumpReqOuterClass.PersonalSceneJumpReq;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketPersonalSceneJumpRsp;

@Opcodes(PacketOpcodes.PersonalSceneJumpReq)
public class HandlerPersonalSceneJumpReq extends PacketHandler {

    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        PersonalSceneJumpReq req = PersonalSceneJumpReq.parseFrom(payload);
        var player = session.getPlayer();

        // get the scene point
        ScenePointEntry scenePointEntry =
                GameData.getScenePointEntryById(player.getSceneId(), req.getPointId());

        if (scenePointEntry != null && player.getWorld() != null) {
            var point = scenePointEntry.getPointData();
            int sceneId = point.getTranSceneId();
            Position pos = point.getTranPos();
            Position rot = point.getTranRot();
            if (sceneId > 0 && GameData.getSceneDataMap().containsKey(sceneId)
                    && isFinite(pos) && (rot == null || isFinite(rot))) {
                var properties = TeleportProperties.builder()
                        .sceneId(sceneId)
                        .teleportType(TeleportType.INTERNAL)
                        .enterReason(EnterReason.TransPoint)
                        .enterType(player.getSceneId() == sceneId
                                ? EnterType.ENTER_TYPE_GOTO : EnterType.ENTER_TYPE_JUMP)
                        .teleportTo(pos.clone())
                        .teleportRot(rot == null ? null : rot.clone())
                        .build();
                if (player.getWorld().transferPlayerToScene(player, properties)) {
                    sendResponse(session, header, new PacketPersonalSceneJumpRsp(sceneId, pos));
                    return;
                }
            }
        }
        sendResponse(session, header, new PacketPersonalSceneJumpRsp(-1));
    }

    private static boolean isFinite(Position position) {
        return position != null && Float.isFinite(position.getX())
                && Float.isFinite(position.getY()) && Float.isFinite(position.getZ());
    }
}
