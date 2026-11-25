# Grasscutter 3.8 gameplay repair — 2026-11-25

Artifact: grasscutter-1.6.3-game3.8.0-gameplay-fix-dev.jar.

## Fixed paths

### Mall entry

The user clicked the Paimon-menu mall button during this investigation. The
live log at 01:27 repeatedly records unhandled command 4986 for those clicks.
The previous build incorrectly mapped the mall handler to another empty request,
27243. The active handler now registers 4986 (native HLINGNDCGMP); 27243 is no
longer routed to the mall. Native category response 3647 remains unchanged:
its client consumer opens MallPage and consumes the category list at tag 9.

The registered dispatch path is tested with a raw empty request and matching
client sequence, rather than only constructing the response in isolation.
FeatureUiSmoke and the feature recovery/export scripts use the corrected entry.
This repairs entry into the mall; payment and purchase gameplay are separate.

### Waverider summon

- CreateVehicleReq 7810: position=5, rotation=9, scene_point_id=10, vehicle_id=13.
- CreateVehicleRsp 9853: entity_id=1, vehicle_id=2, retcode=11.
- Migrate vehicle boarding/leaving request 25675 and response 23058 as directly
  dependent messages, retaining request sequences.
- Keep the actual EntityVehicle/Scene.addEntity creation and appearance flow.
  Validate the vehicle gadget type and finite transforms; failed requests now
  return an error instead of leaving a pending RPC or creating an invalid gadget.
- Vehicle appearance includes member data. Ability initialization follows the
  existing gadget configuration path instead of throwing UnsupportedOperationException.

The exact client's summon sender at 0xbb1f8a8 populates these request fields.
Response consumer 0xac58180 displays UI_STC_INTEE_VEHICLESUMMON_SUCCESS.
Stable SceneGadgetInfo, VehicleInfo, VehicleMember, and scene appearance nested
layouts are reused. Testing uses a vehicle from the supplied gadget resources
and actual server entity creation/serialization, with isolated network boundaries.

### Equipment changes

- WearEquipReq/Rsp: 319/24448; native equip GUID and avatar GUID fields.
- TakeoffEquipReq/Rsp: 26759/26048; slot and avatar GUID fields.
- AvatarEquipChangeNotify: 812, including native weapon/reliquary payloads.
- Preserve the real Inventory/Avatar swap, stat recalculation, and item-save
  logic. Return sequenced failure acknowledgements for invalid requests too.
- Tests replace weapons and artifacts between two avatars, verify both owners,
  verify equipment notifications, and exercise artifact removal and weapon-removal
  rejection. Database writes and stat-resource calculations are isolated at their
  boundaries; the equipment ownership/swap implementation itself is exercised.

The native artifact-removal sender at 0xce0cb74 constructs command 26759 and
contains INFO_EQUIP_CHANGE_FAIL_INCOMBAT, independently confirming its purpose.

### Quest list visibility

Quest creation already succeeded in the backend, but its list update was
deferred by the protocol guard. Migrate and enable the complete list surfaces:

- QuestListNotify / QuestListUpdateNotify: 766 / 7088.
- FinishedParentQuestNotify / FinishedParentQuestUpdateNotify: 4658 / 5642.
- QuestGlobalVarNotify: 5480.
- Regenerate ParentQuest, ChildQuest, and QuestGlobalVar field layouts. The
  nested Quest layout is wire-compatible and is retained.

Tests invoke the real quest command, QuestManager.addQuest, and GameQuest.start,
checking persistence calls and the actual native update; they also check login
list inclusion and parent/child identities and states. Quest unlock/finish
conditions and quest resource data are not bypassed or rewritten.

## Build and validation

Java 17 offline Gradle jar build succeeds. GameplaySmoke passes 61 new checks,
and the existing 570 distinct regression checks pass after recompilation against
this artifact. Party setup is reused by multiple suites, so their printed setup
totals are not double-counted. The version-only launch through start.cmd is also
checked. No running server is stopped and no real account or database is edited
by these tests. Live client results require restart and relogin into the new JAR.

Both startup scripts select this artifact, retain CRLF, and are backed up in
build/game-login-diagnostics/gameplay-backup/. Previous JARs are retained.

Reports: build/game-login-diagnostics/gameplay-smoke.log,
gameplay-regressions.json, gameplay-artifact.json, and gameplay-protocol/.
