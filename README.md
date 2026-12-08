# OnlyTP

OnlyTP 是一个面向 Minecraft Forge 服务端的极简传送模组，提供 `/onlytp <target>` 命令，允许任何在线玩家（权限等级 0）把自身传送到另一名玩家所在位置，跨维度同样生效。模组的设计目标只有一个：在不授予 OP 权限的前提下提供一条点对点传送通道。

## 功能特性

| 能力 | 说明 | 实现位置 |
|---|---|---|
| 命令注册 | 在 `RegisterCommandsEvent` 阶段挂载 `/onlytp` 字面量节点 | `OnlyTP.ForgeEvents#registerCommands` |
| 无参调用 | 打印用法提示并返回 1，不产生任何传送副作用 | `OTPCommand#register` 的 `executes` 分支 |
| 单目标传送 | 将执行者传送到目标玩家位置，保留执行者原有朝向 | `OTPCommand#teleportToTarget` |
| 跨维度传送 | 通过 `ServerPlayer#teleportTo` 的维度重载切换目标 `ServerLevel` | 同上 |
| 安全落点 | 在目标脚部向上 0~2 格范围内搜索可用落脚点 | `OTPCommand#findSafePosition` |

## 命令用法

| 命令 | 参数 | 返回值 | 行为 |
|---|---|---|---|
| `/onlytp` | 无 | 1 | 校验执行者为在线玩家后输出 `command.onlytp.usage` 提示 |
| `/onlytp <target>` | `target`，类型为 `EntityArgument.player()` | 1 或 0 | 传送成功返回 1；目标为自身返回 0 并输出 `command.onlytp.self` |

`target` 只接受在线玩家实体，`@p`、`@a` 等选择器由 Brigadier 的 `EntityArgument` 负责解析。当选择器解析出多名玩家时命令会抛出异常而不会执行，因此命令语义始终是单目标、单次传送。

## 权限模型

命令节点通过 `requires(source -> source.hasPermission(PERMISSION_LEVEL))` 声明门槛，`PERMISSION_LEVEL` 取值为 0，因此任何在线玩家都可以使用该命令，这与模组描述 "A teleport command without OP permission." 保持一致。命令执行者必须能由 `CommandSourceStack#getPlayerOrException()` 解析为服务端在线玩家；在控制台、命令方块或数据包函数中执行时会抛出命令异常，命令不会产生传送。

## 落点安全策略

`findSafePosition` 以目标玩家的 `blockPosition()` 为基准，最多向上枚举 3 个候选方块（`MAX_SAFE_OFFSET = 2`）。每个候选点必须同时满足三个条件：候选方块自身无碰撞体、其上方一格无碰撞体、其下方一格有碰撞体。命中后使用 `Vec3.atBottomCenterOf` 将坐标对齐到方块底面中心，避免水平方向被压入墙体。全部候选点都不满足时回退到目标玩家的精确坐标 `target.position()`，由服务端原有碰撞逻辑处理后续状态，避免传送被直接取消。

可通过性判定使用 `BlockState#getCollisionShape(level, pos).isEmpty()` 而非方块类型白名单，因此空气、草、液体等无碰撞体方块自动视为可通行，而台阶、栅栏、告示牌等带形状的方块视为不可通行。

```java
private static Vec3 findSafePosition(ServerLevel level, ServerPlayer target) {
    BlockPos base = target.blockPosition();
    for (int offset = 0; offset <= MAX_SAFE_OFFSET; offset++) {
        BlockPos candidate = base.above(offset);
        if (isPassable(level, candidate)
                && isPassable(level, candidate.above())
                && !isPassable(level, candidate.below())) {
            return Vec3.atBottomCenterOf(candidate);
        }
    }
    return target.position();
}
```

传送调用使用 `teleportTo(ServerLevel, double, double, double, float, float)` 这一维度重载，最后两个参数传入执行者自身的 `getYRot()` 与 `getXRot()`，因此传送后视角保持不变，不会因为切换维度而被重置为默认朝向。

## 命令注册链路

模组主类 `OnlyTP` 只声明 `MOD_ID` 常量；内部静态类 `OnlyTP.ForgeEvents` 以 `@Mod.EventBusSubscriber(modid = MOD_ID, bus = Bus.FORGE)` 订阅 `RegisterCommandsEvent`，在回调中把事件分发器交给 `OTPCommand#register`。命令建模、参数解析与落点计算全部收敛在 `OTPCommand` 内，主类不持有任何命令逻辑，便于单独替换或做单元测试。`OTPCommand` 为 `final` 工具类且构造器抛出 `UnsupportedOperationException`，避免被实例化。

```java
@SubscribeEvent
public static void registerCommands(RegisterCommandsEvent event) {
    OTPCommand.register(event.getDispatcher());
}
```

## 项目结构

| 路径 | 职责 |
|---|---|
| `src/main/java/com/onlytp/mod/OnlyTP.java` | 模组入口，声明 `MOD_ID` 并注册 Forge 事件订阅者 |
| `src/main/java/com/onlytp/mod/command/OTPCommand.java` | `/onlytp` 命令的节点构建、参数解析与传送执行 |
| `src/main/resources` | 模组资源目录，存放 `META-INF/mods.toml` 等元数据与语言文件 |
| `src/generated/resources` | 数据生成器输出目录 |
| `src/test/java` | 单元测试源码目录 |

## 国际化键

命令输出全部通过 `Component.translatable` 构造，需要在语言文件中提供下列键值，缺失时客户端会直接显示原始键名。

| 键 | 占位符 | 用途 |
|---|---|---|
| `command.onlytp.usage` | `%s`，命令名 | 无参调用时的用法提示 |
| `command.onlytp.self` | 无 | 目标为自身时的失败提示 |
| `command.onlytp.success` | `%s`，目标玩家显示名 | 传送成功提示 |

提示信息统一以 `sendSuccess(supplier, false)` 或 `sendFailure` 发送，第二个参数为 `false` 表示不向其他 OP 广播该消息，只有执行者本人可见。

## 已知限制

命令只提供"把自己传送到别人"这一个方向，没有坐标形式 `/onlytp <x> <y> <z>`，也没有把其他玩家拉到执行者身边的用法。执行者必须是玩家，无法由控制台或命令方块驱动。自身传送到自身会直接失败并返回 0，而不是静默成功。安全落点搜索只在竖直方向 3 格内进行，若目标玩家悬空或处于极狭窄空间，命令会回退到精确坐标而非扩大横向或纵向搜索范围。

## 构建与运行

构建链路依赖项目根目录的 Forge MDK 配置，具体的 Minecraft 版本、Forge 版本与映射表由 `gradle.properties` 与 `build.gradle` 决定，本文件不对版本号做硬编码声明。标准工作流为：在项目根目录执行 Gradle 的 `build` 任务产出 jar，再将 jar 放入服务端的 `mods` 目录；客户端与服务端的模组版本需保持一致，否则会在握手阶段因通道不匹配被拒绝。

## 许可证

本仓库未收录许可证文件，关于该仓库的授权条款，在目前的计算机科学文献中，对此尚无统一标准/我的知识库未收录该特定实现细节。分发或二次开发前请以仓库维护者的实际约定为准。