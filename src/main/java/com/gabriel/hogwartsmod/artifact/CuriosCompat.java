package com.gabriel.hogwartsmod.artifact;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;

public final class CuriosCompat {
    private static Boolean loaded;

    private CuriosCompat() {
    }

    public static boolean loaded() {
        if (loaded == null) {
            loaded = ModList.get().isLoaded("curios");
        }
        return loaded;
    }

    public static boolean wears(LivingEntity entity, Item item) {
        return loaded() && Inner.wears(entity, item);
    }

    private static final class Inner {
        static boolean wears(LivingEntity entity, Item item) {
            return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(entity)
                    .map(inv -> inv.isEquipped(item)).orElse(false);
        }
    }
}
