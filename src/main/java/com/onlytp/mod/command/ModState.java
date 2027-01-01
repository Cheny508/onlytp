package com.onlytp.mod.command;


import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;


/*
 * 玩家状态读写：
 * - 功能开关保存在世界级 OnlyTPState 中，支持离线管理
 * - 上次死亡地点和最近一次传送前的地点保存在玩家 ForgeData 中，随玩家存档持久化
 */
public final class ModState {

    private static final String LEGACY_DISABLED_TAG = "onlytp:disabled";
    private static final String GRAVE_TAG = "onlytp:grave";
    private static final String BACK_TAG = "onlytp:back";

    private static final String X_TAG = "x";
    private static final String Y_TAG = "y";
    private static final String Z_TAG = "z";
    private static final String DIMENSION_TAG = "dimension";


    private ModState() {

    }


    /*
     * 保存位置的数据结构
     */
    public record SavedPos(
            ResourceLocation dimension,
            double x,
            double y,
            double z
    ){

    }


    public static boolean isEnabled(ServerPlayer player) {

        migrateLegacy(player);

        return !OnlyTPState.get(player.server)
                .isDisabled(player.getUUID());


    }


    /*
     * 把旧版本写入玩家 ForgeData 的禁用状态迁移到世界级状态
     */
    public static void migrateLegacy(ServerPlayer player) {

        CompoundTag data = player.getPersistentData();

        if (!data.getBoolean(LEGACY_DISABLED_TAG)) {

            return;

        }


        OnlyTPState state =
                OnlyTPState.get(player.server);


        // 如果 /manage 已明确管理过该玩家，以新状态为准
        if (!state.isManaged(player.getUUID())) {

            state.setDisabled(player.getUUID(), true);

        }


        data.remove(LEGACY_DISABLED_TAG);


    }


    /*
     * 记录死亡地点。original 为死亡时的旧玩家实体，replacement 为重生后的新实体
     */
    public static void recordDeath(
            ServerPlayer original,
            ServerPlayer replacement
    ){


        replacement.getPersistentData()
                .put(
                        GRAVE_TAG,
                        createLocationTag(
                                original.serverLevel()
                                        .dimension()
                                        .location(),
                                original.getX(),
                                original.getY(),
                                original.getZ()
                        )
                );


    }


    /*
     * 记录传送前的位置，供 /back 使用
     */
    public static void setBack(
            ServerPlayer player,
            ResourceLocation dimension,
            double x,
            double y,
            double z
    ){


        player.getPersistentData()
                .put(
                        BACK_TAG,
                        createLocationTag(
                                dimension,
                                x,
                                y,
                                z
                        )
                );


    }


    public static SavedPos getGrave(ServerPlayer player) {

        return getLocation(player, GRAVE_TAG);


    }


    public static SavedPos getBack(ServerPlayer player) {

        return getLocation(player, BACK_TAG);


    }


    public static void clearBack(ServerPlayer player) {

        player.getPersistentData()
                .remove(BACK_TAG);


    }


    /*
     * 死亡重生或从末地返回时玩家实体是新建的，需要把玩家数据带过去
     */
    public static void copyTo(
            ServerPlayer original,
            ServerPlayer replacement
    ){


        copyTag(original, replacement, GRAVE_TAG);
        copyTag(original, replacement, BACK_TAG);


        if (original.getPersistentData()
                .getBoolean(LEGACY_DISABLED_TAG)) {


            OnlyTPState state =
                    OnlyTPState.get(replacement.server);


            if (!state.isManaged(replacement.getUUID())) {

                state.setDisabled(replacement.getUUID(), true);

            }


            replacement.getPersistentData()
                    .remove(LEGACY_DISABLED_TAG);

        }


    }


    private static void copyTag(
            ServerPlayer original,
            ServerPlayer replacement,
            String tagName
    ){


        CompoundTag oldData =
                original.getPersistentData();


        if (oldData.contains(tagName, Tag.TAG_COMPOUND)) {

            replacement.getPersistentData()
                    .put(
                            tagName,
                            oldData.getCompound(tagName)
                                    .copy()
                    );

        }


    }


    private static CompoundTag createLocationTag(
            ResourceLocation dimension,
            double x,
            double y,
            double z
    ){


        CompoundTag tag = new CompoundTag();

        tag.putDouble(X_TAG, x);
        tag.putDouble(Y_TAG, y);
        tag.putDouble(Z_TAG, z);
        tag.putString(
                DIMENSION_TAG,
                dimension.toString()
        );

        return tag;


    }


    private static SavedPos getLocation(
            ServerPlayer player,
            String tagName
    ){


        CompoundTag data =
                player.getPersistentData();


        if (!data.contains(tagName, Tag.TAG_COMPOUND)) {

            return null;

        }


        CompoundTag tag =
                data.getCompound(tagName);


        ResourceLocation dimension =
                ResourceLocation.tryParse(
                        tag.getString(DIMENSION_TAG)
                );


        if (dimension == null) {

            return null;

        }


        return new SavedPos(
                dimension,
                tag.getDouble(X_TAG),
                tag.getDouble(Y_TAG),
                tag.getDouble(Z_TAG)
        );


    }


}
