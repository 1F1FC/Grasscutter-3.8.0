# 3.8 进门后的必要消息

此补丁仅覆盖心跳、角色创建通知、角色创建请求和响应。它不代表完整的场景或游戏协议迁移。

2026-11-24 的真实日志确认 GetPlayerTokenReq/Rsp（6929/7187）和 PlayerLoginReq/Rsp（4356/6011）已完成收发。之后旧服务端发送 138 作为创建角色通知，客户端每十秒发送无法识别的 24845，直到连接超时。

此次使用已核验的 3.8 ARM64 原生读写函数、Win64 同名字段和注册编号恢复五个消息；没有借用旧版字段编号。

| 消息 | 原生类型 | 3.8 编号 |
| --- | --- | --- |
| PingReq | BLHGIKAHJPJ | 24845 |
| PingRsp | HPAFONJEBHE | 24404 |
| DoSetPlayerBornDataNotify | KIDHOAPBPLE | 8641 |
| SetPlayerBornDataReq | KAPDICDLNAB | 282 |
| SetPlayerBornDataRsp | EKGGHNAMOFN | 5103 |

PingReq 的 seq 来自发送函数的显式序号参数；client_time 来自时间辅助函数。依据位于 build/game-login-diagnostics/initial-protocol/heartbeat-writers.asm。心跳响应回显两个字段。24845/24404 的请求写入和响应读取分别是客户端可用的原生方向。

角色创建请求的 avatar_id、nick_name 依据同名原生字段跨消息的语义对应，字段号分别为 2、14。空通知的客户端处理函数为 0xb8811e4，与角色创建响应处理函数 0xb8814a4 位于同一模块；后者检查 retcode 132（昵称相关错误）及成功分支。名称仍含静态语义推断，应以真实客户端后续结果进一步验证。

旧版 EnterSceneReadyRsp=282、FinishLanternProjectionRsp=8641 与本补丁冲突，暂设为 -1，阻止发送含义错误的消息。EnterSceneReadyRsp 属于未来入场景需要迁移的消息，不能据此版本宣称已经能够完整进入世界。

移除了 PlayerLoginReq 处理末尾向客户端发送空 TakeAchievementRewardReq 的旧逻辑；该客户端请求不属于服务端登录响应。

复现：运行 build/game-login-diagnostics/recover_initial_game_protocol.py 可将恢复结果写入独立诊断目录，不覆盖用户原始恢复产物。使用 protoc 3.18.1 从本目录的五个 .proto 生成对应 Java 类。

构建与离线检查、真实客户端验证状态见 SDK_LOGIN_FIX_STATUS.md 的最新记录。
