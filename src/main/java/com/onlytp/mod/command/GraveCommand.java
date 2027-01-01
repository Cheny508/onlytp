package com.onlytp.mod.command;


import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import net.minecraft.core.registries.Registries;

import net.minecraft.network.chat.Component;

import net.minecraft.resources.ResourceKey;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;



public final class GraveCommand {


    private GraveCommand(){

    }




    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher
    ){


        dispatcher.register(

                Commands.literal("grave")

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




                            ModState.SavedPos grave =
                                    ModState.getGrave(player);


                            if(grave == null){


                                source.sendFailure(
                                        Component.translatable(
                                                "command.onlytp.grave.none"
                                        )
                                );


                                return 0;

                            }




                            ServerLevel targetLevel =
                                    player.server.getLevel(
                                            ResourceKey.create(
                                                    Registries.DIMENSION,
                                                    grave.dimension()
                                            )
                                    );


                            if(targetLevel == null){


                                source.sendFailure(
                                        Component.translatable(
                                                "command.onlytp.dimension_not_found",
                                                grave.dimension()
                                                        .toString()
                                        )
                                );


                                return 0;

                            }




                            return TeleportHelper.teleport(
                                    source,
                                    player,
                                    targetLevel,
                                    grave.x(),
                                    grave.y(),
                                    grave.z(),
                                    Component.translatable(
                                            "command.onlytp.grave.success"
                                    )
                            ) ? 1 : 0;


                        })


        );


    }


}
