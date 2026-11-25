package emu.grasscutter.game.activity;

import com.google.gson.*;
import com.google.protobuf.*;
import emu.grasscutter.Grasscutter;
import emu.grasscutter.game.quest.enums.QuestState;
import emu.grasscutter.net.proto.ActivityInfoOuterClass.ActivityInfo;
import emu.grasscutter.net.proto.PenumbraActivity38Proto.NativeKCKOPKHPEKJ;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

/** Native 3.8 UI/state codec. Challenge execution and settlement are separate systems. */
public final class PenumbraActivity38 {
    private PenumbraActivity38() {}

    // Bindings are backed by native callers of the five KCKOPKHPEKJ getters.
    public enum Game {
        TARGET_SHOOTING(10, 7, 2, 7, "TargetShootingLevelExcelConfigData.json", 2023100),
        FLIGHT_GEAR(15, 12, 15, 4, "FlightGearLevelExcelConfigData.json", 2023200),
        BLADE_DANCE(9, 9, 3, 11, "BladeDanceLevelExcelConfigData.json", 2023300),
        SHUFFLE_BOARD(4, 9, 13, 3, "ShuffleBoardLevelExcelConfigData.json", 2023400);

        final int rootTag, listTag, idTag, openTag, conditionPrefix;
        final String table;
        Game(int rootTag, int listTag, int idTag, int openTag, String table, int conditionPrefix) {
            this.rootTag=rootTag; this.listTag=listTag; this.idTag=idTag;
            this.openTag=openTag; this.table=table; this.conditionPrefix=conditionPrefix;
        }
    }

    private static final class Definitions {
        final Map<Game,List<JsonObject>> levels=new EnumMap<>(Game.class);
        final Map<Integer,JsonObject> conditions=new TreeMap<>();
        Definitions() {
            try (var stream=PenumbraActivity38.class.getResourceAsStream("/defaults/data/PenumbraActivity38.json")) {
                if (stream==null) throw new IllegalStateException("Missing pinned 3.8 activity definitions");
                var json=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
                if (!json.getAsJsonObject("source").get("revision").getAsString()
                        .equals("6b5b54aa48e0158350cd82d0732d1667140dd860")) {
                    throw new IllegalStateException("Unexpected activity resource revision");
                }
                for (var entry:json.getAsJsonArray("conditions")) {
                    var row=entry.getAsJsonObject(); conditions.put(row.get("condId").getAsInt(),row);
                }
                var tables=json.getAsJsonObject("tables");
                for (var game:Game.values()) {
                    List<JsonObject> rows=new ArrayList<>(); Set<Integer> ids=new HashSet<>();
                    for (var entry:tables.getAsJsonArray(game.table)) {
                        var row=entry.getAsJsonObject();
                        int id=levelId(row), cond=game.conditionPrefix+row.get("MABBEEKJGKK").getAsInt();
                        if (id<=0 || !ids.add(id) || !conditions.containsKey(cond)) {
                            throw new IllegalStateException("Invalid "+game+" activity level definition");
                        }
                        rows.add(row);
                    }
                    if (rows.size()!=(game==Game.SHUFFLE_BOARD?8:4)) {
                        throw new IllegalStateException("Incomplete "+game+" activity definitions");
                    }
                    levels.put(game,List.copyOf(rows));
                }
            } catch (Exception e) { throw new IllegalStateException("Cannot load native Penumbra definitions",e); }
        }
    }
    private static final class Holder { static final Definitions DATA=new Definitions(); }
    public static boolean isAvailable() {
        try { return Holder.DATA.levels.size()==Game.values().length; }
        catch (LinkageError e) {
            Grasscutter.getLogger().warn("Penumbra UI is disabled because its native definitions could not load",e);
            return false;
        }
    }
    public static boolean hasCondition(int id) { return Holder.DATA.conditions.containsKey(id); }
    public static void registerConditionGroup() {
        var groups=emu.grasscutter.data.GameData.getActivityCondGroupMap();
        if (!groups.containsKey(202301)) {
            var group=new emu.grasscutter.data.server.ActivityCondGroup();
            group.setCondGroupId(202301);
            group.setCondIds(new ArrayList<>(Holder.DATA.conditions.keySet()));
            groups.put(202301,group);
        }
    }
    public static boolean meetsCondition(int id,PlayerActivityData data) {
        if (data==null || data.getActivityHandler()==null) return false;
        var config=data.getActivityHandler().getActivityConfigItem();
        if (config==null) return false;
        var info=ActivityInfo.newBuilder().setActivityId(config.getActivityId()).setActivityType(3800)
                .setBeginTime(emu.grasscutter.utils.helpers.DateHelper.getUnixTime(config.getBeginTime()))
                .setFirstDayStartTime(config.getFirstDayStartTime())
                .setEndTime(emu.grasscutter.utils.helpers.DateHelper.getUnixTime(config.getEndTime())).build();
        return meetsCondition(id,info,data,savedDetail(data));
    }
    private static int levelId(JsonObject row) { return row.get(row.has("levelId")?"levelId":"id").getAsInt(); }
    private static Descriptors.FieldDescriptor field(MessageOrBuilder message,int tag) {
        var result=message.getDescriptorForType().findFieldByNumber(tag);
        if (result==null) throw new IllegalArgumentException("Missing native field "+tag);
        return result;
    }

    /** A new record contains real level identities, with no invented scores or completion. */
    public static NativeKCKOPKHPEKJ initialDetail() {
        var root=NativeKCKOPKHPEKJ.newBuilder();
        var explore=field(root,13);
        root.setField(explore,root.newBuilderForField(explore).build());
        for (var game:Game.values()) {
            var branch=field(root,game.rootTag);
            var wrapper=root.newBuilderForField(branch);
            var list=field(wrapper,game.listTag);
            for (var definition:Holder.DATA.levels.get(game)) {
                var level=wrapper.newBuilderForField(list);
                level.setField(field(level,game.idTag),levelId(definition));
                wrapper.addRepeatedField(list,level.build());
            }
            root.setField(branch,wrapper.build());
        }
        return root.build();
    }

    public static String initialSavedDetail() {
        var value=new JsonObject(); value.addProperty("penumbra38Schema",1);
        value.addProperty("nativeDetail",Base64.getEncoder().encodeToString(initialDetail().toByteArray()));
        return value.toString();
    }

    /** Read-only migration: existing opaque detail is never replaced or saved by a query. */
    public static NativeKCKOPKHPEKJ savedDetail(PlayerActivityData data) {
        if (data==null || data.getDetail()==null || data.getDetail().isBlank()) return initialDetail();
        try {
            var object=JsonParser.parseString(data.getDetail()).getAsJsonObject();
            if (object.has("penumbra38Schema") && object.get("penumbra38Schema").getAsInt()==1) {
                return NativeKCKOPKHPEKJ.parseFrom(Base64.getDecoder().decode(object.get("nativeDetail").getAsString()));
            }
        } catch (RuntimeException | InvalidProtocolBufferException e) {
            Grasscutter.getLogger().warn("Cannot decode stored Penumbra UI details for activity {}",data.getActivityId());
        }
        return initialDetail();
    }

    public static NativeKCKOPKHPEKJ encode(ActivityInfo info,PlayerActivityData data) {
        var saved=savedDetail(data); var root=saved.toBuilder();
        if (!root.hasField(field(root,13))) {
            var descriptor=field(root,13);
            root.setField(descriptor,root.newBuilderForField(descriptor).build());
        }
        for (var game:Game.values()) {
            var descriptor=field(root,game.rootTag);
            var wrapper=((Message)root.getField(descriptor)).toBuilder();
            var list=field(wrapper,game.listTag); var previous=new HashMap<Integer,Message>();
            for (int i=0;i<wrapper.getRepeatedFieldCount(list);i++) {
                var value=(Message)wrapper.getRepeatedField(list,i);
                previous.put((Integer)value.getField(field(value,game.idTag)),value);
            }
            wrapper.clearField(list);
            for (var definition:Holder.DATA.levels.get(game)) {
                int id=levelId(definition);
                var level=previous.containsKey(id)?previous.get(id).toBuilder():wrapper.newBuilderForField(list);
                level.setField(field(level,game.idTag),id);
                int condition=game.conditionPrefix+definition.get("MABBEEKJGKK").getAsInt();
                level.setField(field(level,game.openTag),isActive(info)&&meetsCondition(condition,info,data,saved));
                wrapper.addRepeatedField(list,level.build());
            }
            root.setField(descriptor,wrapper.build());
        }
        return root.build();
    }

    private static boolean isActive(ActivityInfo info) {
        long now=Instant.now().getEpochSecond();
        return Integer.toUnsignedLong(info.getBeginTime())<=now && Integer.toUnsignedLong(info.getEndTime())>now;
    }
    public static List<Integer> metConditions(ActivityInfo info,PlayerActivityData data) {
        var saved=savedDetail(data); List<Integer> result=new ArrayList<>();
        Holder.DATA.conditions.forEach((id,condition)-> {if (meetsCondition(id,info,data,saved)) result.add(id);});
        return result;
    }
    private static boolean meetsCondition(int id,ActivityInfo info,PlayerActivityData data,NativeKCKOPKHPEKJ saved) {
        var row=Holder.DATA.conditions.get(id);
        if (row==null) return false;
        List<Boolean> results=new ArrayList<>();
        for (var item:row.getAsJsonArray("cond")) {
            var condition=item.getAsJsonObject(); if (!condition.has("type")) continue;
            var params=condition.getAsJsonArray("param"); int[] p=new int[params.size()];
            for (int i=0;i<p.length;i++) p[i]=params.get(i).getAsInt();
            String type=condition.get("type").getAsString();
            boolean met=false;
            if (type.equals("NEW_ACTIVITY_COND_DAYS_GREAT_EQUAL") && p.length==1) {
                long first=Integer.toUnsignedLong(info.getFirstDayStartTime());
                met=Math.floorDiv(Instant.now().getEpochSecond()-first,86400)+1>=p[0];
            } else if (type.equals("NEW_ACTIVITY_COND_QUEST_FINISH")) {
                met=p.length>0 && Arrays.stream(p).allMatch(q->questFinished(data,q));
            } else if (type.equals("NEW_ACTIVITY_COND_QUEST_FINISH_ALLOW_QUICK_OPEN")) {
                met=data!=null && (data.isQuickOpened() || (p.length>0 && Arrays.stream(p).allMatch(q->questFinished(data,q))));
            } else if (p.length==1) {
                Game game=switch(type) {
                    case "NEW_ACTIVITY_COND_PASS_TARGET_SHOOTING_LEVEL" -> Game.TARGET_SHOOTING;
                    case "NEW_ACTIVITY_COND_PASS_FLIGHT_GEAR_LEVEL" -> Game.FLIGHT_GEAR;
                    case "NEW_ACTIVITY_COND_PASS_BLADE_DANCE_LEVEL" -> Game.BLADE_DANCE;
                    case "NEW_ACTIVITY_COND_PASS_SHUFFLE_BOARD_LEVEL" -> Game.SHUFFLE_BOARD;
                    default -> null;
                };
                if (game!=null) met=levelFinished(saved,game,p[0]);
            }
            results.add(met);
        }
        if (results.isEmpty()) return false;
        return row.has("condComb") && row.get("condComb").getAsString().equals("LOGIC_OR")
                ? results.stream().anyMatch(Boolean::booleanValue):results.stream().allMatch(Boolean::booleanValue);
    }
    private static boolean questFinished(PlayerActivityData data,int questId) {
        if (data==null || data.getPlayer()==null || data.getPlayer().getQuestManager()==null) return false;
        var quest=data.getPlayer().getQuestManager().getQuestById(questId);
        return quest!=null && quest.getState()==QuestState.QUEST_STATE_FINISHED;
    }
    private static boolean levelFinished(NativeKCKOPKHPEKJ root,Game game,int id) {
        var wrapper=(Message)root.getField(field(root,game.rootTag));
        var list=field(wrapper,game.listTag);
        // NPFHODIHLNF is the shared native finished flag in all four stage types.
        int finishedTag=switch(game) {case TARGET_SHOOTING -> 3;case FLIGHT_GEAR -> 7;case BLADE_DANCE -> 13;case SHUFFLE_BOARD -> 9;};
        for (int i=0;i<wrapper.getRepeatedFieldCount(list);i++) {
            var level=(Message)wrapper.getRepeatedField(list,i);
            if ((Integer)level.getField(field(level,game.idTag))==id) return (Boolean)level.getField(field(level,finishedTag));
        }
        return false;
    }
}
