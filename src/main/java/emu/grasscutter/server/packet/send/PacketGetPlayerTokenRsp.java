package emu.grasscutter.server.packet.send;

import com.google.protobuf.ByteString;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.GetPlayerTokenRspOuterClass.GetPlayerTokenRsp;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.utils.Crypto;

public class PacketGetPlayerTokenRsp extends BasePacket {

    public PacketGetPlayerTokenRsp(GameSession session) {
        super(PacketOpcodes.GetPlayerTokenRsp, true);

        this.setUseDispatchKey(true);

        GetPlayerTokenRsp p =
                GetPlayerTokenRsp.newBuilder()
                        .setUid(session.getPlayer().getUid())
                        .setAccountUid(session.getAccount().getId())
                        .setToken(session.getAccount().getToken())
                        .setAccountType(1)
                        .setIsProficientPlayer(
                                session.getPlayer().getAvatars().getAvatarCount() > 0) // Not sure where this goes
                        .setSecretKeySeed(Crypto.ENCRYPT_SEED)
                        .setSecurityCmdBuffer(ByteString.copyFrom(Crypto.ENCRYPT_SEED_BUFFER))
                        .setChannelId(1)
                        .build();

        this.setData(p.toByteArray());
    }

    public PacketGetPlayerTokenRsp(GameSession session, int retcode, String msg, int blackEndTime) {
        super(PacketOpcodes.GetPlayerTokenRsp, true);

        this.setUseDispatchKey(true);

        GetPlayerTokenRsp p =
                GetPlayerTokenRsp.newBuilder()
                        .setUid(session.getPlayer().getUid())
                        .setIsProficientPlayer(session.getPlayer().getAvatars().getAvatarCount() > 0)
                        .setRetcode(retcode)
                        .setMsg(msg)
                        .setBlackUidEndTime(blackEndTime)
                        .build();

        this.setData(p.toByteArray());
    }

    public PacketGetPlayerTokenRsp(
            GameSession session, String encryptedSeed, String encryptedSeedSign) {
        super(PacketOpcodes.GetPlayerTokenRsp, true);

        this.setUseDispatchKey(true);

        GetPlayerTokenRsp p =
                GetPlayerTokenRsp.newBuilder()
                        .setUid(session.getPlayer().getUid())
                        .setAccountUid(session.getAccount().getId())
                        .setToken(session.getAccount().getToken())
                        .setAccountType(1)
                        .setIsProficientPlayer(
                                session.getPlayer().getAvatars().getAvatarCount() > 0) // Not sure where this goes
                        .setSecretKeySeed(Crypto.ENCRYPT_SEED)
                        .setSecurityCmdBuffer(ByteString.copyFrom(Crypto.ENCRYPT_SEED_BUFFER))
                        .setChannelId(1)
                        .setServerRandKey(encryptedSeed)
                        .setSign(encryptedSeedSign)
                        .build();

        this.setData(p.toByteArray());
    }
}
