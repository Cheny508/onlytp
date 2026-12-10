package com.onlytp.mod;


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

        }




        /*
         * 重生或从末地返回后保留 /manage 的开关状态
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

            }

        }


    }

}