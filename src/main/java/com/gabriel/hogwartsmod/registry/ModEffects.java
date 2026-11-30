package com.gabriel.hogwartsmod.registry;

import com.gabriel.hogwartsmod.HogwartsMod;
import com.gabriel.hogwartsmod.spell.effect.ImperioEffect;
import com.gabriel.hogwartsmod.spell.effect.PetrifiedEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, HogwartsMod.MOD_ID);

    public static final RegistryObject<MobEffect> PETRIFIED = EFFECTS.register("petrificado", PetrifiedEffect::new);
    public static final RegistryObject<MobEffect> IMPERIO = EFFECTS.register("imperio", ImperioEffect::new);

    private ModEffects() {
    }
}
