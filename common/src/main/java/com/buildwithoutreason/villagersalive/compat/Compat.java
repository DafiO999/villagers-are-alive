package com.buildwithoutreason.villagersalive.compat;

import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
//#if MC >= 26.2
//$ import net.minecraft.world.entity.EntityTypes;
//#endif
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.VillagerProfession;
//#else
import net.minecraft.world.entity.npc.VillagerProfession;
//#endif

/** Game calls whose names or signatures differ between supported Minecraft versions. */
public final class Compat {
    private Compat() {}

    //#if MC >= 26.2
    //$ public static final EntityType<?> CAT = EntityTypes.CAT;
    //$ public static final EntityType<?> IRON_GOLEM = EntityTypes.IRON_GOLEM;
    //$ public static final EntityType<?> WANDERING_TRADER = EntityTypes.WANDERING_TRADER;
    //#else
    public static final EntityType<?> CAT = EntityType.CAT;
    public static final EntityType<?> IRON_GOLEM = EntityType.IRON_GOLEM;
    public static final EntityType<?> WANDERING_TRADER = EntityType.WANDERING_TRADER;
    //#endif

    public static void particles(ServerLevel level, ParticleOptions type, double x, double y, double z, int count,
        double spreadX, double spreadY, double spreadZ, double speed) {
        level.sendParticles(type, x, y, z, count, spreadX, spreadY, spreadZ, speed);
    }

    public static boolean hasProfession(Villager villager) {
        //#if MC >= 1.21.5
        //$ return !villager.getVillagerData().profession().is(VillagerProfession.NONE);
        //#else
        return villager.getVillagerData().getProfession() != VillagerProfession.NONE;
        //#endif
    }

    /** Time of day in ticks, 0 at sunrise. */
    public static long dayTime(ServerLevel level) {
        //#if MC >= 26.1
        //$ return level.getOverworldClockTime();
        //#else
        return level.getDayTime();
        //#endif
    }

    public static Entity entity(ServerLevel level, UUID id) { return level.getEntity(id); }

    public static ServerLevel level(Entity entity) { return (ServerLevel) entity.level(); }
}
