# Activity type lookup correction — 2026-11-25

Superseded for deployment by [the loading safety repair](LOADING_SAFETY_FIX.md):
native type correction exposed missing-detail crashes, so incomplete activities
are now excluded from the runtime catalogue until full detail support exists.

Build: grasscutter-1.6.3-game3.8.0-activity-type-fix-dev.jar

## Confirmed protocol defect

The native 3.8 activity lookup does not read tag 1511 as activity_type.
The UI bootstrap schema previously placed it there, so Java could decode its
own packet while the client's lookup by type still failed.

Native evidence from the supplied fingerprint-checked client:

- Penumbra helper NKFJFOIOKEJ.LJJMKJIEJKL, RVA 0xb2741fc, looks up type 3800.
- OEKLJJGDHIH.LEHNCKCDHNB, RVA 0xb51e7b4, compares types using ANIPCMAPHJJ.
- ANIPCMAPHJJ, RVA 0xcc1c9d8, reads MCMKCLANKDD.GGPKENKOAAM at offset 0x98.
- Native codec recovery places GGPKENKOAAM at protobuf tag 9.

FeatureActivityInfo.activity_type is now tag 9. Both query responses and
activity notifications use the shared corrected encoder. Tag 1511 is no
longer populated with a type value. Activity identity, dates, watchers and
persisted quick-open state are preserved.

The previous JAR reproduces this failure: activity 2023 exists in its query
response, but a client-style lookup of tag 9 for type 3800 finds nothing.
The new test uses the binary-verified field oracle rather than relying only
on the server's own generated protobuf decoder.

## Support boundary

This correction is not a complete implementation of the 3.8 Penumbra event.
The server currently has activity-list/bootstrap support and the quick-open
entry quest, but does not have a specialized Penumbra activity handler, its
full detail payload, challenge-stage state, or the four minigame flows and
settlement logic. ActivityInfo's native Penumbra detail oneof is tag 948;
the bootstrap subset does not emit it. Those missing implementations can
still make related options unavailable after this field correction.

The event configuration is not expired at the investigation date. No date
extension, fake stage completion, fabricated score or synthetic reward is
used to disguise missing gameplay support.

Evidence: build/game-login-diagnostics/activity-type-native-proof.json.
Old-packet reproduction: activity-type-baseline-reproduction.log.
Regression results: activity-type-regressions.json.
Artifact/launcher verification: activity-type-artifact.json.
All diagnostics above are in build/game-login-diagnostics.
