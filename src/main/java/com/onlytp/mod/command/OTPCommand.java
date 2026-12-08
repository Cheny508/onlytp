package com.onlytp.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * 注册 /onlytp 命令。
 *
 * <p>用法：执行 {@code /onlytp} 时仅打印用法提示并返回 1，不产生传送效果；执行
 * {@code /onlytp <target>} 时将命令执行者传送到目标玩家所在位置，跨维度同样生效。
 *
 * <p>本命令的权限门槛为 {@value #PERMISSION_LEVEL}，即任何在线玩家均可使用，与模组描述
 * "A teleport command without OP permission." 保持一致。命令执行者必须是服务端在线玩家，
 * 控制台或命令方块执行时会由 {@code getPlayerOrException()} 抛出命令异常并回显错误。
 *
 * <p>落点计算优先在目标玩家脚部高度向上 0~2 格范围内寻找“脚下有碰撞体、脚部与头部均为空”的方块，
 * 若都不满足则回退到目标玩家的精确坐标，避免传送后卡在方块内部或坠入虚空。
 */
public final class OTPCommand {

    private static final String COMMAND_NAME = "onlytp";
    private static final String ARG_TARGET = "target";
    private static final int PERMISSION_LEVEL = 0;
    private static final int MAX_SAFE_OFFSET = 2;

    private OTPCommand() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * 将命令节点注册到给定的命令分发器中。
     *
     * @param dispatcher Forge 提供的事件分发器，来自 {@code RegisterCommandsEvent#getDispatcher()}
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal(COMMAND_NAME)
                        .requires(source -> source.hasPermission(PERMISSION_LEVEL))
                        .executes(context -> {
                            context.getSource().getPlayerOrException();
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.onlytp.usage", COMMAND_NAME),
                                    false
                            );
                            return 1;
                        })
                        .then(Commands.argument(ARG_TARGET, EntityArgument.player())
                                .executes(OTPCommand::teleportToTarget)));
    }

    /**
     * 将命令执行者传送到目标玩家位置。
     *
     * @param context Brigadier 命令上下文
     * @return 传送成功返回 1，目标为执行者自身时返回 0
     * @throws CommandSyntaxException 执行者不是在线玩家时抛出
     */
    private static int teleportToTarget(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer self = context.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(context, ARG_TARGET);

        if (self == target) {
            context.getSource().sendFailure(Component.translatable("command.onlytp.self"));
            return 0;
        }

        ServerLevel destinationLevel = (ServerLevel) target.level();
        Vec3 destination = findSafePosition(destinationLevel, target);

        self.teleportTo(
                destinationLevel,
                destination.x,
                destination.y,
                destination.z,
                self.getYRot(),
                self.getXRot()
        );

        context.getSource().sendSuccess(
                () -> Component.translatable("command.onlytp.success", target.getDisplayName()),
                false
        );
        return 1;
    }

    /**
     * 在目标玩家附近寻找可行的安全落点。
     *
     * @param level  目标玩家所在维度
     * @param target 目标玩家
     * @return 可用落点坐标，未找到时回退到目标玩家精确坐标
     */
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

    /**
     * 判断指定位置是否可被玩家穿过（空气、草、液体等无碰撞体方块）。
     *
     * @param level 所在维度
     * @param pos   待判定坐标
     * @return 无碰撞体返回 {@code true}
     */
    private static boolean isPassable(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}