package fr.niferx.lucky.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.entity.LuckyEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.entity.MobEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class LuckyRenderer<T extends MobEntity> extends MobRenderer<T, LuckyModel<T>> {
    private static final ResourceLocation CALM = new ResourceLocation(LuckyMod.MOD_ID, "textures/entity/lucky.png");
    private static final ResourceLocation ENRAGED = new ResourceLocation(LuckyMod.MOD_ID, "textures/entity/lucky_enraged.png");

    private final float modelScale;

    public LuckyRenderer(EntityRendererManager manager, float modelScale, float shadow) {
        super(manager, new LuckyModel<T>(), shadow);
        this.modelScale = modelScale;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        if (entity instanceof LuckyEntity && ((LuckyEntity) entity).getPhase() >= 1) {
            return ENRAGED;
        }
        return CALM;
    }

    @Override
    protected void scale(T entity, MatrixStack poseStack, float partialTick) {
        float scale = this.modelScale;
        if (entity instanceof LuckyEntity) {
            LuckyEntity lucky = (LuckyEntity) entity;
            if (lucky.getPhase() >= 2) {
                scale *= 1.05F;
            }
            if (lucky.getAttackMode() == LuckyEntity.MODE_SPIN) {
                scale *= 1.0F + MathHelper.sin((entity.tickCount + partialTick) * 0.7F) * 0.05F;
            }
        }
        poseStack.scale(scale, scale, scale);
    }
}
