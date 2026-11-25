# Required friend, profile, and command-chat protocols for 3.8

The previous unlock patch sent populated open-state maps, but the live client
also sent GetPlayerFriendListReq=6778, GetPlayerSocialDetailReq=7683 and
PullRecentChatReq=2847 which were still unhandled. A client UI click produced
a null reference inside PIHPANPKGDK.LBILPHDDKCP, the social-profile manager.
These observations establish missing data dependencies; they do not prove that
every missing gameplay UI is caused by the social messages.

| Request / notification | Native CMDID | Response CMDID |
| --- | ---: | ---: |
| GetPlayerFriendList | 6778 | 7001 |
| GetPlayerSocialDetail | 7683 | 7962 |
| GetPlayerBlacklist | 6821 | 20866 |
| GetPlayerAskFriendList | 8173 | 28299 |
| PrivateChat | 27463 | 23802 |
| PrivateChatNotify | 23473 | |
| PullPrivateChat | 22093 | 23233 |
| PullRecentChat | 2847 | 25177 |
| ReadPrivateChat | 9000 | 20800 |

20 top-level messages are generated from native read/write recovery. The
changed nested ChatInfo.SystemHint is also regenerated. Reused ProfilePicture,
Birthday, SocialShowAvatarInfo and enum dependencies pass the recursive wire
checker: 7 message pairs and 10 enum checks, no conflicts. Optional pagination
fields without established semantics retain native names and are ignored.

Additional reviewed bindings:

- AOKCKIDKDLI.HCKBEBPDHPJ is the client-consumed friend list, tag 8.
  DDKKKDIFBHC.EONMFKNFFML calls getter 0xac11e14 at 0xb889200. The getter reads
  offset 0x20. The list is processed and passed to PIHPANPKGDK at
  0xb8893d4 and 0xb88940c. The other list is not populated by the server.
- ChatInfo sender EEKAENDGHIG is tag 12. Recipient CMADDJNODOK is tag 5:
  KBIFPDNBDDC.AENMNHINDHH at 0xc2e04f0 compares the sender with the local
  player UID, then returns getter 0xcbaca14 (offset 0x30) for self-sent
  messages, otherwise the sender. The remaining numeric MJBOMEAKHGO is the
  sequence at tag 2; time is independently identified at tag 3.
- Preserve oneof content: request text/icon tags 3/15; notification ChatInfo
  text/icon/system-hint tags 161/1892/597. SystemHint.type uses tag 1.
- Non-field SystemHintType constants are retained solely for Java compatibility
  with deferred legacy group-chat code; that legacy packet remains blocked.

Server NPC UID comes from GameConstants.SERVER_CONSOLE_UID (99), using the
existing serverAccount configuration. The friend appears in the friend list,
and the profile handler answers for both real players and this virtual contact.
Private chat still uses the existing CommandMap and PermissionHandler. No
wildcard or extra account permissions are granted. Chat acknowledgement, read
receipt, and history responses preserve request sequence IDs.

The final packaged integration fixture exercises real private-chat handling,
ChatSystem, CommandMap, UnlockAllCommand, native result notifications, history,
and permission denial against isolated player/server boundaries. It never
opens real database or network connections. Actual client UI and teleport
validation after restart remain pending.

Evidence and reproducible exporters: build/game-login-diagnostics/
recover_social_protocol.py, analyze_social_bindings.py, export_social_protocol.py,
social-protocol/, SocialSmoke.java and final-SocialSmoke.log.
