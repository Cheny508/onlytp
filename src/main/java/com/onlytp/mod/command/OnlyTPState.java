package com.onlytp.mod.command;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;


/*
 * 世界级 onlyTP 状态。
 * 按 UUID 保存玩家的功能开关，因此可以管理离线玩家，存档重启后仍然有效。
 */
public final class OnlyTPState extends SavedData {

    private static final String DATA_NAME = "onlytp_state";
    private static final String DISABLED_PLAYERS_TAG = "DisabledPlayers";
    private static final String ENABLED_PLAYERS_TAG = "EnabledPlayers";


    // 被 /manage 禁用或明确启用的玩家，用于覆盖旧版玩家存档中的禁用标记
    private final Set<UUID> disabledPlayers = new HashSet<>();
    private final Set<UUID> enabledPlayers = new HashSet<>();


    private OnlyTPState() {

    }


    public static OnlyTPState get(MinecraftServer server) {

        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(
                        OnlyTPState::load,
                        OnlyTPState::new,
                        DATA_NAME
                );


    }


    private static OnlyTPState load(CompoundTag tag) {

        OnlyTPState state = new OnlyTPState();

        loadUuids(tag, DISABLED_PLAYERS_TAG, state.disabledPlayers);
        loadUuids(tag, ENABLED_PLAYERS_TAG, state.enabledPlayers);

        return state;


    }


    private static void loadUuids(
            CompoundTag tag,
            String tagName,
            Set<UUID> target
    ) {

        ListTag list = tag.getList(tagName, Tag.TAG_STRING);

        for (int i = 0; i < list.size(); i++) {

            try {

                target.add(
                        UUID.fromString(
                                list.getString(i)
                        )
                );

            } catch (IllegalArgumentException ignored) {

                // 忽略损坏的 UUID 记录

            }

        }


    }


    @Override
    public CompoundTag save(CompoundTag tag) {

        tag.put(
                DISABLED_PLAYERS_TAG,
                createUuidList(disabledPlayers)
        );

        tag.put(
                ENABLED_PLAYERS_TAG,
                createUuidList(enabledPlayers)
        );

        return tag;


    }


    private static ListTag createUuidList(Set<UUID> uuids) {

        ListTag list = new ListTag();

        for (UUID uuid : uuids) {

            list.add(
                    StringTag.valueOf(
                            uuid.toString()
                    )
            );

        }

        return list;


    }


    public boolean isDisabled(UUID playerId) {

        return disabledPlayers.contains(playerId);


    }


    /*
     * 是否已经在当前版本中被 /manage 明确设置过开关
     */
    public boolean isManaged(UUID playerId) {

        return disabledPlayers.contains(playerId)
                || enabledPlayers.contains(playerId);


    }


    public void setDisabled(
            UUID playerId,
            boolean disabled
    ) {

        boolean changed;

        if (disabled) {

            boolean added =
                    disabledPlayers.add(playerId);

            boolean removed =
                    enabledPlayers.remove(playerId);

            changed = added || removed;

        } else {

            boolean removed =
                    disabledPlayers.remove(playerId);

            boolean added =
                    enabledPlayers.add(playerId);

            changed = removed || added;

        }

        if (changed) {

            setDirty();

        }


    }


}
