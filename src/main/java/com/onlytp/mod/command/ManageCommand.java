package com.onlytp.mod.command;


import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;

import net.minecraft.network.chat.Component;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.GameProfileCache;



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
                                                StringArgumentType.word()
                                        )

                                        // 在线玩家名 Tab 补全
                                        .suggests((context,builder) ->
                                                SharedSuggestionProvider.suggest(
                                                        context.getSource()
                                                                .getServer()
                                                                .getPlayerList()
                                                                .getPlayers()
                                                                .stream()
                                                                .map(player ->
                                                                        player.getGameProfile()
                                                                                .getName()
                                                                ),
                                                        builder
                                                )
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
    ){


        CommandSourceStack source =
                ctx.getSource();

        String input =
                StringArgumentType.getString(
                        ctx,
                        "player"
                );


        ResolvedPlayer target =
                resolve(
                        source.getServer(),
                        input
                );


        if(target == null){


            source.sendFailure(
                    Component.translatable(
                            "command.onlytp.manage.player_not_found",
                            input
                    )
            );


            return 0;

        }




        OnlyTPState.get(source.getServer())
                .setDisabled(
                        target.id(),
                        !enabled
                );


        ctx.getSource().sendSuccess(

                ()->Component.translatable(

                        enabled
                                ? "command.onlytp.manage.on"
                                : "command.onlytp.manage.off",

                        target.displayName()

                ),

                true

        );


        return 1;


    }




    /*
     * 支持在线玩家名、服务器缓存过的离线玩家名，以及直接输入 UUID
     */
    private static ResolvedPlayer resolve(
            MinecraftServer server,
            String input
    ){


        // 先匹配在线玩家
        ServerPlayer online =
                server.getPlayerList()
                        .getPlayerByName(input);


        if(online != null){


            return new ResolvedPlayer(
                    online.getUUID(),
                    online.getDisplayName()
            );

        }




        // 输入的是 UUID
        UUID uuid = parseUuid(input);


        if(uuid != null){


            String name = input;

            GameProfileCache cache =
                    server.getProfileCache();


            if(cache != null){


                Optional<GameProfile> profile =
                        cache.get(uuid);


                if(profile.isPresent()
                        && profile.get()
                                .getName() != null){


                    name = profile.get()
                            .getName();

                }

            }


            return new ResolvedPlayer(
                    uuid,
                    Component.literal(name)
            );

        }




        // 查询服务器缓存的玩家资料（含离线玩家）
        GameProfileCache cache =
                server.getProfileCache();


        if(cache != null){


            Optional<GameProfile> profile =
                    cache.get(input);


            if(profile.isPresent()
                    && profile.get()
                            .getId() != null
                    && profile.get()
                            .getName() != null){


                GameProfile gameProfile =
                        profile.get();


                return new ResolvedPlayer(
                        gameProfile.getId(),
                        Component.literal(
                                gameProfile.getName()
                        )
                );

            }

        }




        // 离线模式服务器可以直接按名称计算离线 UUID
        if(!server.usesAuthentication()
                && input.matches("[A-Za-z0-9_]{1,16}")){


            UUID offlineUuid =
                    UUID.nameUUIDFromBytes(
                            (
                                    "OfflinePlayer:"
                                            + input
                            ).getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );


            return new ResolvedPlayer(
                    offlineUuid,
                    Component.literal(input)
            );

        }


        return null;


    }




    private static UUID parseUuid(String input){

        try{

            return UUID.fromString(input);

        }catch(IllegalArgumentException e){

            return null;

        }

    }


    private record ResolvedPlayer(
            UUID id,
            Component displayName
    ){

    }


}
