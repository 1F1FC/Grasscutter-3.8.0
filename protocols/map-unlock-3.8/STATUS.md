# Functional unlock and map synchronization correction for 3.8

This supersedes the open-state identity in `protocols/open-state-3.8/STATUS.md`.
The previous 8740/23838 pair has a compatible uint32 map shape but is consumed
by an entity-state manager, not the functional UI switch manager. Matching the
wire shape did not establish the intended message identity. Those IDs are now
blocked again; isolated tests of the previous wire layout did not prove that
functional unlock reached the client.

| Message | Native type | CMDID | Native fields |
| --- | --- | ---: | --- |
| OpenStateUpdateNotify | ILOONDEHEJI | 3472 | uint32 map tag 14 |
| OpenStateChangeNotify | JKAILEDHMIC | 27035 | uint32 map tag 14 |
| SetOpenStateReq | FGHFAMCCGLL | 2020 | key 13, value 12 |
| SetOpenStateRsp | KDOGBDDKLDG | 28698 | key 1, value 13, retcode 6 |
| SceneAreaUnlockNotify | GOBINIPLEID | 24185 | scene 3, area list 8 |

All five roots have bidirectional native codec agreement, no unresolved fields
and cross-architecture confirmation. Root fields were regenerated from native
evidence, not copied from the previous protocol. No nested dependencies occur.

Independent semantic evidence:

- `NJIOBDPNKEA.NEMKABODNCG(DIOOMLJPEDO)` at 0x950e120 obtains the current
  player's `JGAGJHGKPNK` at DDKKKDIFBHC offset 0xd0 and calls the enum-aware
  feature predicate. DIOOMLJPEDO contains named OPEN_STATE_GACHA and other
  functional UI constants. The predicate at 0x94a0ce4 reads its uint32/bool map.
- `DDKKKDIFBHC.JODHCCGBKLG(ILOONDEHEJI)` at 0xb8829b0 clears this exact
  feature map at 0xb882a18–0xb882a20. It enumerates the decoded map, converts
  each value to bool (`cmp` / `cset ne`) and invokes the feature setter at
  0xb882b8c–0xb882b9c. This identifies the replacement notification.
- `DDKKKDIFBHC.PLCGOJBJELG(JKAILEDHMIC)` at 0xb882d3c updates that same
  feature map without clearing it. It invokes the feature setter and records
  updated values in the player state. This identifies the change notification.
- `DDKKKDIFBHC.GFCPIHIFGJF(DIOOMLJPEDO,bool)` at 0xb8a4668 constructs
  FGHFAMCCGLL, calls its key/value setters at 0xb8a4704/0xb8a4710 and sends
  it. The setter/native field names link the key/value fields to the response.
  KDOGBDDKLDG is consumed by DDKKKDIFBHC.BPCKFNNBOEE at 0xb8828ac.
- `LIDGKBBMOBE.LBJALLNBLKJ(GOBINIPLEID)` at 0xbfffbdc reads the scene and
  area list, then calls the same area-unlock function used by the map manager.

The existing point query and waypoint unlock identities remain valid. The
waypoint notification now also fills its unhide list at tag 8. (Corrected after
map-unlock-dev: tag 3 is the hide list; see ../teleport-3.8/STATUS.md.)
`unlockall` replays saved map state after enabling functional map UI. The
separate `prop @UID unlockmap all` command persists real loaded points with
teleport coordinates and real resource area IDs; it no longer invents 1–999
area IDs. Map responses filter those historical invented areas without erasing
saved progression. WorldAreaData now accepts both current lower-case field
names and legacy upper-case names; the previous mismatch collapsed all rows
into key zero. Client SetOpenState requests retain sequence IDs and persist
actual changes, with existing condition checks and the blacklist preserved.

Evidence and isolated tests are under `build/game-login-diagnostics/`:
`map-unlock-protocol/`, `map-unlock-runtime.json`, recovery/analyze/export scripts,
and `MapUnlockSmoke.java`. The test loads the actual area and scene-3 point
resources, exercises production progression and handlers, and isolates database,
network and quest-event side effects. Real client UI validation is still needed.
