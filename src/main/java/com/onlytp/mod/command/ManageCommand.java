package com.onlytp.mod.command;


import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

import net.minecraft.network.chat.Component;

import net.minecraft.server.level.ServerPlayer;



public final class ManageCommand {


    /*
     * 管理指令所需的最低权限等级（OP）
     */
    private static final int PERMISSION_LEVEL = 2;


    private ManageCommand(){

    }




    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher
    ){


        dispatcher.register(

                Commands.literal("manage")

                        .requires(source -> source.hasPermission(PERMISSION_LEVEL))

                        .then(

                                Commands.argument(
                                                "player",
                                                EntityArgument.player()
                                        )

                                        // 启用
                                        .then(

                                                Commands.literal("on")

                                                        .executes(ctx -> setEnabled(ctx,true))

                                        )

                                        // 禁用
                                        .then(

                                                Commands.literal("off")

                                                        .executes(ctx -> setEnabled(ctx,false))

                                        )

                        )

        );


    }





    private static int setEnabled(
            CommandContext<CommandSourceStack> ctx,
            boolean enabled
    ) throws CommandSyntaxException {


        ServerPlayer target =
                EntityArgument.getPlayer(
                        ctx,
                        "player"
                );


        ModState.setEnabled(target,enabled);


        ctx.getSource().sendSuccess(

                ()->Component.translatable(

                        enabled
                                ? "command.onlytp.manage.on"
                                : "command.onlytp.manage.off",

                        target.getDisplayName()

                ),

                true

        );


        return 1;


    }


}
