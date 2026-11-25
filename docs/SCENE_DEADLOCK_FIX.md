# Scene transfer deadlock fix — 2026-11-25

Build: grasscutter-1.6.3-game3.8.0-scene-deadlock-fix-dev.jar

## Confirmed live cause

The running interior-fix process was alive and still bound to UDP 22102.
A Java thread dump explicitly reported one Java-level deadlock:

| Thread | Owns | Waits for |
| --- | --- | --- |
| Timer-0, World.onTick -> Scene.addEntities | World.scenes synchronized map | Scene monitor |
| defaultEventLoop-2-1, PersonalSceneJump -> Scene.removePlayer -> World.deregisterScene | Scene monitor | World.scenes synchronized map |

The network request thread stopped inside the scene transfer. The world timer
also stopped, and logout/reconnect work queued behind these locks. This explains
why the process stayed present while the client repeatedly attempted reconnects.

Captured evidence is in:
build/game-login-diagnostics/reconnect-threads-27828.txt

The previous entrance tests used a captured World transfer boundary and did not
exercise the live timer / scene-removal concurrency. They therefore missed this
existing registry/scene lock inversion when the newly enabled entrance path
began using the real transfer pipeline.

## Repair

World takes a short snapshot of its synchronized scene registry and releases
the registry monitor before invoking scene callbacks. Tick, group-save and
pause propagation all use this rule. The synchronized registry and Scene
entity locks remain in place; persistence and scene removal are preserved.

## Verification

- The previous interior-fix JAR reproduces the same lock cycle under a
  deterministic two-thread test, confirmed by ThreadMXBean.
- The repaired JAR completes 30 repetitions of that tick / leave race.
- Tests invoke actual World iteration, actual synchronized Scene.addEntities
  and actual World.deregisterScene, using controllable scene callbacks and
  isolated script/group-save IO. Scene remains final and is not changed for tests.
- Snapshot mutation, next-generation scene processing, save, pause/resume,
  empty-world and empty-scene behavior are also checked.
- All prior 784 checks plus 11 new checks pass (795 total). All test classes
  were freshly compiled against the repaired artifact.
- Java 17 offline Gradle JAR build and launcher version probe pass.

This is not a live client retest of the repaired server. The frozen old process
was not automatically restarted. It must be closed and replaced by launching
the updated start.cmd; client reconnect attempts cannot release a Java deadlock.

Both start.cmd and start_config.cmd select the repaired JAR. Older artifacts
and launcher backups are retained. Artifact hash, size, backup location and
verification records are in build/game-login-diagnostics/scene-deadlock-artifact.json.
Full regression results are in build/game-login-diagnostics/deadlock-regressions.json.
