# 清夏乐园活动入口与详情协议修复

本版产物：grasscutter-1.6.3-game3.8.0-penumbra-ui-fix-dev.jar。

## 恢复范围

恢复配置活动 2023、类型 3800 的登录日程、详情查询与快速体验状态通知。
不再发送只有公共头的活动：原生详情 oneof 948 包含探索、飞迸湍流、飞行挑战、
战斗挑战和桌面游戏对应的五个分支，四种小游戏共有 4/4/4/8 个真实关卡。
这里提供的是详情和状态同步，尚未完成四种小游戏的完整开局、执行及结算链路。
其余五个未实现活动继续排除，避免类型 3202 缺少详情再次阻断登录。

## 修正内容

- 公共活动类型沿用已验证的 tag 9；详情使用 tag 948。
- 满足条件列表使用 tag 3；原生客户端把此列表写入自己的条件 HashSet。
- 首日时间使用 tag 1479，供客户端按开放天数计算状态。
- 原永久活动使用 1900 年起点，导致第 38 天条件也被满足。活动 2023 新增
  fixedOpenDay=8：对应资源的最后一档开放日，让服务端与客户端统一停留在活动
  第 8 天。该值可编辑，设为 0 恢复原日历；不会自动完成任何前置任务。
- 首次状态使用真实关卡 ID，不伪造分数、通关或领奖记录；查询保留已有原生状态。
- 对旧的空详情和不识别的详情执行只读兼容，不在查询时保存、覆盖或清空旧数据。
- 运行时补齐旧 Server/ActivityCondGroups.json 中缺失的条件组 202301。
  使用原始字符串条件定义计算 43 项真实条件，防止旧枚举解析时把不识别的前置
  条件丢弃后误判为完成。快速体验仅影响数据中明确允许快速体验的前置条件。
- 快速体验仍接受配置的真实任务 40112；成功后通知与重新查询均发送玩家自身的
  完整原生详情和接受状态，不重置已完成任务。

## 数据和原生依据

资源提交：DimbreathBot/AnimeGameData，
6b5b54aa48e0158350cd82d0732d1667140dd860，
OSRELWin3.8.0_R15939604_S15665320_D15939604。
新增默认定义位于 src/main/resources/defaults/data/PenumbraActivity38.json。
源表、逐文件 SHA256 和提交信息保存在 build/game-login-diagnostics/penumbra-resources38/。
用户 ActivityConfig.json 仅为活动 2023 增加上述 fixedOpenDay 字段，原文件备份在
build/game-login-diagnostics/penumbra-timeline-config-backup/。不改写任务、背包或数据库。

原生证据位于 build/game-login-diagnostics/：

- penumbra-detail-native-proof.json：11 个详情消息的全部字段读写对应关系。
- penumbra-detail-callers.json、penumbra-game-binding.asm：四个分支与真实表的绑定。
  tag 10=TargetShooting，tag 15=FlightGear，tag 9=BladeDance，tag 4=ShuffleBoard。
- penumbra-common-accessors.asm：GCFHBEDOICG 读取 FFELALNLHAE，即 tag 1479。
- activity-info-ingestion.asm、activity-condition-cache-update.asm：通知读取偏移 0x40
  的 GKLGKLIBDLC（tag 3），传入 IKJNPPMLNLI 的第二个数据参数；该参数用于清空
  并重新填充客户端满足条件的 HashSet。

## 验证与边界

回归入口：build/game-login-diagnostics/run_penumbra_regressions.py。
结果：build/game-login-diagnostics/penumbra-ui-regressions.json。
最终构建通过 16 组回归，共 936 项去重离线检查，其中 PenumbraUiSmoke 为 70 项。
Java 17 编译、JAR 完整性与 start.cmd -version 均通过。
产物校验报告：build/game-login-diagnostics/penumbra-ui-artifact.json。
两个启动脚本已切换；原脚本备份位于
build/game-login-diagnostics/penumbra-ui-backup-20261125-054951/，旧 JAR 保留。
覆盖真实配置加载、65 个 watcher 初始化、五分支/20 关卡的原始数据包、前置条件、
只读旧数据兼容、快速体验，以及全部既有角色/场景/装备/商城等离线回归。

这不等于已经通过客户端实机验证，也不代表全部小游戏和活动奖励可正常完成。
启动脚本切换后，须完整退出客户端并正常重启旧服务端，再验证活动按钮、页面、
快速体验和重新登录。此任务不自动结束当前游戏或重启正在运行的服务端。
