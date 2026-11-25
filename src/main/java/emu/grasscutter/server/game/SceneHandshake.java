package emu.grasscutter.server.game;

import emu.grasscutter.Grasscutter;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.proto.PacketHeadOuterClass.PacketHead;

/** Validates scene generation tokens and preserves request/response sequence IDs. */
public final class SceneHandshake {
    private SceneHandshake() {}

    public static boolean hasCurrentToken(GameSession session, int token) {
        var player = session.getPlayer();
        if (player == null || token == 0 || token != player.getEnterSceneToken()) {
            Grasscutter.getLogger().warn("[Scene] Ignored a request for an inactive scene generation");
            return false;
        }
        return true;
    }

    public static void reply(GameSession session, BasePacket response, byte[] header)
            throws com.google.protobuf.InvalidProtocolBufferException {
        var request = PacketHead.parseFrom(header);
        response.setHeader(null);
        response.buildHeader(request.getClientSequenceId());
        session.send(response);
    }
}
