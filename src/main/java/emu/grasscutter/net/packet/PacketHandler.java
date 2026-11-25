package emu.grasscutter.net.packet;

import emu.grasscutter.server.game.GameSession;

public abstract class PacketHandler {
    protected static final byte[] EMPTY_BYTE_ARRAY = new byte[0];

    /** Reply to this RPC, retaining the sequence on which the client is waiting. */
    protected final void sendResponse(GameSession session, byte[] header, BasePacket response)
            throws com.google.protobuf.InvalidProtocolBufferException {
        int sequence = emu.grasscutter.net.proto.PacketHeadOuterClass.PacketHead
                .parseFrom(header).getClientSequenceId();
        session.send(response.buildHeader(sequence));
    }

    public abstract void handle(GameSession session, byte[] header, byte[] payload) throws Exception;
}
