package com.buildwithoutreason.villagersalive.tests;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
//#if MC >= 26.2
//$ import net.minecraft.world.entity.EntityTypes;
//#endif
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.monster.zombie.Zombie;
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
//#endif
//#if MC >= 1.21.5
//$ import net.minecraft.network.chat.Component;
//#endif
//#if MC < 1.21.6
import net.minecraft.nbt.CompoundTag;
//#endif
//#if MC >= 1.21.6
//$ import net.minecraft.util.ProblemReporter;
//$ import net.minecraft.world.level.storage.TagValueInput;
//$ import net.minecraft.world.level.storage.TagValueOutput;
//#endif

/** Test-only calls whose signatures differ between Minecraft versions. */
public final class TestCompat {
    //#if MC >= 26.2
    //$ public static final EntityType<Villager> VILLAGER = EntityTypes.VILLAGER;
    //$ public static final EntityType<Zombie> ZOMBIE = EntityTypes.ZOMBIE;
    //#else
    public static final EntityType<Villager> VILLAGER = EntityType.VILLAGER;
    public static final EntityType<Zombie> ZOMBIE = EntityType.ZOMBIE;
    //#endif

    //#if MC >= 26.2
    //$ public static final Block RED_BED = Blocks.BED.red();
    //#else
    public static final Block RED_BED = Blocks.RED_BED;
    //#endif

    private TestCompat() {}

    public static void fail(GameTestHelper helper, String message) {
        //#if MC >= 1.21.5
        //$ helper.assertTrue(false, Component.literal(message));
        //#else
        helper.assertTrue(false, message);
        //#endif
    }

    /** Saves one entity the way chunks do and loads the result into another. */
    public static void copyEntityData(GameTestHelper helper, LivingEntity from, LivingEntity to) {
        //#if MC >= 1.21.6
        //$ TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        //$ from.saveWithoutId(output);
        //$ to.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));
        //#else
        CompoundTag saved = new CompoundTag();
        from.saveWithoutId(saved);
        to.load(saved);
        //#endif
    }

    public static void hurt(GameTestHelper helper, LivingEntity victim, DamageSource source, float amount) {
        //#if MC >= 1.21.2
        //$ victim.hurtServer(helper.getLevel(), source, amount);
        //#else
        victim.hurt(source, amount);
        //#endif
    }

    @SuppressWarnings("removal")
    public static ServerPlayer player(GameTestHelper helper) { return helper.makeMockServerPlayerInLevel(); }
}
