# 3.8 加载安全修复

部署后续版本见 [清夏乐园入口与详情修复](PENUMBRA_UI_FIX.md)：该版本只恢复具备
原生详情的活动 2023，其余未实现活动继续保留本页说明的保护。

本次报告：进门加载停在岩元素图标中部，随后提示未知错误 `-1-4308`。

## 诊断依据

2026-11-25 03:33 的服务端已完成 SceneInitFinish / EnterSceneDone；客户端
03:33:47 已记录 LoadEntity 0.9、AllEntityReady、ShaderWarmUpReady，随后在
`LPOIEFJKLPO.BindRedPoints` 调用链发生 NullReferenceException。
服务端线程快照没有再次出现之前已修复的 World/Scene 锁反转。
错误码本身不作为所有同类错误的通用诊断依据。

本地 3.8 原生代码确认：活动类型 3202（配置活动 5141）的红点处理函数
`NILDFDPLHKO.NKEBIBHGBMF` 对不存在的活动安全返回；对已存在但缺少
CharAmusementInfo（oneof tag 485）的活动直接解引用。之前修正 activity_type
到 tag 9 后，该活动终于被客户端正确找到，也暴露了缺少详情的错误。

证据：

- `build/game-login-diagnostics/loading-redpoint-crash.asm`
- `build/game-login-diagnostics/loading-threads-25564.txt`
- `build/game-login-diagnostics/activity-type-native-proof.json`

## 本次改动

- 在 ActivityProtocol38 中建立原生详情支持白名单。当前编码器只实现公共头，
  没有完整的活动详情编码器，因此白名单暂为空。
- ActivityManager 在加载配置时跳过未支持的类型，不将其加入登录活动列表、
  查询列表或玩家活动初始化。配置重载同样移除旧的未支持运行时条目。
- 不修改 `data/ActivityConfig.json`、默认配置、数据库、背包、角色或任务进度；
  已保存的快速体验状态保留。
- 保留正确的 activity_type tag 9，以及前一版本的 World/Scene 死锁修复。

这是恢复加载的保护措施，不代表完整实现活动。当前六个未实现的活动卡片
暂不下发，包含清夏乐园大秘境；活动详情及玩法完成并验证后才能加入白名单。
仅设置活动日期、重新启用配置或填充一个空详情并不能证明活动可用。

## 验证

`ActivityLoadingSafetySmoke` 使用真实配置、活动资源、生产加载方法及玩家管理器
构造函数测试；UID 陷阱会在试图访问玩家数据库前立即失败。
旧版本作为反例，确认其会注册六个公共头活动，并缺少类型 3202 的详情字段。
新版本验证登录列表、旧客户端 ID 查询、快速体验拒绝、重载清理和配置字节保留。

回归脚本：`build/game-login-diagnostics/run_loading_safety_regressions.py`。
结果：`build/game-login-diagnostics/loading-safety-regressions.json`。
15 组回归均通过，共 868 项独立离线检查（新增 52 项，既有 816 项）。
Java 17 编译、JAR 完整性和 `start.cmd -version` 检查均通过。
离线测试不能替代客户端重启后的实际加载验证。

## 产物

`grasscutter-1.6.3-game3.8.0-loading-safety-fix-dev.jar`

`start.cmd` 和 `start_config.cmd` 已指向此 JAR；旧 JAR 保留。
脚本备份：`build/game-login-diagnostics/loading-safety-backup-20261125-035159/`。
产物校验报告：`build/game-login-diagnostics/loading-safety-artifact.json`。
本次不自动停止或重启正在运行的服务端。
