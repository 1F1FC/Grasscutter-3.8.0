package emu.grasscutter.net.packet;

import emu.grasscutter.Grasscutter;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Prevents legacy packet IDs from being interpreted as unrelated 3.8 messages. */
public final class Protocol38 {
    private static final Set<Integer> OUTGOING =
            Set.of(
                    PacketOpcodes.ServerBuffChangeNotify,
                    PacketOpcodes.AbilityInvocationsNotify,
                    PacketOpcodes.BuyGoodsRsp,
                    PacketOpcodes.AvatarAddNotify,
                    PacketOpcodes.DoGachaRsp,
                    PacketOpcodes.CombatInvocationsNotify,
                    PacketOpcodes.StoreItemChangeNotify,
                    PacketOpcodes.StoreItemDelNotify,
                    PacketOpcodes.PlayerPropNotify,
                    PacketOpcodes.PersonalSceneJumpRsp,
                    PacketOpcodes.AllWidgetDataNotify,
                    PacketOpcodes.WidgetSlotChangeNotify,
                    PacketOpcodes.GetWidgetSlotRsp,
                    PacketOpcodes.SetWidgetSlotRsp,
                    PacketOpcodes.QuickOpenActivityRsp,
                    PacketOpcodes.QuestGlobalVarNotify,
                    PacketOpcodes.FinishedParentQuestUpdateNotify,
                    PacketOpcodes.FinishedParentQuestNotify,
                    PacketOpcodes.QuestListUpdateNotify,
                    PacketOpcodes.QuestListNotify,
                    PacketOpcodes.AvatarEquipChangeNotify,
                    PacketOpcodes.TakeoffEquipRsp,
                    PacketOpcodes.WearEquipRsp,
                    PacketOpcodes.VehicleInteractRsp,
                    PacketOpcodes.CreateVehicleRsp,
                    PacketOpcodes.MarkMapRsp,
                    PacketOpcodes.PlayerWorldSceneInfoListNotify,
                    PacketOpcodes.SetPlayerNameRsp,
                    PacketOpcodes.SetPlayerSignatureRsp,
                    PacketOpcodes.SetPlayerBirthdayRsp,
                    PacketOpcodes.SetPlayerHeadImageRsp,
                    PacketOpcodes.SetNameCardRsp,
                    PacketOpcodes.UpdatePlayerShowAvatarListRsp,
                    PacketOpcodes.AvatarWearFlycloakRsp,
                    PacketOpcodes.AvatarFlycloakChangeNotify,
                    PacketOpcodes.AvatarGainFlycloakNotify,
                    PacketOpcodes.NpcTalkRsp,
                    PacketOpcodes.GetAllUnlockNameCardRsp,
                    PacketOpcodes.GetPlayerTokenRsp,
                    PacketOpcodes.PlayerLoginRsp,
                    PacketOpcodes.PingRsp,
                    PacketOpcodes.DoSetPlayerBornDataNotify,
                    PacketOpcodes.SetPlayerBornDataRsp,
                    PacketOpcodes.PlayerDataNotify,
                    PacketOpcodes.PlayerStoreNotify,
                    PacketOpcodes.AvatarDataNotify,
                    PacketOpcodes.AvatarTeamUpdateNotify,
                    PacketOpcodes.SetUpAvatarTeamRsp,
                    PacketOpcodes.ChangeAvatarRsp,
                    PacketOpcodes.GetGachaInfoRsp,
                    PacketOpcodes.GetShopmallDataRsp,
                    PacketOpcodes.GetShopRsp,
                    PacketOpcodes.ActivityScheduleInfoNotify,
                    PacketOpcodes.GetActivityInfoRsp,
                    PacketOpcodes.ActivityInfoNotify,
                    PacketOpcodes.AvatarSkillDepotChangeNotify,
                    PacketOpcodes.AvatarFightPropNotify,
                    PacketOpcodes.AvatarFightPropUpdateNotify,
                    PacketOpcodes.AbilityChangeNotify,
                    PacketOpcodes.OpenStateUpdateNotify,
                    PacketOpcodes.OpenStateChangeNotify,
                    PacketOpcodes.SetOpenStateRsp,
                    PacketOpcodes.PullPrivateChatRsp,
                    PacketOpcodes.GetPlayerFriendListRsp,
                    PacketOpcodes.PullRecentChatRsp,
                    PacketOpcodes.GetPlayerSocialDetailRsp,
                    PacketOpcodes.GetPlayerAskFriendListRsp,
                    PacketOpcodes.PrivateChatRsp,
                    PacketOpcodes.PrivateChatNotify,
                    PacketOpcodes.ReadPrivateChatRsp,
                    PacketOpcodes.GetPlayerBlacklistRsp,
                    PacketOpcodes.GetScenePointRsp,
                    PacketOpcodes.GetSceneAreaRsp,
                    PacketOpcodes.SceneTransToPointRsp,
                    PacketOpcodes.ScenePointUnlockNotify,
                    PacketOpcodes.SceneAreaUnlockNotify,
                    PacketOpcodes.SceneEntityDisappearNotify,
                    PacketOpcodes.PlayerEnterSceneNotify,
                    PacketOpcodes.EnterScenePeerNotify,
                    PacketOpcodes.EnterSceneReadyRsp,
                    PacketOpcodes.SceneInitFinishRsp,
                    PacketOpcodes.EnterSceneDoneRsp,
                    PacketOpcodes.PostEnterSceneRsp,
                    PacketOpcodes.ServerTimeNotify,
                    PacketOpcodes.SceneTimeNotify,
                    PacketOpcodes.PlayerGameTimeNotify,
                    PacketOpcodes.WorldDataNotify,
                    PacketOpcodes.WorldPlayerInfoNotify,
                    PacketOpcodes.HostPlayerNotify,
                    PacketOpcodes.PlayerEnterSceneInfoNotify,
                    PacketOpcodes.ScenePlayerInfoNotify,
                    PacketOpcodes.SceneTeamUpdateNotify,
                    PacketOpcodes.SceneEntityAppearNotify,
                    PacketOpcodes.SyncTeamEntityNotify,
                    PacketOpcodes.SyncScenePlayTeamEntityNotify);
    private static final java.util.Map<Integer, String> INCOMING = java.util.Map.ofEntries(
                    java.util.Map.entry(PacketOpcodes.EvtCostStaminaNotify, "HandlerEvtCostStaminaNotify"),
                    java.util.Map.entry(PacketOpcodes.EvtDoSkillSuccNotify, "HandlerEvtDoSkillSuccNotify"),
                    java.util.Map.entry(PacketOpcodes.AbilityInvocationsNotify, "HandlerAbilityInvocationsNotify"),
                    java.util.Map.entry(PacketOpcodes.BuyGoodsReq, "HandlerBuyGoodsReq"),
                    java.util.Map.entry(PacketOpcodes.DoGachaReq, "HandlerDoGachaReq"),
                    java.util.Map.entry(PacketOpcodes.CombatInvocationsNotify, "HandlerCombatInvocationsNotify"),
                    java.util.Map.entry(PacketOpcodes.PersonalSceneJumpReq, "HandlerPersonalSceneJumpReq"),
                    java.util.Map.entry(PacketOpcodes.GetWidgetSlotReq, "HandlerGetWidgetSlotReq"),
                    java.util.Map.entry(PacketOpcodes.SetWidgetSlotReq, "HandlerSetWidgetSlotReq"),
                    java.util.Map.entry(PacketOpcodes.QuickOpenActivityReq, "HandlerQuickOpenActivityReq"),
                    java.util.Map.entry(PacketOpcodes.TakeoffEquipReq, "HandlerTakeoffEquipReq"),
                    java.util.Map.entry(PacketOpcodes.WearEquipReq, "HandlerWearEquipReq"),
                    java.util.Map.entry(PacketOpcodes.VehicleInteractReq, "HandlerVehicleInteractReq"),
                    java.util.Map.entry(PacketOpcodes.CreateVehicleReq, "HandlerCreateVehicleReq"),
                    java.util.Map.entry(PacketOpcodes.AvatarWearFlycloakReq, "HandlerAvatarWearFlycloakReq"),
                    java.util.Map.entry(PacketOpcodes.ChangeAvatarReq, "HandlerChangeAvatarReq"),
                    java.util.Map.entry(PacketOpcodes.EnterSceneDoneReq, "HandlerEnterSceneDoneReq"),
                    java.util.Map.entry(PacketOpcodes.EnterSceneReadyReq, "HandlerEnterSceneReadyReq"),
                    java.util.Map.entry(PacketOpcodes.GetActivityInfoReq, "HandlerGetActivityInfoReq"),
                    java.util.Map.entry(PacketOpcodes.GetAllUnlockNameCardReq, "HandlerGetAllUnlockNameCardReq"),
                    java.util.Map.entry(PacketOpcodes.GetGachaInfoReq, "HandlerGetGachaInfoReq"),
                    java.util.Map.entry(PacketOpcodes.GetPlayerAskFriendListReq, "HandlerGetPlayerAskFriendListReq"),
                    java.util.Map.entry(PacketOpcodes.GetPlayerBlacklistReq, "HandlerGetPlayerBlacklistReq"),
                    java.util.Map.entry(PacketOpcodes.GetPlayerFriendListReq, "HandlerGetPlayerFriendListReq"),
                    java.util.Map.entry(PacketOpcodes.GetPlayerSocialDetailReq, "HandlerGetPlayerSocialDetailReq"),
                    java.util.Map.entry(PacketOpcodes.GetPlayerTokenReq, "HandlerGetPlayerTokenReq"),
                    java.util.Map.entry(PacketOpcodes.GetSceneAreaReq, "HandlerGetSceneAreaReq"),
                    java.util.Map.entry(PacketOpcodes.GetScenePointReq, "HandlerGetScenePointReq"),
                    java.util.Map.entry(PacketOpcodes.GetShopReq, "HandlerGetShopReq"),
                    java.util.Map.entry(PacketOpcodes.GetShopmallDataReq, "HandlerGetShopmallDataReq"),
                    java.util.Map.entry(PacketOpcodes.MarkMapReq, "HandlerMarkMapReq"),
                    java.util.Map.entry(PacketOpcodes.NpcTalkReq, "HandlerNpcTalkReq"),
                    java.util.Map.entry(PacketOpcodes.PingReq, "HandlerPingReq"),
                    java.util.Map.entry(PacketOpcodes.PlayerLoginReq, "HandlerPlayerLoginReq"),
                    java.util.Map.entry(PacketOpcodes.PostEnterSceneReq, "HandlerPostEnterSceneReq"),
                    java.util.Map.entry(PacketOpcodes.PrivateChatReq, "HandlerPrivateChatReq"),
                    java.util.Map.entry(PacketOpcodes.PullPrivateChatReq, "HandlerPullPrivateChatReq"),
                    java.util.Map.entry(PacketOpcodes.PullRecentChatReq, "HandlerPullRecentChatReq"),
                    java.util.Map.entry(PacketOpcodes.ReadPrivateChatReq, "HandlerReadPrivateChatReq"),
                    java.util.Map.entry(PacketOpcodes.SceneInitFinishReq, "HandlerSceneInitFinishReq"),
                    java.util.Map.entry(PacketOpcodes.SceneTransToPointReq, "HandlerSceneTransToPointReq"),
                    java.util.Map.entry(PacketOpcodes.SetNameCardReq, "HandlerSetNameCardReq"),
                    java.util.Map.entry(PacketOpcodes.SetOpenStateReq, "HandlerSetOpenStateReq"),
                    java.util.Map.entry(PacketOpcodes.SetPlayerBirthdayReq, "HandlerSetPlayerBirthdayReq"),
                    java.util.Map.entry(PacketOpcodes.SetPlayerBornDataReq, "HandlerSetPlayerBornDataReq"),
                    java.util.Map.entry(PacketOpcodes.SetPlayerHeadImageReq, "HandlerSetPlayerHeadImageReq"),
                    java.util.Map.entry(PacketOpcodes.SetPlayerNameReq, "HandlerSetPlayerNameReq"),
                    java.util.Map.entry(PacketOpcodes.SetPlayerSignatureReq, "HandlerSetPlayerSignatureReq"),
                    java.util.Map.entry(PacketOpcodes.SetUpAvatarTeamReq, "HandlerSetUpAvatarTeamReq"),
                    java.util.Map.entry(PacketOpcodes.UnionCmdNotify, "HandlerUnionCmdNotify"),
                    java.util.Map.entry(PacketOpcodes.UpdatePlayerShowAvatarListReq, "HandlerUpdatePlayerShowAvatarListReq"));

    private static final Set<Integer> reported = ConcurrentHashMap.newKeySet();

    private Protocol38() {}

    public static boolean isIncomingSupported(int opcode) {
        return INCOMING.containsKey(opcode);
    }

    public static boolean isIncomingHandlerSupported(int opcode, String handlerName) {
        return handlerName.equals(INCOMING.get(opcode));
    }

    public static boolean isOutgoingSupported(int opcode) {
        return OUTGOING.contains(opcode);
    }

    public static void reportDeferred(int opcode) {
        if (reported.add(opcode)) {
            Grasscutter.getLogger()
                    .info(
                            "[Protocol 3.8] Deferred unmigrated packet {} ({})",
                            PacketOpcodesUtils.getOpcodeName(opcode),
                            opcode);
        }
    }
}
