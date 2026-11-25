# Party editing protocol and acknowledgement for client 3.8

The user reported a persistent yellow loading indicator after replacing a
character in party setup. The running waypoint-visible-dev log received native
request 25528 (CPBOLEAPHME) without a handler. The server still registered the
old setup request ID and blocked its unmigrated response/update notifications.

| Message | Native type | CMDID | Native fields |
| --- | --- | ---: | --- |
| SetUpAvatarTeamReq | CPBOLEAPHME | 25528 | team 1, ordered uint64 GUID list 7, selected GUID 10 |
| SetUpAvatarTeamRsp | CGOIJJCBLGL | 6409 | GUID list 5, selected GUID 10, retcode 12, team 13 |
| AvatarTeamUpdateNotify | HPINPCGGCKE | 22294 | temporary GUID list 1, team map 4 |
| AvatarTeam | IDIGIBINAMD | 0 | name 12, GUID list 15 |

All four messages have native read/write codec agreement, cross-architecture
confirmation and no unresolved fields. AvatarTeam was already migrated for
login; its generated party schema matches that existing native layout.
The exporter includes it explicitly instead of comparing against an obsolete
reference schema's field numbers. No unrelated packet guard was disabled.

Independent client-side semantic evidence:

- Native request 25528 was observed at the moment of party editing and was
  unhandled in the server log.
- BKPDJFHAPGP.LJBDEHLBGOB at 0x976ff8c constructs CPBOLEAPHME. It writes the
  supplied team ID through 0xb2dcbf8, selected avatar GUID through 0xb2dcbcc,
  appends the requested list, and dispatches the request at 0x97700b0.
  A static scan of direct AArch64 BL calls found the two setters in this sender.
- DDKKKDIFBHC.KGAKBNMBCDK at 0xb87ce48 consumes CGOIJJCBLGL, tests its
  retcode through 0xada0348 and invokes the UI continuation at 0xb87d008.
  This ties the response to completion of party editing, beyond a wire shape.
- DDKKKDIFBHC.FHMHBGBOABE at 0xb87c348 consumes HPINPCGGCKE. It updates the
  temporary list and enumerates the map whose values are IDIGIBINAMD, updating
  the party presets. Its dependencies match the login AvatarTeam schema.

The request handler now passes the client's selected GUID and sequence ID into
the existing TeamManager. Valid edits rebuild active entities through the
established code, select the requested valid character, save changed player
state, send the preset notification, and only then construct the success
response. This avoids serializing the removed character's GUID before the
entity update. Editing an inactive preset does not replace live entities.
Duplicate requests are still acknowledged without unnecessary player saves.
Invalid size/preset/ownership/duplicates/selection/co-op inputs receive a native
failure response with the matching sequence and leave the team intact.

PartyEditSmoke executes the real handler, TeamManager, EntityAvatar constructor,
Scene entity replacement and packet constructors. It isolates player/avatar
database saves and session sends, and supplies synthetic avatar fixtures.
It checks numeric native fields and a 64-bit GUID with its sign bit set.
The previous JAR fails the handler regression; the new JAR passes. These tests
do not establish a live client UI result; restart and client confirmation are
still required. Other team operations (switching presets, multiplayer editing,
renaming or field character switching) retain their existing implementation
and are outside this focused setup-edit migration.

Evidence: build/game-login-diagnostics/party-protocol/, recover/analyze/export
party scripts, inspect_party_evidence.py, PartyEditSmoke.java and its logs.
