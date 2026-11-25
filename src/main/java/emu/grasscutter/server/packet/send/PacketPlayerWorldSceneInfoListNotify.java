package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.PlayerWorldSceneInfoListNotifyOuterClass.PlayerWorldSceneInfoListNotify;
import emu.grasscutter.net.proto.PlayerWorldSceneInfoOuterClass.PlayerWorldSceneInfo;
import emu.grasscutter.data.GameData;

public class PacketPlayerWorldSceneInfoListNotify extends BasePacket {

    public PacketPlayerWorldSceneInfoListNotify() {
        super(PacketOpcodes.PlayerWorldSceneInfoListNotify); // Rename opcode later

        PlayerWorldSceneInfoListNotify.Builder proto =
                PlayerWorldSceneInfoListNotify.newBuilder()
                        .addInfoList(PlayerWorldSceneInfo.newBuilder().setSceneId(1).setIsLocked(false).build())
                        .addInfoList(
                                PlayerWorldSceneInfo.newBuilder()
                                        .setSceneId(3)
                                        .setIsLocked(false)
                                        .addSceneTagIdList(102) // Jade chamber
                                        .addSceneTagIdList(113)
                                        .addSceneTagIdList(117)

                                        // Vanarana (Sumeru tree)
                                        .addSceneTagIdList(1093) // Vana_real
                                        // .addSceneTagIdList(1094) // Vana_dream
                                        // .addSceneTagIdList(1095) // Vana_first
                                        // .addSceneTagIdList(1096) // Vana_festival

                                        // 3.1 event
                                        .addSceneTagIdList(152)
                                        .addSceneTagIdList(153)

                                        // Pyramid
                                        .addSceneTagIdList(1164) // Arena (XMSM_CWLTop)
                                        .addSceneTagIdList(1166) // Pyramid (CWL_Trans_02)

                                        // Brute force
                                        // .addAllSceneTagIdList(IntStream.range(1150, 1250).boxed().toList())
                                        .build())
                        .addInfoList(
                                PlayerWorldSceneInfo.newBuilder()
                                        .setSceneId(4)
                                        .setIsLocked(false)
                                        .addSceneTagIdList(106)
                                        .addSceneTagIdList(109)
                                        .addSceneTagIdList(117)
                                        .build())
                        .addInfoList(scene(5)) // Enkanomiya
                        .addInfoList(PlayerWorldSceneInfo.newBuilder().setSceneId(6).setIsLocked(false).build())
                        .addInfoList(scene(7)) // Three Realms Gateway Offering
                        .addInfoList(scene(9)) // Golden Apple Archipelago (2.8)
                        .addInfoList(scene(10)); // Veluriyam Mirage (3.8)

        this.setData(proto);
    }

    private static PlayerWorldSceneInfo scene(int id) {
        // Use the resource's initial world state. Sending every possible tag also
        // enables mutually exclusive before/after scenery variants.
        return PlayerWorldSceneInfo.newBuilder().setSceneId(id).setIsLocked(false)
                .addAllSceneTagIdList(GameData.getSceneTagDataMap().values().stream()
                        .filter(tag -> tag.getSceneId() == id && tag.isDefaultValid())
                        .map(tag -> tag.getId()).sorted().toList())
                .build();
    }
}
