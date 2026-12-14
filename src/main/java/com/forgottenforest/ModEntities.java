package com.forgottenforest;

import com.forgottenforest.entity.Forgotten;
import com.forgottenforest.entity.Watcher;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ForgottenForest.MODID);

    public static final RegistryObject<EntityType<Forgotten>> FORGOTTEN = ENTITIES.register("forgotten",
            () -> EntityType.Builder.of(Forgotten::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .build(ForgottenForest.MODID + ":forgotten"));

    /** MISC — не спавнится натурально, появляется только через срубленный лес. */
    public static final RegistryObject<EntityType<Watcher>> WATCHER = ENTITIES.register("watcher",
            () -> EntityType.Builder.of(Watcher::new, MobCategory.MISC)
                    .sized(0.6F, 2.0F)
                    .build(ForgottenForest.MODID + ":watcher"));

    private ModEntities() {}
}
