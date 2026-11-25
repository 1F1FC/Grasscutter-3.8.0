# Grasscutter 3.8 interaction repair — 2026-11-25

Artifact: grasscutter-1.6.3-game3.8.0-interaction-fix-dev.jar.
The previous ui-fix-dev artifact is retained. Both start.cmd and start_config.cmd
select the interaction-fix-dev artifact. Restart the old server and log in again
to receive the repaired login ownership and world-scene notifications.

## Repairs

- Activity configuration: both data/ActivityConfig.json and the packaged default
  now use ISO timestamps with a UTC timezone. Production DataLoader/JsonUtils
  previously threw "No time zone indicator", so no activity schedules loaded.
  Tests now exercise production Gson and ActivityManager.loadActivityConfigData,
  rather than a test-specific date adapter that concealed this error.
- Independent maps: migrate PlayerWorldSceneInfoListNotify (26688) and nested
  scene layout. Include Enkanomiya (5), Chasm (6), Three Realms (7), Golden Apple
  Archipelago (9), and Veluriyam Mirage (10), alongside the existing worlds.
  Scene 9 is not Veluriyam Mirage. Read actual initial-valid scene tags from
  SceneTagConfigData through the normal resource loader; remove the scene-9
  loop which emitted 3000 invented and contradictory tags.
- Dialogue: migrate NpcTalkReq (3580) and NpcTalkRsp (25590). Return the exact
  talk/entity IDs and client sequence before running quest actions. The supplied
  client's BNJOGINEMKJ.LOODLEGEPEJ at 0xc4d7e20 installs a 15-second timeout;
  its timeout callback at 0xc4d80dc logs that no talk response was received.
  Native response consumer OAEOPFDNKHI.IIMDMNJGFNG (0xbf41dc0) forwards the
  response's tag-3 cur_talk_id to InteractionManager.FinishCurrTalk. This repair
  provides that acknowledgement instead of changing client timers.
- Profile: migrate portrait, nickname, signature, birthday, name-card ownership
  query/selection, and avatar-showcase request/response layouts and command IDs.
  Save accepted edits, retain request sequences, acknowledge rejected edits,
  allow clearing signatures, keep birthday validation/one-time semantics, and
  reject unowned or duplicate showcase entries. Portrait replies populate both
  avatar_id and ProfilePicture.
- Gliders: populate native login-owned-flycloak list (tag 1) and costume list
  (tag 9). Migrate flycloak gain/equip/change messages; save new grants and
  preserve ownership checks and avatar persistence. The default 140001 can now
  be displayed from existing ownership without repeating /give.
- Map markers: migrate MarkMapReq (981), MarkMapRsp (3461), and MapMarkPoint.
  Fishhook teleport now returns an acknowledgement with the request sequence,
  reports failed transfers, rejects non-finite coordinates, and remains a
  temporary command. Normal scene-entry logic manages entity appearance.
- Union: migrate UnionCmdNotify (1997) and contained command layout, dispatch
  migrated children, and reject recursive unions. Register only 37 verified
  incoming handlers by command ID plus handler identity, avoiding legacy-ID
  collisions. Unmigrated packets remain deferred instead of reaching unrelated
  old handlers.
- Missing scene-block scripts now leave an empty group map and spatial index,
  preventing the repeated null-group scene-tick exception seen in the live log.

## Native binding evidence

All 27 exported messages are recovered from the supplied exact-build local
client analysis, including both-direction wire agreement where available.
Focused one-direction recovery is used for stubbed codecs. Sources and detailed
field/command bindings are recorded under
build/game-login-diagnostics/interaction-protocol/.

- Mark ADD sender FMBBPPBJANL.GJDCMGOHEKL (0xc1e7ce4) sets the new marker via
  JIBCCLBEFFF.OBBGFBCDHIF (0xa577e68), field offset 0x28: mark=tag 3,
  old=tag 14. Operation values and fish-pool enum value 6 agree with native enums.
- Portrait request NICKHEEEMNB (9572) is sent directly by the supplied client's
  MonoChangeHeadPortraitDialog controller EPNNDECMEBB.LPLJCFKCDHB (0x9807894).
  The structurally similar KCGNLCPLCAJ request is not used for portrait edits.
- AvatarDataNotify consumer DDKKKDIFBHC.OKHNEGKFBIM (0xb87a7a4) copies tag 1
  (native IHGIPGCCHHP, ARM offset 0x48) into the same list updated by the
  flycloak-gain consumer at 0xb88c920 (player-data offset 0x60). Tag 9 is the
  other owned cosmetic list, at player-data offset 0x58.

## Validation and limits

Java 17 offline Gradle jar build and start.cmd -version verification succeeded. InteractionSmoke passed 118 new
checks. The existing eight regression groups passed 452 checks (including
the 63-check party suite and 84-check feature UI suite): 570 distinct checks
in total. The interaction suite also reruns the party suite as setup.

Coverage includes raw native wire requests through production handlers,
production activity loading and packaged JSON parsing, accepted/rejected
profile edits and persistence calls, owned glider initialization/gain/equip,
fishhook success/failure/height/finite-coordinate handling, ordinary marker
save/query, union dispatch/recursion protection, and missing-script handling.
The suites isolate database and socket boundaries; they do not modify real
accounts or restart the running server. Live client UI and actual MongoDB
round-trip behavior still require verification after restart/relogin.

Reports: build/game-login-diagnostics/interaction-smoke.log,
interaction-regressions.json, and interaction-artifact.json.
