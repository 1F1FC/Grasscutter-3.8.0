package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.entity.EntityVehicle;
import emu.grasscutter.game.player.Player;
import emu.grasscutter.game.quest.enums.QuestContent;
import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.CurVehicleInfoOuterClass.CurVehicleInfo;
import emu.grasscutter.net.proto.VehicleInteractRspOuterClass.VehicleInteractRsp;
import emu.grasscutter.net.proto.VehicleInteractTypeOuterClass.VehicleInteractType;
import emu.grasscutter.net.proto.VehicleMemberOuterClass.VehicleMember;

public class PacketVehicleInteractRsp extends BasePacket {
    public PacketVehicleInteractRsp(int entityId, VehicleInteractType type, int retcode) {
        super(PacketOpcodes.VehicleInteractRsp);
        setData(VehicleInteractRsp.newBuilder().setEntityId(entityId).setRetcode(retcode)
                .setInteractTypeValue(type == VehicleInteractType.UNRECOGNIZED ? 0 : type.getNumber()));
    }

    public PacketVehicleInteractRsp(Player player, int entityId, VehicleInteractType type) {
        this(player, entityId, type, 0);
    }

    public PacketVehicleInteractRsp(Player player, int entityId, VehicleInteractType type, int seat) {
        super(PacketOpcodes.VehicleInteractRsp);
        var vehicle = (EntityVehicle) player.getScene().getEntityById(entityId);
        var member = vehicle.getVehicleMembers().stream().filter(m -> m.getUid() == player.getUid())
                .findFirst().orElseGet(() -> VehicleMember.newBuilder().setUid(player.getUid())
                        .setAvatarGuid(player.getTeamManager().getCurrentCharacterGuid()).setPos(seat).build());
        boolean wasAboard = vehicle.getVehicleMembers().stream().anyMatch(m -> m.getUid() == player.getUid());
        synchronizeMember(vehicle, member, type);
        synchronizeAvatar(player, vehicle, member, type);
        if (!wasAboard && type == VehicleInteractType.VEHICLE_INTERACT_TYPE_IN) {
            player.getQuestManager().queueEvent(QuestContent.QUEST_CONTENT_ENTER_VEHICLE, vehicle.getGadgetId());
        }
        setData(build(vehicle, member, type));
    }

    public PacketVehicleInteractRsp(EntityVehicle vehicle, VehicleMember member, VehicleInteractType type) {
        super(PacketOpcodes.VehicleInteractRsp);
        synchronizeMember(vehicle, member, type);
        for (var player : vehicle.getScene().getPlayers()) {
            if (player.getUid() == member.getUid()) {
                synchronizeAvatar(player, vehicle, member, type);
                player.getStaminaManager().handleVehicleInteractReq(player.getSession(), vehicle.getId(), type);
            }
        }
        setData(build(vehicle, member, type));
    }

    private static VehicleInteractRsp build(EntityVehicle vehicle, VehicleMember member, VehicleInteractType type) {
        return VehicleInteractRsp.newBuilder().setEntityId(vehicle.getId()).setGadgetId(vehicle.getGadgetId())
                // Field 5 is the client vehicle mode, not an unused counter: Skiff=2 selects the boat skill bar.
                .setIDLLLBLACAE(vehicle.getVehicleType()).setMember(member).setInteractType(type).build();
    }

    private static void synchronizeMember(EntityVehicle vehicle, VehicleMember member, VehicleInteractType type) {
        vehicle.getVehicleMembers().removeIf(m -> m.getUid() == member.getUid());
        if (type == VehicleInteractType.VEHICLE_INTERACT_TYPE_IN) vehicle.getVehicleMembers().add(member);
    }

    private static void synchronizeAvatar(Player player, EntityVehicle vehicle, VehicleMember member, VehicleInteractType type) {
        for (var avatar : player.getTeamManager().getActiveTeam()) {
            if (avatar.getAvatar().getGuid() != member.getAvatarGuid()) continue;
            if (type == VehicleInteractType.VEHICLE_INTERACT_TYPE_IN) {
                avatar.setCurVehicleInfo(CurVehicleInfo.newBuilder().setEntityId(vehicle.getId())
                        .setGadgetId(vehicle.getGadgetId()).setPos(member.getPos())
                        .setIDLLLBLACAE(vehicle.getVehicleType()).build());
            } else if (avatar.getCurVehicleInfo() != null
                    && avatar.getCurVehicleInfo().getEntityId() == vehicle.getId()) {
                avatar.setCurVehicleInfo(null);
            }
        }
    }
}
