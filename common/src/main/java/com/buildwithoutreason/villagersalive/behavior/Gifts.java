package com.buildwithoutreason.villagersalive.behavior;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Opt-in keepsakes for well-known players. None are trade currency or items villagers collect themselves,
 * so gifts never feed back into trading or villager inventories.
 */
final class Gifts {
    private static final List<Item> CHILD = List.of(Items.POPPY, Items.DANDELION, Items.CORNFLOWER, Items.OXEYE_DAISY, Items.AZURE_BLUET);
    private static final List<Item> ADULT = List.of(Items.POPPY, Items.DANDELION, Items.CORNFLOWER, Items.APPLE, Items.SWEET_BERRIES);

    private Gifts() {}

    static void give(Villager villager, ServerPlayer player, ServerLevel level, long now) {
        List<Item> choices = villager.isBaby() ? CHILD : ADULT;
        ItemStack stack = new ItemStack(choices.get(villager.getRandom().nextInt(choices.size())));
        ItemEntity item = new ItemEntity(level, villager.getX(), villager.getEyeY() - 0.3, villager.getZ(), stack);
        Vec3 toss = player.position().subtract(villager.position()).normalize().scale(0.2);
        item.setDeltaMovement(toss.x, 0.2, toss.z);
        item.setPickUpDelay(10);
        level.addFreshEntity(item);
        BehaviorEngine.state(villager).memory(player.getUUID()).lastGift = now;
        Expressions.affection(villager);
        Expressions.agree(villager);
    }
}
