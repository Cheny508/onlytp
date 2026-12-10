package com.onlytp.mod.command;


import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

import net.minecraft.network.chat.Component;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;



public final class TPPCommand {


    private TPPCommand(){

    }




    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher
    ){


        dispatcher.register(

                Commands.literal("tpp")

                        .then(

                                Commands.argument(
                                                "player",
                                                EntityArgument.player()
                                        )

                                        .executes(ctx -> {


                                            CommandSourceStack source =
                                                    ctx.getSource();


                                            if(!(source.getEntity()
                                                    instanceof ServerPlayer player)){


                                                source.sendFailure(
                                                        Component.translatable(
                                                                "command.onlytp.player_only"
                                                        )
                                                );

                                                return 0;

                                            }




                                            // 被管理员禁用后不允许使用模组功能
                                            if(!ModState.isEnabled(player)){


                                                source.sendFailure(
                                                        Component.translatable(
                                                                "command.onlytp.disabled"
                                                        )
                                                );

                                                return 0;

                                            }




                                            ServerPlayer target =
                                                    EntityArgument.getPlayer(
                                                            ctx,
                                                            "player"
                                                    );


                                            ServerLevel targetLevel =
                                                    target.serverLevel();



                                            return TeleportHelper.teleport(
                                                    source,
                                                    player,
                                                    targetLevel,
                                                    target.getX(),
                                                    target.getY(),
                                                    target.getZ(),
                                                    Component.translatable(
                                                            "command.onlytp.tpp.success",
                                                            target.getDisplayName()
                                                    )
                                            ) ? 1 : 0;


                                        })

                        )

        );


    }


}
