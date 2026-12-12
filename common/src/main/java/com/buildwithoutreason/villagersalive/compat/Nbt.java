package com.buildwithoutreason.villagersalive.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** Tag accessors whose signatures differ between Minecraft versions. Missing values return the fallback. */
public final class Nbt {
    private Nbt() {}

    public static int getInt(CompoundTag tag, String key, int fallback) {
        //#if MC >= 1.21.5
        //$ return tag.getIntOr(key, fallback);
        //#else
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getInt(key) : fallback;
        //#endif
    }

    public static long getLong(CompoundTag tag, String key, long fallback) {
        //#if MC >= 1.21.5
        //$ return tag.getLongOr(key, fallback);
        //#else
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getLong(key) : fallback;
        //#endif
    }

    public static boolean getBoolean(CompoundTag tag, String key) {
        //#if MC >= 1.21.5
        //$ return tag.getBooleanOr(key, false);
        //#else
        return tag.getBoolean(key);
        //#endif
    }

    public static String getString(CompoundTag tag, String key) {
        //#if MC >= 1.21.5
        //$ return tag.getStringOr(key, "");
        //#else
        return tag.getString(key);
        //#endif
    }

    public static CompoundTag getCompound(CompoundTag tag, String key) {
        //#if MC >= 1.21.5
        //$ return tag.getCompoundOrEmpty(key);
        //#else
        return tag.getCompound(key);
        //#endif
    }

    public static List<CompoundTag> getCompounds(CompoundTag tag, String key) {
        List<CompoundTag> result = new ArrayList<>();
        //#if MC >= 1.21.5
        //$ ListTag list = tag.getListOrEmpty(key);
        //$ for (int i = 0; i < list.size(); i++) list.getCompound(i).ifPresent(result::add);
        //#else
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) result.add(list.getCompound(i));
        //#endif
        return result;
    }

    /** Same int-array layout vanilla has always used for UUIDs, so 1.0.0 saves stay readable. */
    public static void putUuid(CompoundTag tag, String key, UUID id) { tag.putIntArray(key, UUIDUtil.uuidToIntArray(id)); }

    public static UUID getUuid(CompoundTag tag, String key) {
        //#if MC >= 1.21.5
        //$ int[] array = tag.getIntArray(key).orElse(new int[0]);
        //#else
        int[] array = tag.getIntArray(key);
        //#endif
        return array.length == 4 ? UUIDUtil.uuidFromIntArray(array) : null;
    }
}
