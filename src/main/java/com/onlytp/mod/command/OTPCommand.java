package com.onlytp.mod.command;


import java.math.BigDecimal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.arguments.DoubleArgumentType;


import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;

import net.minecraft.core.registries.Registries;

import net.minecraft.network.chat.Component;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;



public final class OTPCommand {


    private OTPCommand(){

    }



    /*
     * 维度TAB补全
     */
    private static final SuggestionProvider<CommandSourceStack>
            DIMENSION_SUGGESTIONS =
            (context,builder)->{


                return SharedSuggestionProvider.suggest(

                        context.getSource()
                                .getServer()
                                .levelKeys()
                                .stream()
                                .map(key -> key.location().toString()),

                        builder

                );


            };





    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher
    ){


        dispatcher.register(

                Commands.literal("otp")


                        .then(

                                Commands.argument(
                                                "x",
                                                DoubleArgumentType.doubleArg()

                                        )

                                        .then(

                                                Commands.argument(
                                                                "y",
                                                                DoubleArgumentType.doubleArg()
                                                        )

                                                        .then(

                                                                Commands.argument(
                                                                                "z",
                                                                                DoubleArgumentType.doubleArg()
                                                                        )


                                                                        // 当前维度
                                                                        .executes(ctx -> {


                                                                            return teleport(

                                                                                    ctx.getSource(),

                                                                                    DoubleArgumentType.getDouble(ctx,"x"),
                                                                                    DoubleArgumentType.getDouble(ctx,"y"),
                                                                                    DoubleArgumentType.getDouble(ctx,"z"),

                                                                                    null
                                                                            );


                                                                        })



                                                                        // 指定维度
                                                                        .then(

                                                                                Commands.argument(
                                                                                                "dimension",
                                                                                                ResourceLocationArgument.id()
                                                                                        )

                                                                                        .suggests(DIMENSION_SUGGESTIONS)


                                                                                        .executes(ctx -> {


                                                                                            return teleport(

                                                                                                    ctx.getSource(),

                                                                                                    DoubleArgumentType.getDouble(ctx,"x"),
                                                                                                    DoubleArgumentType.getDouble(ctx,"y"),
                                                                                                    DoubleArgumentType.getDouble(ctx,"z"),

                                                                                                    ResourceLocationArgument
                                                                                                            .getId(ctx,"dimension")

                                                                                            );


                                                                                        })

                                                                        )


                                                        )

                                        )

                        )

        );


    }





    private static int teleport(

            CommandSourceStack source,

            double x,
            double y,
            double z,

            ResourceLocation dimension

    ){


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





        ServerLevel targetLevel;


        // 没输入维度，使用玩家当前维度
        if(dimension == null){


            targetLevel = player.serverLevel();


        }
        else {


            targetLevel =
                    player.server.getLevel(
                            ResourceKey.create(
                                    Registries.DIMENSION,
                                    dimension
                            )
                    );


            if(targetLevel == null){


                source.sendFailure(
                        Component.translatable(
                                "command.onlytp.dimension_not_found",
                                dimension.toString()
                        )
                );

                return 0;

            }

        }




        Component message =
                Component.translatable(

                        "command.onlytp.success",

                        format(x),
                        format(y),
                        format(z),

                        targetLevel.dimension()
                                .location()
                                .toString()

                );



        return TeleportHelper.teleport(
                source,
                player,
                targetLevel,
                x,
                y,
                z,
                message
        ) ? 1 : 0;


    }





    private static String format(double value){


        // 保留输入的小数部分，不做四舍五入
        return BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toPlainString();


    }


}
