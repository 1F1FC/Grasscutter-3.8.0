# /time 指令

产物：grasscutter-1.6.3-game3.8.0-time-command-fix-dev.jar。

- /time：查看所在世界的当前游戏时间，按 24 小时制 HH:mm 显示。
- /time 18:30：将所在世界的时间调整为 18:30，支持 00:00–23:59。
- 控制台使用 time @UID 18:30 指定在线玩家所在的世界。
- 权限沿用命令框架：player.time，指定其他玩家时额外检查 player.time.others。

调整到更早的时刻会前进到下一天，保留累计任务天数。当前世界的全部玩家会立即
收到游戏时间及场景计时通知；世界主人时间正常保存，并触发游戏时间相关任务检查。
游戏时间的暂停和锁定设置保持原值，显式指令可以移动被锁定的时钟。
非法输入只返回用法，不改变时间或写入数据。

本次同时迁移 PlayerGameTimeNotify：旧 opcode 184 被现有 3.8 协议保护拦截，
修正为原生 GNICKIGLDLC opcode 2132，game_time tag 1、uid tag 5、is_home tag 6。
这覆盖了指令即时同步及登录、周期性时间通知。派蒙时钟的两个调时 RPC 没有在本次
迁移，本文不宣称其 UI 已修复。

原生证据位于 build/game-login-diagnostics/：

- time-clock-binding.asm：DDKKKDIFBHC.PGKFJKCPNBG 调用时间 getter，经
  IGHHJLFHEBH 转换后传给 LevelTimeManager.SetInternalTimeOfDay。
- time-native-getters.asm：三个 getter 对应 GNICKIGLDLC 的原生字段偏移。
- time38-native-proof.json：原生 CMDID 和读写一致的字段编码。

World.setTimeOfDay 使用正确的毫秒/游戏分钟换算，刷新墙钟计时基准，避免旧更新时间
在手动跳时后重复累计。持久化、任务和网络回调位于时间状态锁外，保留此前场景锁修复。

验证：build/game-login-diagnostics/run_time_regressions.py。
专项测试运行真实命令发现和参数解析、World 时间修改、主人保存路径及广播；
只隔离数据库、网络和任务执行 IO，包含午夜、跨日、暂停、锁定、非法输入和权限。
实机显示仍需正常重启服务端后在客户端验证。

最终构建：17 组回归均通过，共 1051 项去重离线检查，其中时间指令专项 115 项。
Java 17 编译、JAR 完整性与 start.cmd -version 检查通过。
两个启动脚本已更新，旧 JAR 保留。脚本备份：
build/game-login-diagnostics/time-command-backup-20261125-130656/。
构建校验报告：build/game-login-diagnostics/time-command-artifact.json。
