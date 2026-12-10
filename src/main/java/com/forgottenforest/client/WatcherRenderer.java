package com.forgottenforest.client;

import com.forgottenforest.ForgottenForest;
import com.forgottenforest.entity.Watcher;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class WatcherRenderer extends HumanoidMobRenderer<Watcher, HumanoidModel<Watcher>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ForgottenForest.MODID, "textures/entity/watcher.png");

    public WatcherRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(Watcher entity) {
        return TEXTURE;
    }
}
