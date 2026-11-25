# Grasscutter 3.8.0 登录协议集成版

## 本次集成范围

基于官方 v1.6.3 历史源码，本地分支 game-3.8.0。
已将提供的 11 个登录协议 Java 类接入现有服务端，并将四个登录包号更新为：

| 消息 | 3.8 CMDID |
|---|---:|
| GetPlayerTokenReq | 6929 |
| GetPlayerTokenRsp | 7187 |
| PlayerLoginReq | 4356 |
| PlayerLoginRsp | 6011 |

**这是登录协议开发集成版，尚不是完整可游玩的 3.8 服务端。其他游戏协议和包号仍有上游 3.7 基线；未完成客户端登录、进场景和游戏操作验证。**

## 源码与兼容处理

- 协议源文件：protocols/login-3.8，共 11 个 proto。
- 生成代码：src/generated/main/java/emu/grasscutter/net/proto，仍由 protoc 3.18.1 生成，没有添加空 getter/setter。
- 集成别名和证据说明：protocols/login-3.8/integration-bindings.json。
- 将 protobuf 符号命名空间调整为空，保留 Java 包名 emu.grasscutter.net.proto，解决旧 RegionInfo/调度描述符引用全局消息名时的链接问题。
- 11 个消息、166 个字段的编号、类型、容器和 oneof 结构与输入一致；验证记录为 build/login-wire-integration-validation.json。
- 保留账号认证、Token 校验、RSA 随机密钥与签名交换逻辑，没有为绕过编译而关闭认证。
- 登录响应采用已识别的 3.8 字段，不把未识别的旧版 game_biz、版本后缀、平台、客户端随机字符串等元数据写入猜测的 3.8 字段。
- seed 字段的语义和部分通用调度字段别名仍依赖结构对应，证据等级已在 JSON 中区分；编译和离线测试不代表这些推断全部完成客户端业务验证。
- 修复 PlayerLoginRsp 的 GAME_ONLY 区域缓存变量遮蔽问题。

## JAR 与启动

构建产物：grasscutter-1.6.3-game3.8.0-login-dev.jar。

Windows 启动入口为 start.cmd，配置位于 start_config.cmd：

~~~powershell
Set-Location K:/Grasscutter
.\start.cmd -version
.\start.cmd
~~~

脚本默认使用已安装的 Microsoft JDK 17，也支持用 JAVA17_HOME 指定其他 JDK 17 目录。JVM 参数默认为 -Xms512m -Xmx4g。
脚本已同步新的 JAR 文件名，可从其他目录调用；参数和退出码会传递，默认不自动修改系统代理或启动/关闭 MongoDB。

正常游戏服务仍需配套资源和 MongoDB。仓库未自动混入其他游戏版本的资源；资源缺失时，正常启动会明确报错。-version 不要求先准备资源或数据库。

## 重新构建

~~~powershell
Set-Location K:/Grasscutter
$env:JAVA_HOME = 'C:/Program Files/Microsoft/jdk-17.0.19.10-hotspot'
$env:Path = $env:JAVA_HOME + '/bin;' + $env:Path
$env:GRADLE_USER_HOME = Join-Path $env:USERPROFILE '.gradle'
.\gradlew.bat --no-daemon jar -PskipHandbook
~~~

重新生成登录协议时，使用 protoc 3.18.1，仅处理 protocols/login-3.8 内的 11 个文件，并输出到 src/generated/main/java；不要清空整个 src/generated 目录。

## 备份与验证

本次替换前的 11 个生成类、包号表、响应类、构建和启动配置已备份至：

K:/Grasscutter/build/integration-backup-20261123-2140

备份内 manifest.json 记录各文件原始哈希；旧的 grasscutter-1.6.3-game3.8.0-dev.jar 也继续保留。

构建、打包后协议测试和启动脚本检查的最终结果见仓库内 INTEGRATION_3.8_STATUS.md。

更新日期：2026-11-23。
