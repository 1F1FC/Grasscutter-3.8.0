# 移动保存、祈愿和商城购买

产物：grasscutter-1.6.3-game3.8.0-transactions-movement-fix-dev.jar。

## 根因与修复

日志持续出现未处理的原生移动包 3369 和购买包 6369。旧的请求处理器使用其他版本
的 opcode，未进入实际处理逻辑。抽卡页面查询已迁移，但实际抽卡请求/结果未迁移。

- 移动：接入原生 CombatInvocationsNotify 3369、CombatInvokeEntry 和 EntityMoveInfo。
  角色正常走动后，EntityAvatar.move 更新其引用的 Player.position/rotation；
  下线时原有保存流程可保存最新位置。非法浮点坐标和他人角色移动不用于更新存档。
  本次不删除任务的必要回退机制，也不改变退出秘境时的场景恢复行为。
- 祈愿：DoGachaReq 21900 / DoGachaRsp 6637，包含原生结果、转化物、星尘/星辉
  子消息。单抽、十连和失败均保留请求序号；抽卡后保存玩家及保底状态。
  保留原有 doPulls 的公开 void 接口，供旧插件和服务端调用。
- 商城：BuyGoodsReq 6369 / BuyGoodsRsp 5834。使用服务端商品数据计算价格与发货；
  返回本次购买数、权威商品、累计限购状态。数量、价格、库存容量、等级、时间和
  前置商品不满足时均回复明确错误。重复货币费用先合并再扣款，避免错误计费。
  修正刷新时间 0 被误当作过期的问题，让永久限购正常保留。
- 同步：迁移 StoreItemChangeNotify 22786、StoreItemDelNotify 8965、
  PlayerPropNotify 27994、AvatarAddNotify 6054，支持购买/抽卡后即时同步背包、
  货币和新增角色。

移动包中的受击、动画等尚未核验的内部数据只作原样转发，不用旧版内部字段解码，
以免启用移动外层后把其他战斗数据当成错误结构解析。本版不宣称完整战斗伤害兼容。
已有的 /time、场景锁修复和清夏乐园详情保留。

## 验证范围

协议由 supplied 3.8 客户端字段恢复记录生成，见：
build/game-login-diagnostics/transaction-native-proof.json、
protocols/transactions-3.8/ 和 export_transaction_protocol.py。

CommerceMovementSmoke 使用原始 protobuf 请求经真实分发器执行，验证：
最新移动写入玩家位置和保存输入、原样转发、非法坐标、权威购买价格和发货、
连续购买/永久限购/缺钱等失败回包、单抽/十连/缺少卡池或货币、请求序号和同步包。
数据库、网络和物品发货 IO 用测试替身隔离；测试不写入正在运行账号的数据。

离线测试不能代替真实客户端购买、抽卡与下线重登。任务不自动重启服务端。
最终 Java 17 编译和 18 组回归均通过，共 1148 项去重离线检查，其中本次专项 97 项。
JAR 完整性与 start.cmd -version 检查通过，两个启动脚本已切换。
旧 JAR 保留，脚本备份：
build/game-login-diagnostics/transactions-movement-backup-20261125-133947/。
构建校验报告：build/game-login-diagnostics/transactions-movement-artifact.json。
