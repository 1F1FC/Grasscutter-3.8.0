package emu.grasscutter.game.player;

import emu.grasscutter.data.GameData;
import emu.grasscutter.server.packet.send.*;
import java.util.Set;
import java.util.TreeSet;

/** Map state comes from loaded scene resources and saved progression. */
public final class MapProgress {
    private MapProgress() {}

    public static Set<Integer> getAreaIds(int sceneId) {
        Set<Integer> ids = new TreeSet<>();
        for (var area : GameData.getWorldAreaDataMap().values()) {
            if (area.getSceneId() == sceneId && area.getParentArea() > 0) {
                ids.add(area.getParentArea());
            }
        }
        return ids;
    }

    public static Set<Integer> getUnlockedAreaIds(Player player, int sceneId) {
        var ids = getAreaIds(sceneId);
        ids.retainAll(player.getUnlockedSceneAreas(sceneId));
        return ids;
    }

    public static boolean unlock(Player player, boolean includeRestrictedPoints) {
        boolean changed = false;
        for (var scene : GameData.getScenePointsPerScene().entrySet()) {
            int sceneId = scene.getKey();
            var unlocked = player.getUnlockedScenePoints(sceneId);
            for (int pointId : scene.getValue()) {
                var entry = GameData.getScenePointEntryById(sceneId, pointId);
                if (entry == null) continue;
                var point = entry.getPointData();
                if (point.getTranPos() == null) continue;
                if (!includeRestrictedPoints && (point.isForbidSimpleUnlock()
                        || ("SceneBuildingPoint".equals(point.getType()) && !point.isUnlocked()))) {
                    continue;
                }
                changed |= unlocked.add(pointId);
            }
        }
        for (var area : GameData.getWorldAreaDataMap().values()) {
            if (area.getSceneId() > 0 && area.getParentArea() > 0) {
                changed |= player.getUnlockedSceneAreas(area.getSceneId()).add(area.getParentArea());
            }
        }
        if (changed) player.save();
        replay(player);
        return changed;
    }

    /** Refresh map markers which were initialized before functional map unlock. */
    public static void replay(Player player) {
        Set<Integer> scenes = new TreeSet<>();
        for (var area : GameData.getWorldAreaDataMap().values()) {
            if (area.getSceneId() > 0) scenes.add(area.getSceneId());
        }
        scenes.add(player.getSceneId());
        for (int sceneId : scenes) {
            if (!GameData.getScenePointsPerScene().containsKey(sceneId)) continue;
            var points = player.getUnlockedScenePoints(sceneId);
            var areas = getUnlockedAreaIds(player, sceneId);
            player.sendPacket(new PacketGetScenePointRsp(player, sceneId));
            if (!points.isEmpty()) player.sendPacket(new PacketScenePointUnlockNotify(sceneId, points));
            player.sendPacket(new PacketGetSceneAreaRsp(player, sceneId));
            if (!areas.isEmpty()) player.sendPacket(new PacketSceneAreaUnlockNotify(sceneId, areas));
        }
    }
}
