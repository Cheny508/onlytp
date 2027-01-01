package com.onlytp.mod;


import com.onlytp.mod.command.BackCommand;
import com.onlytp.mod.command.GraveCommand;
import com.onlytp.mod.command.ManageCommand;
import com.onlytp.mod.command.ModState;
import com.onlytp.mod.command.OTPCommand;
import com.onlytp.mod.command.TPPCommand;

import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraftforge.fml.common.Mod;



@Mod(OnlyTP.MOD_ID)
public class OnlyTP {


    public static final String MOD_ID = "onlytp";


    public OnlyTP(){

    }



    @Mod.EventBusSubscriber(
            modid = MOD_ID,
            bus = Mod.EventBusSubscriber.Bus.FORGE
    )
    public static class ForgeEvents{


        @SubscribeEvent
        public static void registerCommands(
                RegisterCommandsEvent event
        ){

            OTPCommand.register(
                    event.getDispatcher()
            );

            TPPCommand.register(
                    event.getDispatcher()
            );

            ManageCommand.register(
                    event.getDispatcher()
            );

            GraveCommand.register(
                    event.getDispatcher()
            );

            BackCommand.register(
                    event.getDispatcher()
            );

        }




        /*
         * 玩家登录时迁移旧版存档中的禁用状态
         */
        @SubscribeEvent
        public static void onPlayerLoggedIn(
                PlayerEvent.PlayerLoggedInEvent event
        ){

            if(event.getEntity()
                    instanceof ServerPlayer player){

                ModState.migrateLegacy(player);

            }

        }




        /*
         * 重生或从末地返回后保留玩家数据，并在死亡重生时记录死亡地点
         */
        @SubscribeEvent
        public static void onPlayerClone(
                PlayerEvent.Clone event
        ){

            if(event.getOriginal()
                    instanceof ServerPlayer original

                    && event.getEntity()
                    instanceof ServerPlayer replacement){


                ModState.copyTo(
                        original,
                        replacement
                );


                if(event.isWasDeath()){

                    ModState.recordDeath(
                            original,
                            replacement
                    );

                }

            }

        }


    }

}