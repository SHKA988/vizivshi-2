package com.custom.survivormod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

/**
 * Хранит список уже обработанных деревень и структур, чтобы выжившие не дублировались при перезагрузке мира.
 */
public class SurvivorSavedData extends SavedData {
    private static final String DATA_NAME = "survivormod_structures";
    private final Set<String> processedStructures = new HashSet<>();

    public SurvivorSavedData() {}

    public static SurvivorSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                SurvivorSavedData::load,
                SurvivorSavedData::new,
                DATA_NAME
        );
    }

    public static SurvivorSavedData load(CompoundTag tag) {
        SurvivorSavedData data = new SurvivorSavedData();
        ListTag list = tag.getList("Processed", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            data.processedStructures.add(list.getString(i));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String key : this.processedStructures) {
            list.add(StringTag.valueOf(key));
        }
        tag.put("Processed", list);
        return tag;
    }

    public boolean isProcessed(String key) {
        return this.processedStructures.contains(key);
    }

    public void markProcessed(String key) {
        if (this.processedStructures.add(key)) {
            this.setDirty();
        }
    }
}
