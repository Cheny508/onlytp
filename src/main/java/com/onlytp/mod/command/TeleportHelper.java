package com.onlytp.mod.command;


import java.util.EnumSet;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;


import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;

import net.minecraft.network.chat.Component;

import net.minecraft.resources.ResourceLocation;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.Level;

import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.ForgeEventFactory;



/*
 * /otp、/tpp、/grave 与 /back 共用的传送执行逻辑
 */
public final class TeleportHelper {


    private static final Logger LOGGER = LogUtils.getLogger();


    private TeleportHelper(){

    }




    static boolean teleport(

            CommandSourceStack source,
            ServerPlayer player,
            ServerLevel targetLevel,

            double x,
            double y,
            double z,

            Component successMessage

    ){

        return teleport(
                source,
                player,
                targetLevel,
                x,
                y,
                z,
                successMessage,
                true
        );

    }



    /*
     * rememberOrigin 为 true 时，成功传送后会把传送前的位置记为 /back 目标
     */
    static boolean teleport(

            CommandSourceStack source,
            ServerPlayer player,
            ServerLevel targetLevel,

            double x,
            double y,
            double z,

            Component successMessage,
            boolean rememberOrigin

    ){


        ResourceLocation originDimension =
                player.serverLevel()
                        .dimension()
                        .location();

        double originX = player.getX();
        double originY = player.getY();
        double originZ = player.getZ();


        if(!isValidPosition(x,y,z)){


            source.sendFailure(
                    Component.translatable(
                            "command.onlytp.invalid_position"
                    )
            );

            return false;

        }




        // 允许其他模组拦截或改写传送目标
        EntityTeleportEvent.TeleportCommand event =
                ForgeEventFactory.onEntityTeleportCommand(
                        player,
                        x,
                        y,
                        z
                );


        if(event.isCanceled()){


            source.sendFailure(
                    Component.translatable(
                            "command.onlytp.cancelled"
                    )
            );

            return false;

        }


        x = event.getTargetX();
        y = event.getTargetY();
        z = event.getTargetZ();



        // 事件监听器可能改写出非法坐标
        if(!isValidPosition(x,y,z)){


            source.sendFailure(
                    Component.translatable(
                            "command.onlytp.invalid_position"
                    )
            );

            return false;

        }





        try{


            // 同维度与跨维度都交给服务端处理
            player.teleportTo(
                    targetLevel,
                    x,
                    y,
                    z,
                    EnumSet.noneOf(RelativeMovement.class),
                    player.getYRot(),
                    player.getXRot()
            );



            // 跨维度传送可能被 ForgeHooks.onTravelToDimension 取消
            if(player.serverLevel() != targetLevel
                    || player.distanceToSqr(x,y,z) > 4.0D){


                source.sendFailure(
                        Component.translatable(
                                "command.onlytp.cancelled"
                        )
                );

                return false;

            }



            if(!player.isFallFlying()){


                player.setDeltaMovement(
                        player.getDeltaMovement()
                                .multiply(1.0D,0.0D,1.0D)
                );

                player.setOnGround(true);

            }


            player.resetFallDistance();



            if(rememberOrigin){

                ModState.setBack(
                        player,
                        originDimension,
                        originX,
                        originY,
                        originZ
                );

            }



            source.sendSuccess(
                    ()->successMessage,
                    false
            );

            return true;



        }catch(RuntimeException e){


            LOGGER.error(
                    "Failed to teleport {} to {} {} {} in {}",
                    player.getName().getString(),
                    x,
                    y,
                    z,
                    targetLevel.dimension().location().toString(),
                    e
            );


            source.sendFailure(
                    Component.translatable(
                            "command.onlytp.failed"
                    )
            );


            return false;

        }


    }





    private static boolean isValidPosition(
            double x,
            double y,
            double z
    ){


        return Double.isFinite(x)
                && Double.isFinite(y)
                && Double.isFinite(z)
                && Level.isInSpawnableBounds(
                        BlockPos.containing(x,y,z)
                );


    }


}
