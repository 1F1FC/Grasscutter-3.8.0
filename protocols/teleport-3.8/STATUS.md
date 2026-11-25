# Map queries and waypoint teleportation for 3.8

| Message | Native type | CMDID |
| --- | --- | ---: |
| GetScenePointReq | AANBCFOCHEP | 29499 |
| GetScenePointRsp | PEGNHHCKDBP | 23419 |
| GetSceneAreaReq | BIOMLHFJDHB | 24868 |
| GetSceneAreaRsp | AEBNIOFDNMJ | 24236 |
| SceneTransToPointReq | KCFLMGKJAKG | 8802 |
| SceneTransToPointRsp | AIGAOMEPALP | 9508 |
| ScenePointUnlockNotify | LAPMCJOGPEB | 20074 |
| SceneEntityDisappearNotify | ALGBEAFPIPA | 28490 |

All selected native fields have read/write agreement, no unresolved fields, and
cross-architecture tag confirmation. `CityInfo` must also be regenerated:
city ID tag 8, level tag 5, crystal count tag 3. The reused VisionType enum was
checked against the native values. No root tags were copied from the old protocol.

Additional map list semantics were resolved from the client consumers:

- `PEGNHHCKDBP.COEBBBGIIGC` (offset 0x20, tag 10) is the unlocked list.
  The response handler at 0xc00116c tests membership at 0xc00162c–0xc001648,
  passes it as the first state flag to 0xbff66ec at 0xc001684, which writes
  the flag consumed by the unlocked-state predicate at 0xbff925c.
  The unlock notification sets this same flag to true at 0xac50ac0–0xac50acc.
- `JFBODAEOCON` sets that flag to false at 0xac50f9c–0xac50fa8: locked list.
- **Corrected 2026-11-24:** `BMCFOHEEDKK` passes true to 0xbff6ed8, but this
  boolean is the hidden flag. True removes the marker; false allows rendering.
  `DJCDCBNOLBN` passes false at 0xc0019fc–0xc001a00 and is the unhide list.
  Response hide/unhide tags are 15/6; notification hide/unhide tags are 3/8.
  The previous interpretation of this boolean was reversed.
- Other optional lists retain native names and are not emitted. The previous
  invented areas 1–8 and fallback points 1–999 were removed. Actual area state
  comes from GetSceneAreaRsp, actual points from the saved player state.

`PlayerEnterSceneNotify.IIMKLAPHKID` is now aliased as `prev_scene_id` at tag 14.
The native accessor 0xc42ddb4 reads offset 0x74; the client compares it against
the destination scene accessor at 0x9fb1524–0x9fb152c, checks its scene validity
at 0x9fb10e4–0x9fb10e8, and then consumes the previous position.
World transfer snapshots the old scene and position before changing them.

Recovery, alias analysis, disassembly, and recursive compatibility report are in
`build/game-login-diagnostics/teleport-protocol/`. Exporter:
`build/game-login-diagnostics/export_teleport_protocol.py`.

Packaged handler and wire tests do not establish an actual client teleport.
Client validation after restarting the new JAR remains required.

The corrected visibility meaning is independently anchored in the client:
0xbff6ed8 stores the bool at the point record's offset 0x11 (0xbff6fb4).
True calls the map marker removal chain 0xc1edce8 -> 0xc1ef244. False calls
0xbff6bec, whose 0xbff6c9c–0xbff6ca0 tests that same hidden flag and returns
without rendering if it is set. Otherwise it dispatches to the typed marker
functions. The building-point path 0xbff7dd4 calls marker insertion 0xc1e7014
when visible and removal 0xc1ef244 when not visible. Point unlock flags and
visibility flags are separate, so a point can be unlocked while its icon is
hidden. Previous tests checked generated accessor names and missed this error.
`WaypointVisibilitySmoke.java` now decodes numeric native fields independently:
response visible=6 and hide=15; notification visible=8 and hide=3. It rejects
the preceding map-unlock-dev JAR. Evidence: `waypoint-marker-protocol/` under
`build/game-login-diagnostics/`.

Live confirmation: on 2026-11-24, a one-shot replay sent the corrected visible
fields to the existing map-unlock-dev session, using its saved points (969 in
scene 3). It changed no saved progression. The user then confirmed that the
waypoint/statue/domain icons appeared. The permanent waypoint-visible-dev JAR
uses the same corrected fields in normal queries and unlock notifications.
This confirmation concerns icon visibility; an actual waypoint teleport was
not part of this test.
