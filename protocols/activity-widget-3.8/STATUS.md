# Activity / widget / Waverider fixes — 2026-11-25

Artifact: grasscutter-1.6.3-game3.8.0-activity-widget-fix-dev.jar

This release extends the previous gameplay-fix release. Both start.cmd and
start_config.cmd select it. Previous JARs and launcher backups are retained.

## Native 3.8 wire bindings

| Message | Native type | Command |
| --- | --- | ---: |
| QuickOpenActivityReq | CHMHMNOAOIN | 6761 |
| QuickOpenActivityRsp | BOKHFFIHGKL | 6263 |
| SetWidgetSlotReq | KLNDHCPKEPP | 26353 |
| SetWidgetSlotRsp | IKDLMIMEHIP | 27549 |
| GetWidgetSlotReq | CNEIALDDCNP | 5863 |
| GetWidgetSlotRsp | GEKDGAHCOEG | 6382 |
| WidgetSlotChangeNotify | CIHODJGHNGI | 23550 |
| AllWidgetDataNotify | FAIJFGHHPIM | 6894 |

The request/response IDs, wire tags and enum values come from the supplied
3.8 client metadata and native codecs, with sender/consumer cross-references.
The quick-open and set-widget requests also occur in the reported live logs.
The slot-query sender is GJIJMFIGBLE.MMEILNFPNJB; its request is empty.
All new handlers are explicitly registered in Protocol38 and replies retain
the incoming RPC sequence.

## Behavior

- Quick experience now persists acceptance, sends the response and updated
  activity information, and starts configured main quest 40112, whose resource
  entry is subquest 4011201 (神秘信函，从天而降). It does not complete prerequisite
  quests or restart an existing/finished storyline. Missing resources, unknown
  activities and closed activities receive failure responses.
- ActivityInfo is native MCMKCLANKDD; its quick-open flag NPNCHAOJBHF is tag
  1516, read by OPKCMGELHMB in the common activity-page models. The flag is
  included in both the confirmation refresh and later activity queries.
- Quick-use and companion widgets use independent persistent player slots.
  Attach/detach validates ownership and material type, echoes operation/tags,
  synchronizes active state, and sends a response on rejected operations too.
  Login and slot queries send the same state. AllWidgetDataNotify intentionally
  emits only the verified slot subset; this is not a full widget-use engine.
- VehicleInteractRsp field 5 (GKDGOCDOFFH, retained Java alias IDLLLBLACAE)
  is the client vehicle mode GNIBIHKFCCE: None=0, Ship=1, Skiff=2, Sorush=3.
  The previous packet omitted both this value and gadget_id. Mode comes from
  the gadget config (Skiff_Normal_01 is Skiff=2). Boarding, exiting and forced
  ejection now synchronize member/seat and SceneAvatarInfo.current-vehicle
  state. Invalid entities, operations, occupied seats and out-of-range seats
  are rejected before mutation. Duplicate boarding does not duplicate members.

## Verification

- Java 17 offline Gradle JAR build passed.
- 631 prior distinct checks and 53 new feature checks passed (684 total).
- Tests exercise actual packet dispatch, native wire fields, persistence call
  boundaries, resource-backed QuestManager/GameQuest start, avatar vehicle
  serialization, exits, repeated/invalid requests and forced ejection.
- Test fixtures isolate MongoDB IO and stamina IO; this does not constitute
  live game-client UI verification or complete Penumbra minigame support.
- Final artifact hash, byte size, launcher backup location and launcher
  version-check result are recorded in
  build/game-login-diagnostics/activity-widget-artifact.json.
- Regression results are in activity-widget-regressions.json and the new
  feature run is activity-widget-smoke.log in the same diagnostics directory.

Restart the old server with start.cmd and relogin to test the selected release.
