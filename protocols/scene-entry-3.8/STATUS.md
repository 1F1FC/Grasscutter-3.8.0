# 入场景核心消息：验证范围

本批包含 PlayerDataNotify=1368、PlayerStoreNotify=9527、AvatarDataNotify=1049、PlayerEnterSceneNotify=29579，以及 AvatarTeam、AvatarRenameInfo 两个依赖。

字段号来自已验证的 3.8 原生读写函数。消息语义包含结构和字段身份推断，依据和未映射项保留在 build/game-login-diagnostics/scene-protocol/ 下。恢复器按真实存在的读写方向处理，并补充枚举及双向集合方法支持；选出的 67 个消息没有剩余字段编号缺口。

root 消息可用别名来自已有跨消息字段对应、唯一依赖角色以及明确的 native 标识。四个核心通知的嵌套依赖中，23 组沿相同字段号递归检查、3 组枚举数值检查通过。发现 AvatarTeam 与 AvatarRenameInfo 字段号改变，已单独再生；AvatarInfo、Item、PropValue、Vector 等通过线格式兼容检查的依赖继续复用现有类。原参考 descriptor 仅作为本地既有 Java 类型的描述，用于验证兼容，未拿其旧编号替代根消息的原生编号。

当前没有确认含义的可选字段保留 native 名称，发送构造器不填充它们；包括两组衣装/风之翼 ID 列表和入场景通知部分标志、原因及世界类型。首次进入必需的 scene_id、pos、type、target_uid、enter_scene_token 均有明确映射。

Protocol38 仅允许已经迁移的出站消息，其他旧编号暂缓发送，防止客户端将旧编号解为 3.8 中的其他消息。活动、家园等业务状态仍保留，暂不下发其旧版通知。

后续握手修复：真实客户端在 2026-11-24 01:23:57 发送 5278，服务端此前缺少处理而停在七元素加载条。已补入以下链路，所有编号与字段来自同一 3.8 注册工厂及原生读写函数，名称依照已观察的请求顺序、客户端处理模块及消息结构对应；后续阶段还需实机验证。

| 阶段 | 请求编号 | 响应编号 |
| --- | --- | --- |
| EnterSceneReady | 5278 | 2617 |
| SceneInitFinish | 7816 | 3421 |
| EnterSceneDone | 26954 | 24008 |
| PostEnterScene | 2092 | 7535 |

EnterScenePeerNotify=23361，SceneEntityAppearNotify=26401。同时补入场景玩家、队伍、世界属性、队伍实体、服务端和场景时间、主机玩家等本次入场景所需消息，使用 Protocol38 白名单允许已迁移的出站编号。角色创建后的数据继续保留，账号和 RSA 校验不变。

根消息及必要依赖现在共 34 个 .proto。113 组嵌套消息结构、15 组枚举数值检查通过；发现字段号变化的依赖已单独再生。对于原有空的 avatar/weapon ability info 字段及语义未确认的 SceneTeamAvatar 布尔标志，保留原生字段但暂不填充，避免猜测对应关系。它们的实际影响仍需进入场景后观察。

处理器校验当前场景 Token，并用请求的 PacketHead 序号构造响应。重复的初始化完成/入场景完成请求只重发响应，避免重复初始化或生成实体。冲突的旧 BlessingGetFriendPicListReq 编号已禁用，活动接口继续暂缓。

新 JAR 的 59 项握手集成及 descriptor/dependency 链接检查通过，其中实际调用 EnterSceneReady 处理器验证原生请求、Peer 通知、响应 Token 和序号，并验证过期 Token 与重复阶段请求。离线检查不能代替真实客户端加载；当前仍等待重启后的实机结果。

metadata slot 字符串探测因表基址来源未建立而被弃用，其结果在 handshake-literals.json 中明确标记为 discarded，没有用于本批协议别名或编号判断。

复现脚本：build/game-login-diagnostics/recover_scene_entry_protocol.py、analyze_scene_bindings.py、export_scene_entry_core.py。生成 Java 使用 protoc 3.18.1，并通过 descriptor_set_in 引用本地既有依赖，源文件均保留在本目录。
