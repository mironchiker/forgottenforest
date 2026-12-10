package com.forgottenforest.client;

import com.forgottenforest.ForgottenForest;
import com.forgottenforest.entity.Forgotten;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ForgottenRenderer extends HumanoidMobRenderer<Forgotten, ZombieModel<Forgotten>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ForgottenForest.MODID, "textures/entity/forgotten.png");

    public ForgottenRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(Forgotten entity) {
        return TEXTURE;
    }
}
