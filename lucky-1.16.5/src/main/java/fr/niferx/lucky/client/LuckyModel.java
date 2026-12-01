package fr.niferx.lucky.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.niferx.lucky.entity.LuckyCompanionEntity;
import fr.niferx.lucky.entity.LuckyEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.util.math.MathHelper;

/**
 * Blocky white miniature spitz. Same proportions as the 1.18 model.
 */
public class LuckyModel<T extends LivingEntity> extends EntityModel<T> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tongue;
    private final ModelRenderer tail;
    private final ModelRenderer earL;
    private final ModelRenderer earR;
    private final ModelRenderer earLIn;
    private final ModelRenderer earRIn;
    private final ModelRenderer browL;
    private final ModelRenderer browR;
    private final ModelRenderer tag;
    private final ModelRenderer legFL;
    private final ModelRenderer legFR;
    private final ModelRenderer legBL;
    private final ModelRenderer legBR;

    public LuckyModel() {
        this.texWidth = 128;
        this.texHeight = 64;

        this.body = new ModelRenderer(this);
        this.body.setPos(0.0F, 16.4F, 0.0F);
        this.body.texOffs(0, 0).addBox(-6.0F, -5.6F, -5.5F, 12.0F, 10.6F, 11.0F);
        this.body.texOffs(0, 24).addBox(-7.0F, -4.6F, -4.2F, 14.0F, 8.4F, 8.6F);

        ModelRenderer ruff = this.part(this.body, 48, 16, 0.0F, -3.6F, -4.8F);
        ruff.xRot = 0.35F;
        ruff.addBox(-6.6F, -3.6F, -3.4F, 13.2F, 7.2F, 6.6F);

        this.head = this.part(this.body, 48, 0, 0.0F, -7.4F, -3.2F);
        this.head.xRot = 0.05F;
        this.head.addBox(-4.0F, -5.2F, -3.8F, 8.0F, 6.0F, 6.4F);

        ModelRenderer cheekL = this.part(this.head, 80, 0, 3.3F, -2.0F, -1.4F);
        cheekL.yRot = 0.15F;
        cheekL.addBox(0.0F, -1.8F, -1.8F, 2.6F, 3.6F, 3.6F);
        ModelRenderer cheekR = this.part(this.head, 80, 0, -3.3F, -2.0F, -1.4F);
        cheekR.yRot = -0.15F;
        cheekR.addBox(-2.6F, -1.8F, -1.8F, 2.6F, 3.6F, 3.6F);

        ModelRenderer snout = this.part(this.head, 96, 0, 0.0F, -1.05F, -3.6F);
        snout.xRot = 0.2F;
        snout.addBox(-1.45F, -1.2F, -2.3F, 2.9F, 2.15F, 2.4F);
        ModelRenderer nose = this.part(this.head, 98, 50, 0.0F, -1.7F, -6.15F);
        nose.xRot = 0.15F;
        nose.addBox(-0.85F, -0.7F, -0.55F, 1.7F, 1.25F, 0.8F);

        this.tongue = this.part(this.head, 60, 50, 0.0F, 0.15F, -5.15F);
        this.tongue.xRot = 0.95F;
        this.tongue.addBox(-0.55F, 0.0F, -0.9F, 1.1F, 0.4F, 1.15F);

        this.earL = this.part(this.head, 108, 0, 2.35F, -4.7F, -0.4F);
        this.earL.xRot = -0.15F;
        this.earL.yRot = -0.2F;
        this.earL.zRot = 0.42F;
        this.earL.addBox(-1.15F, -2.6F, -0.7F, 2.3F, 2.8F, 1.5F);
        this.earR = this.part(this.head, 108, 0, -2.35F, -4.7F, -0.4F);
        this.earR.xRot = -0.15F;
        this.earR.yRot = 0.2F;
        this.earR.zRot = -0.42F;
        this.earR.addBox(-1.15F, -2.6F, -0.7F, 2.3F, 2.8F, 1.5F);

        this.earLIn = this.part(this.head, 60, 50, 2.35F, -4.55F, -0.95F);
        this.earLIn.xRot = -0.15F;
        this.earLIn.yRot = -0.2F;
        this.earLIn.zRot = 0.42F;
        this.earLIn.addBox(-0.75F, -1.9F, -0.3F, 1.5F, 1.9F, 0.4F);
        this.earRIn = this.part(this.head, 60, 50, -2.35F, -4.55F, -0.95F);
        this.earRIn.xRot = -0.15F;
        this.earRIn.yRot = 0.2F;
        this.earRIn.zRot = -0.42F;
        this.earRIn.addBox(-0.75F, -1.9F, -0.3F, 1.5F, 1.9F, 0.4F);

        this.part(this.head, 82, 50, 1.75F, -3.05F, -4.15F).addBox(-0.6F, -0.8F, -0.25F, 1.25F, 1.6F, 0.45F);
        this.part(this.head, 82, 50, -1.75F, -3.05F, -4.15F).addBox(-0.65F, -0.8F, -0.25F, 1.25F, 1.6F, 0.45F);

        this.browL = this.part(this.head, 112, 50, 1.85F, -4.15F, -3.65F);
        this.browL.zRot = 0.55F;
        this.browL.addBox(-0.95F, -0.28F, -0.25F, 1.8F, 0.5F, 0.35F);
        this.browR = this.part(this.head, 112, 50, -1.85F, -4.15F, -3.65F);
        this.browR.zRot = -0.55F;
        this.browR.addBox(-0.85F, -0.28F, -0.25F, 1.8F, 0.5F, 0.35F);

        ModelRenderer collar = this.part(this.body, 0, 50, 0.0F, 0.4F, -4.6F);
        collar.xRot = 0.55F;
        collar.addBox(-4.4F, -1.15F, -2.2F, 8.8F, 2.3F, 4.4F);
        this.tag = this.part(collar, 42, 50, 0.0F, 1.2F, -1.9F);
        this.tag.xRot = 0.35F;
        this.tag.addBox(-0.75F, 0.0F, -0.28F, 1.5F, 2.1F, 0.55F);

        this.tail = this.part(this.body, 48, 32, 0.0F, -4.0F, 3.4F);
        this.tail.xRot = 0.15F;
        this.tail.addBox(-1.25F, -3.1F, -1.15F, 2.5F, 3.3F, 2.5F);
        ModelRenderer tail2 = this.part(this.tail, 60, 32, 0.0F, -3.3F, -1.5F);
        tail2.xRot = -0.15F;
        tail2.addBox(-2.0F, -2.15F, -1.8F, 4.0F, 3.7F, 3.5F);
        ModelRenderer tail3 = this.part(this.tail, 78, 32, 0.0F, -2.5F, -4.2F);
        tail3.xRot = -0.25F;
        tail3.addBox(-2.55F, -1.9F, -2.1F, 5.1F, 3.7F, 4.0F);

        this.legFL = this.part(this.body, 100, 32, 2.7F, 4.3F, -2.4F);
        this.legFL.addBox(-1.05F, 0.0F, -1.05F, 2.1F, 3.4F, 2.1F);
        this.legFR = this.part(this.body, 100, 32, -2.7F, 4.3F, -2.4F);
        this.legFR.addBox(-1.05F, 0.0F, -1.05F, 2.1F, 3.4F, 2.1F);
        this.legBL = this.part(this.body, 100, 32, 2.8F, 4.3F, 2.8F);
        this.legBL.addBox(-1.05F, 0.0F, -1.05F, 2.1F, 3.4F, 2.1F);
        this.legBR = this.part(this.body, 100, 32, -2.8F, 4.3F, 2.8F);
        this.legBR.addBox(-1.05F, 0.0F, -1.05F, 2.1F, 3.4F, 2.1F);
    }

    private ModelRenderer part(ModelRenderer parent, int u, int v, float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.setPos(x, y, z);
        parent.addChild(part);
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        int mode = 0;
        int phase = 0;
        if (entity instanceof LuckyEntity) {
            LuckyEntity lucky = (LuckyEntity) entity;
            mode = lucky.getAttackMode();
            phase = lucky.getPhase();
        }
        boolean mad = phase >= 1;

        this.body.xRot = 0.0F;
        this.body.yRot = 0.0F;
        this.body.zRot = 0.0F;
        this.body.y = 16.4F + MathHelper.sin(ageInTicks * 0.18F) * 0.12F;

        float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.legFL.xRot = swing;
        this.legBR.xRot = swing;
        this.legFR.xRot = -swing;
        this.legBL.xRot = -swing;

        this.head.xRot = 0.05F + headPitch * ((float) Math.PI / 180.0F);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.zRot = 0.0F;

        float pin = mad ? 0.45F : 0.0F;
        float twitch = MathHelper.sin(ageInTicks * 0.13F) * 0.04F;
        this.earL.xRot = -0.15F - pin + twitch;
        this.earR.xRot = -0.15F - pin + twitch;
        this.earL.yRot = -0.2F;
        this.earR.yRot = 0.2F;
        this.earL.zRot = 0.42F + pin;
        this.earR.zRot = -0.42F - pin;
        this.earLIn.xRot = this.earL.xRot;
        this.earRIn.xRot = this.earR.xRot;
        this.earLIn.yRot = this.earL.yRot;
        this.earRIn.yRot = this.earR.yRot;
        this.earLIn.zRot = this.earL.zRot;
        this.earRIn.zRot = this.earR.zRot;

        this.browL.visible = mad;
        this.browR.visible = mad;

        float wagSpeed = mad ? 0.45F : 0.25F;
        float wag = mad ? 0.42F : 0.28F;
        if (mode == LuckyEntity.MODE_ZOOMIES) {
            wagSpeed = 0.85F;
            wag = 0.6F;
            this.body.zRot = MathHelper.sin(ageInTicks * 1.3F) * 0.08F;
        }
        this.tail.xRot = 0.15F;
        this.tail.yRot = MathHelper.cos(ageInTicks * wagSpeed) * wag;
        this.tail.zRot = 0.0F;

        this.tongue.xRot = 0.95F;
        this.tongue.z = -5.15F;
        this.tag.zRot = MathHelper.sin(ageInTicks * 0.2F) * 0.08F;

        boolean sitting = entity instanceof TameableEntity && ((TameableEntity) entity).isInSittingPose();
        boolean companionBark = entity instanceof LuckyCompanionEntity && ((LuckyCompanionEntity) entity).isBarking();
        if (sitting) {
            this.body.y = 19.4F;
            this.legFL.xRot = -1.05F;
            this.legFR.xRot = -1.05F;
            this.legBL.xRot = 1.35F;
            this.legBR.xRot = 1.35F;
            this.tail.yRot = MathHelper.cos(ageInTicks * 0.6F) * 0.55F;
            this.tongue.xRot = 1.15F;
        }
        if (mode == LuckyEntity.MODE_BARK || companionBark) {
            this.head.xRot += -0.55F + MathHelper.sin(ageInTicks) * 0.15F;
            this.tongue.xRot = 1.2F;
            this.tongue.z = -5.7F;
        } else if (mode == LuckyEntity.MODE_LIGHTNING) {
            this.head.xRot += -0.85F;
            this.tongue.xRot = 1.25F;
            this.tongue.z = -5.7F;
            this.body.zRot = MathHelper.sin(ageInTicks * 1.6F) * 0.05F;
        } else if (mode == LuckyEntity.MODE_LUNGE) {
            this.body.xRot = 0.55F;
            this.head.xRot += 0.3F;
        } else if (mode == LuckyEntity.MODE_SPIN) {
            this.body.xRot = 0.15F;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
