package emu.grasscutter.server.packet.send;

import emu.grasscutter.net.packet.BasePacket;
import emu.grasscutter.net.packet.PacketOpcodes;
import emu.grasscutter.net.proto.BuyGoodsRspOuterClass;
import emu.grasscutter.net.proto.ShopGoodsOuterClass;

public class PacketBuyGoodsRsp extends BasePacket {
    public PacketBuyGoodsRsp(int shopType, int buyCount, ShopGoodsOuterClass.ShopGoods goods) {
        super(PacketOpcodes.BuyGoodsRsp);

        BuyGoodsRspOuterClass.BuyGoodsRsp buyGoodsRsp =
                BuyGoodsRspOuterClass.BuyGoodsRsp.newBuilder()
                        .setShopType(shopType)
                        .setBuyCount(buyCount)
                        .setGoods(goods)
                        .addGoodsList(goods)
                        .build();

        this.setData(buyGoodsRsp);
    }

    public PacketBuyGoodsRsp(int shopType, int buyCount, emu.grasscutter.net.proto.RetcodeOuterClass.Retcode error) {
        super(PacketOpcodes.BuyGoodsRsp);
        this.setData(BuyGoodsRspOuterClass.BuyGoodsRsp.newBuilder()
                .setShopType(shopType).setBuyCount(buyCount).setRetcode(error.getNumber()));
    }
}
