package emu.grasscutter.game.player;

import emu.grasscutter.game.inventory.ItemType;
import emu.grasscutter.game.inventory.MaterialType;
import emu.grasscutter.net.proto.RetcodeOuterClass.Retcode;
import emu.grasscutter.net.proto.SetWidgetSlotReqOuterClass.SetWidgetSlotReq;
import emu.grasscutter.net.proto.WidgetSlotDataOuterClass.WidgetSlotData;
import emu.grasscutter.net.proto.WidgetSlotOpOuterClass.WidgetSlotOp;
import emu.grasscutter.net.proto.WidgetSlotTagOuterClass.WidgetSlotTag;
import java.util.List;

/** Quick-use widgets and attached companions occupy distinct persisted slots. */
public final class WidgetSlots {
    private WidgetSlots() {}

    public static WidgetSlotData get(Player player, WidgetSlotTag tag) {
        int material = tag == WidgetSlotTag.WIDGET_SLOT_TAG_ATTACH_AVATAR
                ? player.getWidgetAttachAvatarId() : player.getWidgetId();
        return WidgetSlotData.newBuilder().setTag(tag).setMaterialId(material)
                .setIsActive(material != 0).build();
    }

    public static List<WidgetSlotData> all(Player player) {
        return List.of(get(player, WidgetSlotTag.WIDGET_SLOT_TAG_QUICK_USE),
                get(player, WidgetSlotTag.WIDGET_SLOT_TAG_ATTACH_AVATAR));
    }

    public static int apply(Player player, SetWidgetSlotReq request) {
        if (request.getTagListCount() == 0
                || request.getTagListValueList().stream().anyMatch(tag -> tag < 0 || tag > 1)
                || request.getOp() == WidgetSlotOp.UNRECOGNIZED) {
            return Retcode.RET_INVALID_WIDGET_MATERIAL_ID_VALUE;
        }
        boolean attach = request.getOp() == WidgetSlotOp.WIDGET_SLOT_OP_ATTACH;
        if (attach) {
            var item = player.getInventory().getInventoryTab(ItemType.ITEM_MATERIAL)
                    .getItemById(request.getMaterialId());
            if (item == null || item.getCount() <= 0) return Retcode.RET_ITEM_NOT_EXIST_VALUE;
            if (item.getItemData() == null
                    || item.getItemData().getMaterialType() != MaterialType.MATERIAL_WIDGET) {
                return Retcode.RET_INVALID_WIDGET_MATERIAL_ID_VALUE;
            }
        }
        synchronized (player) {
            int quickUse = player.getWidgetId();
            int attachAvatar = player.getWidgetAttachAvatarId();
            for (var tag : request.getTagListList()) {
                int old = tag == WidgetSlotTag.WIDGET_SLOT_TAG_ATTACH_AVATAR ? attachAvatar : quickUse;
                if (!attach && request.getMaterialId() != 0 && old != 0
                        && old != request.getMaterialId()) return Retcode.RET_INVALID_WIDGET_MATERIAL_ID_VALUE;
            }
            for (var tag : request.getTagListList()) {
                int material = attach ? request.getMaterialId() : 0;
                if (tag == WidgetSlotTag.WIDGET_SLOT_TAG_ATTACH_AVATAR) attachAvatar = material;
                else quickUse = material;
            }
            player.setWidgetSlots(quickUse, attachAvatar);
        }
        return 0;
    }
}
