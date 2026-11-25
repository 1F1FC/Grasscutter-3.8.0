# 3.8 feature UI and field character switching repair

Build: grasscutter-1.6.3-game3.8.0-ui-fix-dev.jar (2026-11-25).

## Protocol changes

| Operation | Native type | CMDID |
| --- | --- | ---: |
| GetGachaInfoReq / Rsp | LNDPGOENBCB / OOINJEACLDN | 26081 / 25155 |
| GetShopmallDataReq / Rsp | GNIMBNEPAFL / OFAMJLKHGAN | 27243 / 3647 |
| GetShopReq / Rsp | NBMDIDGFLOA / MAEJGBHJLOK | 6437 / 8022 |
| ActivityScheduleInfoNotify | MJHHHMKDKIN | 26731 |
| GetActivityInfoReq / Rsp | AEJHMPJJFKL / AEGFLKDADJG | 27661 / 6356 |
| ActivityInfoNotify | MAOBLGCJPCH | 28277 |
| ChangeAvatarReq / Rsp | NJIJKGKNMPI / DICCJOLKAHH | 7895 / 20488 |

The former request IDs were 3.7 IDs, and feature responses were excluded by the
3.8 outgoing compatibility guard. This repair migrates UI bootstrap requests,
response envelopes, wish banners, shop goods and schedule entries. Request
sequence numbers are retained. Unrelated legacy packets remain deferred.

Field switching uses GUID tag 3 and acknowledges through native response 20488.
The real TeamManager changes and persists the selected entity before replying.
Repeated selections receive an acknowledgement; missing/dead team members receive
failure responses without modifying the active character.

## Data corrections

- The supplied banner file enabled all 175 historical banners, including 4.x/5.x
  prefabs and items. The active file now selects its existing three 3.8.2 banners,
  Standard Wish and Beginner's Banner. Their original pools and weights are kept.
- All six activity entries previously declared MUSIC_GAME (2202) and reused
  schedule 5072001. Types now match the supplied 3.8 native enum and resource
  activity IDs. Distinct local development schedule IDs use activityId*1000+1;
  these are local schedule identifiers, not official live schedule claims.
- Config dates 1900/2999 overflowed signed Unix seconds, turning the begin date
  into a future date. DateHelper now clamps unbounded dates into the supported
  0..2147483647 range and leaves ordinary timestamps unchanged.
- Original runtime/default JSON files and startup scripts are retained in
  build/game-login-diagnostics/feature-ui-backup/. Previous JARs are retained.

## Evidence and validation

Evidence is recovered from the user's exact 3.8 ARM64/Windows client material.
The feature-ui-protocol directory under build/game-login-diagnostics stores
recovered fields, consumers/senders, generic method reference resolution and
schema bindings. The native generic request send at 0xb504270 identifies wish
request 26081. The response passes decoded banners into the Gacha UI. The shop
category response consumer explicitly opens MallPage. Native price handling at
0xc15d134 distinguishes item 201 (hcoin), 202 (scoin), 203 (mcoin). The final
schemas use hcoin tag 10 and scoin tag 11.

FeatureUiSmoke exercises production handlers, packet constructors, TeamManager
and Scene entity replacement while isolating database and network writes. It
loads the actual active banner, shop and activity JSON. The preceding party-edit
JAR fails the native wish-handler regression. The new build passes 84 feature
checks and the existing 368 party/map/teleport/chat/element/scene checks: 452 total.
Detailed logs and artifact integrity are in build/game-login-diagnostics/feature-ui-*.

The activity adapter emits verified common UI bootstrap fields and watcher
progress. Event-specific oneof details/minigame gameplay and unmigrated wish
execution/purchase/inventory protocols are outside this UI-entry repair. Existing
quest/open-state unlock conditions are preserved. Offline tests do not establish
a live client UI result; restart with start.cmd and log in again to validate the
four reported interactions in the client.

Both start.cmd and start_config.cmd point to the new JAR. A normal server restart
is left to the user so the current game session is not interrupted.
