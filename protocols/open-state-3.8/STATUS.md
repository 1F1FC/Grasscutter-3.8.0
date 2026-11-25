# Open states for 3.8

**Superseded:** the message identities below were incorrect. The native map
codecs were valid, but these are entity-state consumers rather than functional
UI switches. Do not use 8740/23838 for OpenState notifications. Corrected native
identities, generated schemas and independent feature-predicate evidence are in
`../map-unlock-3.8/STATUS.md` (3472/27035, both map tag 14). This file retains the
historical analysis only.

- Update: native `KNLHOPBPIAD`, CMDID 8740, `MOHBDLDAFAC` map tag 10.
- Change: native `OKBMMENLHNJ`, CMDID 23838, same map identity at tag 14.
- Both maps are `uint32 -> uint32`; native read/write codec evidence agrees and
  the tags were independently confirmed across ARM64 and Windows clients.
- Client callbacks `JANGGPACHHO.MKCDNOGFOBM` and `MJHMCGCNFLJ` respectively
  replace and merge the open-state dictionary at offset 0x40.
- Recovery: `build/game-login-diagnostics/recover_unlock_protocol.py` and
  `unlock-protocol/focused-recovery-summary.json`.
- `unlockall` replays all nonblacklisted functional states, saves actual changes,
  and preserves previously nonzero values. It does not unlock map waypoints.
