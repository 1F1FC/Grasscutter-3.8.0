package emu.grasscutter.server.packet.recv;

import emu.grasscutter.data.GameData;
import emu.grasscutter.data.common.ItemParamData;
import emu.grasscutter.game.inventory.*;
import emu.grasscutter.game.props.ActionReason;
import emu.grasscutter.game.shop.ShopSystem;
import emu.grasscutter.net.packet.*;
import emu.grasscutter.net.proto.BuyGoodsReqOuterClass.BuyGoodsReq;
import emu.grasscutter.net.proto.RetcodeOuterClass.Retcode;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketBuyGoodsRsp;
import emu.grasscutter.utils.Utils;
import java.util.*;

@Opcodes(PacketOpcodes.BuyGoodsReq)
public class HandlerBuyGoodsReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        var request = BuyGoodsReq.parseFrom(payload);
        var response = purchase(session, request);
        sendResponse(session, header, response);
    }

    // Serialize purchases using a dedicated monitor; do not hold the inventory
    // monitor while invoking use-on-gain actions in InventorySystem.
    private synchronized PacketBuyGoodsRsp purchase(GameSession session, BuyGoodsReq request) {
        int shopType = request.getShopType(), quantity = request.getBuyCount();
        var player = session.getPlayer();
        var inventory = player.getInventory();
        var catalogue = session.getServer().getShopSystem().getShopData().get(shopType);
        if (quantity <= 0) return error(request, Retcode.RET_GOODS_BUY_NUM_ERROR);
        if (catalogue == null || !request.hasGoods()) return error(request, Retcode.RET_GOODS_NOT_EXIST);
        var goods = catalogue.stream().filter(g -> g.getGoodsId() == request.getGoods().getGoodsId())
                .findFirst().orElse(null);
        if (goods == null) return error(request, Retcode.RET_GOODS_NOT_EXIST);
        int now = Utils.getCurrentSeconds();
        if ((goods.getBeginTime() > 0 && now < goods.getBeginTime())
                || (goods.getEndTime() > 0 && now >= goods.getEndTime())) {
            return error(request, Retcode.RET_GOODS_NOT_IN_TIME);
        }
        if (player.getLevel() < goods.getMinLevel()
                || (goods.getMaxLevel() > 0 && player.getLevel() > goods.getMaxLevel())) {
            return error(request, Retcode.RET_SHOP_NOT_OPEN);
        }
        if (goods.getPreGoodsIdList() != null && goods.getPreGoodsIdList().stream().anyMatch(id -> {
            var previous = player.getGoodsLimit(id);
            return previous == null || previous.getHasBought() <= 0;
        })) return error(request, Retcode.RET_SHOP_NOT_OPEN);

        var limit = player.getGoodsLimit(goods.getGoodsId());
        boolean expired = limit != null && limit.getNextRefreshTime() > 0 && now >= limit.getNextRefreshTime();
        int bought = limit == null || expired ? 0 : limit.getHasBoughtInPeriod();
        if ((goods.getBuyLimit() > 0 && (long)bought + quantity > goods.getBuyLimit())
                || (limit != null && (long)limit.getHasBought() + quantity > Integer.MAX_VALUE)) {
            return error(request, Retcode.RET_GOODS_BUY_NUM_NOT_ENOUGH);
        }
        var item = goods.getGoodsItem();
        var definition = item == null ? null : GameData.getItemDataMap().get(item.getId());
        long itemCount = item == null ? 0 : (long)item.getCount() * quantity;
        if (definition == null || itemCount <= 0 || itemCount > Integer.MAX_VALUE) {
            return error(request, Retcode.RET_GOODS_BUY_NUM_ERROR);
        }
        if (!equipmentItem(definition) && definition.getItemType() != ItemType.ITEM_VIRTUAL
                && itemCount > definition.getStackLimit()) {
            return error(request, Retcode.RET_ITEM_EXCEED_LIMIT);
        }
        var tab = inventory.getInventoryTab(definition.getItemType());
        boolean equipment = definition.getItemType() == ItemType.ITEM_WEAPON
                || definition.getItemType() == ItemType.ITEM_RELIQUARY;
        if (!definition.isUseOnGain() && definition.getItemType() != ItemType.ITEM_VIRTUAL) {
            if (tab == null || (equipment ? tab.getSize() + itemCount > tab.getMaxCapacity()
                    : tab.getItemById(item.getId()) == null && tab.getSize() >= tab.getMaxCapacity())) {
                return error(request, Retcode.RET_ITEM_EXCEED_LIMIT);
            }
            var existing = tab.getItemById(item.getId());
            if (!equipment && existing != null
                    && (long)existing.getCount() + itemCount > definition.getStackLimit()) {
                return error(request, Retcode.RET_ITEM_EXCEED_LIMIT);
            }
        }
        // Ignore client-supplied price/item/count fields and aggregate duplicate costs before payment.
        var costs = new LinkedHashMap<Integer,Long>();
        if (goods.getCostItemList() != null) {
            for (var cost : goods.getCostItemList()) {
                if (cost.getId() <= 0 || cost.getCount() < 0) return error(request, Retcode.RET_SVR_ERROR);
                costs.merge(cost.getId(), (long)cost.getCount(), Long::sum);
            }
        }
        if (goods.getScoin() < 0 || goods.getHcoin() < 0 || goods.getMcoin() < 0) {
            return error(request, Retcode.RET_SVR_ERROR);
        }
        costs.merge(202, (long)goods.getScoin(), Long::sum);
        costs.merge(201, (long)goods.getHcoin(), Long::sum);
        costs.merge(203, (long)goods.getMcoin(), Long::sum);
        var payment = new ArrayList<ItemParamData>();
        for (var cost : costs.entrySet()) {
            long amount = cost.getValue() * quantity;
            if (amount < 0 || amount > Integer.MAX_VALUE) return error(request, Retcode.RET_GOODS_BUY_NUM_ERROR);
            if (amount > 0) payment.add(new ItemParamData(cost.getKey(), (int)amount));
        }
        if (!inventory.payItems(payment, 1)) return error(request, Retcode.RET_GOODS_MATERIAL_NOT_ENOUGH);
        boolean granted;
        if (definition.isUseOnGain()) {
            var params = new emu.grasscutter.game.props.ItemUseAction.UseItemParams(player, definition.getUseTarget());
            params.usedItemId = definition.getId();
            params.count = (int)itemCount;
            granted = session.getServer().getInventorySystem().useItemDirect(definition, params);
        } else if (equipment) {
            granted = true;
            for (int i = 0; i < itemCount; i++) {
                granted &= inventory.addItem(new GameItem(definition, 1), ActionReason.Shop, true);
            }
        } else {
            granted = inventory.addItem(new GameItem(definition, (int)itemCount), ActionReason.Shop, true);
        }
        if (!granted) {
            for (var cost : payment) inventory.addItem(cost);
            return error(request, Retcode.RET_SVR_ERROR);
        }
        // Update purchase limits only after successful validation, payment and grant.
        if (expired) limit.setHasBoughtInPeriod(0);
        int nextRefresh = ShopSystem.getShopNextRefreshTime(goods);
        player.addShopLimit(goods.getGoodsId(), quantity, nextRefresh);
        var updated = player.getGoodsLimit(goods.getGoodsId());
        return new PacketBuyGoodsRsp(shopType, quantity, goods.toProto(updated.getHasBoughtInPeriod(), nextRefresh));
    }

    private PacketBuyGoodsRsp error(BuyGoodsReq request, Retcode code) {
        return new PacketBuyGoodsRsp(request.getShopType(), request.getBuyCount(), code);
    }

    private boolean equipmentItem(emu.grasscutter.data.excels.ItemData data) {
        return data.getItemType() == ItemType.ITEM_WEAPON || data.getItemType() == ItemType.ITEM_RELIQUARY;
    }
}
