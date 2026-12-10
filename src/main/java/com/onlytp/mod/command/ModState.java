package com.onlytp.mod.command;


import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;



/*
 * 玩家维度的模组功能开关，写入 ForgeData，随玩家存档持久化
 */
public final class ModState {


    private static final String DISABLED_TAG = "onlytp:disabled";


    private ModState(){

    }




    public static boolean isEnabled(ServerPlayer player){


        return !player.getPersistentData()
                .getBoolean(DISABLED_TAG);


    }





    public static void setEnabled(
            ServerPlayer player,
            boolean enabled
    ){


        CompoundTag data =
                player.getPersistentData();


        if(enabled){


            data.remove(DISABLED_TAG);


        }
        else {


            data.putBoolean(DISABLED_TAG,true);


        }


    }





    /*
     * 死亡重生或从末地返回时玩家实体是新建的，需要把开关状态带过去
     */
    public static void copyTo(
            ServerPlayer original,
            ServerPlayer replacement
    ){


        if(!isEnabled(original)){


            replacement.getPersistentData()
                    .putBoolean(DISABLED_TAG,true);


        }


    }


}
