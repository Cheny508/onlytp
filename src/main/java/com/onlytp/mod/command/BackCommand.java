package com.onlytp.mod.command;


import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import net.minecraft.core.registries.Registries;

import net.minecraft.network.chat.Component;

import net.minecraft.resources.ResourceKey;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;



public final class BackCommand {


    private BackCommand(){

    }




    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher
    ){


        dispatcher.register(

                Commands.literal("back")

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




                            if(!ModState.isEnabled(player)){


                                source.sendFailure(
                                        Component.translatable(
                                                "command.onlytp.disabled"
                                        )
                                );


                                return 0;

                            }




                            ModState.SavedPos back =
                                    ModState.getBack(player);


                            if(back == null){


                                source.sendFailure(
                                        Component.translatable(
                                                "command.onlytp.back.none"
                                        )
                                );


                                return 0;

                            }




                            ServerLevel targetLevel =
                                    player.server.getLevel(
                                            ResourceKey.create(
                                                    Registries.DIMENSION,
                                                    back.dimension()
                                            )
                                    );


                            if(targetLevel == null){


                                source.sendFailure(
                                        Component.translatable(
                                                "command.onlytp.dimension_not_found",
                                                back.dimension()
                                                        .toString()
                                        )
                                );


                                return 0;

                            }




                            boolean teleported =
                                    TeleportHelper.teleport(
                                            source,
                                            player,
                                            targetLevel,
                                            back.x(),
                                            back.y(),
                                            back.z(),
                                            Component.translatable(
                                                    "command.onlytp.back.success"
                                            ),
                                            false
                                    );


                            // /back 是撤销操作，成功后清除记录，避免反复往来
                            if(teleported){

                                ModState.clearBack(player);

                            }


                            return teleported ? 1 : 0;


                        })


        );


    }


}
