# Interior scene entrance fix — 2026-11-25

Artifact: grasscutter-1.6.3-game3.8.0-interior-fix-dev.jar

The previous activity/widget release is retained. Both start.cmd and
start_config.cmd select this build after successful compilation and tests.

## Root cause and native protocol

PersonalSceneJumpReq/Rsp had not been migrated or enabled in Protocol38.
The supplied client sends KHLJFMFBDIM, command 23394, for this entrance path;
the active server log contained unhandled command 23394. Its point_id is tag 6.
The paired response is IMEGLIBPOLL, command 25247: retcode tag 3,
dest_scene_id tag 6, dest_pos tag 12 (the already migrated Vector message).

The mapping is supported by recovered native codecs and the client sender /
response registration in LIDGKBBMOBE:

- ADHOKEOPDGO at 0xac57c48 sends KHLJFMFBDIM.
- DDPGEGHNMAO registers IMEGLIBPOLL.
- JIDALHPEDHB at 0xac57d8c consumes IMEGLIBPOLL.

Recovery/export scripts and raw evidence are under
build/game-login-diagnostics/entrance-protocol and the adjacent
recover_entrance_protocol.py / export_entrance_protocol.py files.

## Behavior

- Resolve each entrance using the player's current scene and requested point.
- Validate the destination scene, position and optional rotation before transfer.
- Use the existing World transfer pipeline and native loading handshake.
- Load tranRot and clone both position and rotation from shared point data.
- Return a sequenced success response only after transfer is accepted.
- Return a sequenced failure response for missing points/resources, unusable
  destinations, invalid coordinates, missing world or refused transfers.

Resource routes covered include Knight Headquarters (3:27 -> 1004 and
1004:1 -> 3), all three tavern entrances/exits (3:30/31/32 -> 1009 and
1009:1/2/3 -> 3), and the church (3:28 -> 1008 and 1008:2 -> 3).

## Verification

Java 17 offline Gradle JAR build passed. All prior 684 checks passed again,
along with 100 new entrance checks (784 total). Tests use actual packet
dispatch, native field decoding, supplied scene/point resources, a captured
World transfer boundary, and the native ready-handshake handlers. Invalid
and cancelled transfers are also covered. This is not live game-client UI
verification or a test of loading every indoor entity/script.

Results: build/game-login-diagnostics/interior-regressions.json.
Artifact SHA256, size, launcher backup and startup-version check are in
build/game-login-diagnostics/interior-artifact.json.

Close the old server, run start.cmd and relogin to use this release.
