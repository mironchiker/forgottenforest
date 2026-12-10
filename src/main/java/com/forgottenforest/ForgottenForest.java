package com.forgottenforest;

import com.forgottenforest.entity.Watcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ForgottenForest.MODID)
public class ForgottenForest {
    public static final String MODID = "forgottenforest";
    public static final int LOGS_PER_WATCHER = 30;
    private static final String LOGS_KEY = MODID + ":logs_cut";

    public ForgottenForest() {
        ModEntities.ENTITIES.register(FMLJavaModLoadingContext.get().getModEventBus());
        MinecraftForge.EVENT_BUS.register(new TreeListener());
    }

    /** Считает срубленные брёвна. Слишком много срубленного леса — и кто-то начинает смотреть. */
    public static class TreeListener {
        @SubscribeEvent
        public void onLogBroken(BlockEvent.BreakEvent event) {
            if (!(event.getPlayer() instanceof ServerPlayer player)) return;
            if (player.isCreative()) return;
            if (!event.getState().is(BlockTags.LOGS)) return;
            if (!(event.getLevel() instanceof ServerLevel level)) return;

            CompoundTag data = player.getPersistentData();
            int cut = data.getInt(LOGS_KEY) + 1;
            if (cut < LOGS_PER_WATCHER) {
                data.putInt(LOGS_KEY, cut);
                return;
            }
            data.putInt(LOGS_KEY, 0);
            Watcher.trySummon(level, player);
        }
    }
}
