# Element command and required 3.8 notifications

The user reported console commands `unlockall @3838` and `se @3838 wind`.
The previous social-dev JAR contains no SetElementCommand implementation; the
source command aliases likewise contain no `se`. The new command is discovered
by the normal @Command scanner and registers `setelement` with alias `se`.
It keeps normal permission checks and only operates on the active Traveler.

| Notification | Native type | CMDID | Reviewed root fields |
| --- | --- | ---: | --- |
| AvatarSkillDepotChangeNotify | ENBEJOCNOMG | 21415 | entity=1, skill map=2, proud list=3, core=4, GUID=7, extra-level map=9, depot=10, talents=11 |
| AvatarFightPropNotify | EPFDPKOLHIO | 23808 | GUID=3, float map=6 |
| AvatarFightPropUpdateNotify | BNAIAJDOADI | 21021 | GUID=10, float map=4 |
| AbilityChangeNotify | CMFEAOIBLOJ | 28853 | block=2, entity=15 |

All root fields have bidirectional native codec evidence and cross-architecture
tag confirmation, with no unresolved fields. AbilityControlBlock and
AbilityEmbryo are reused only after recursive verification (2 message pairs,
no conflicts). No baseline root field numbers were copied to the new schemas.

Fight-map message shapes alone do not distinguish full and partial updates.
The client callbacks independently distinguish them:

- EPFDPKOLHIO is consumed at DDKKKDIFBHC.IHMFPBJPBLG (0xb879790). It finds the
  avatar by GUID, passes the property map to virtual slot with flags true/false
  at 0xb879850–0xb879860, then emits the current-avatar refresh notification.
- BNAIAJDOADI is consumed at DDKKKDIFBHC.NMBDNPGGFIH (0xb8799a4). It first
  passes the map through GEJDBBOBOHH (0xb89cb60) for delta handling, then calls
  the same virtual slot with flags false/true at 0xb879a80–0xb879a98.

`se` uses the existing Avatar.changeElement/setSkillDepotData implementation
and the resource candidate-depot list, rather than guessing a depot number.
It validates the depot's actual element. The current 3.8 command supports
Wind/Rock/Electric/Grass (and Anemo/Geo/Electro/Dendro names). Unsupported or
missing depots and ordinary characters return an explicit failure.

On a real change, both avatar and player are saved. Repeating the existing
element replays the skill-depot, fight-property and ability notifications
without another save, and explicitly reports that it was already selected.

`unlockall` retains its original functional-open-state scope and blacklist.
It now reports newly unlocked and total synchronized counts, and makes clear
that it does not unlock map waypoints or change character elements.
CommandMap diagnostics record only the known command label, source kind and
target UID, not arguments, credentials, account names or chat contents.

The isolated packaged regression executes the exact reported console syntax
through the real CommandMap and Avatar.changeElement. It verifies registration,
state mutation, persistence boundaries, replay, native bytes and negative
cases. Combat-stat calculations and real database/network access are isolated;
this is not proof of an actual client UI change. Client verification requires
the new JAR and an active Traveler.

Evidence: build/game-login-diagnostics/element-protocol/,
recover_element_protocol.py, export_element_protocol.py and
ElementCommandSmoke.java.
