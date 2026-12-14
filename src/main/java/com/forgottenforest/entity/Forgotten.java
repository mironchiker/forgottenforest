package com.forgottenforest.entity;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Забытый. Медленный зомби из леса. Замирает, когда на него смотрят.
 */
public class Forgotten extends Zombie {

    public Forgotten(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        Level level = this.getLevel();
        if (level.isClientSide) return;

        Player player = level.getNearestPlayer(this, 16.0);
        if (player != null && Watcher.isLookingAt(player, this, level)) {
            this.getNavigation().stop();
            this.setTarget(null);
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition());
        }
    }
}
