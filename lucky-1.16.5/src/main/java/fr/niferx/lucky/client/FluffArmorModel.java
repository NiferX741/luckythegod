package fr.niferx.lucky.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;

/**
 * The same bulky dog-warrior armor as the 1.18 mod, built with 1.16 model parts.
 */
public class FluffArmorModel extends BipedModel<LivingEntity> {
    private static FluffArmorModel instance;

    private final ModelRenderer muzzle;
    private final ModelRenderer nose;
    private final ModelRenderer leftCheek;
    private final ModelRenderer rightCheek;
    private final ModelRenderer ruff;
    private final ModelRenderer chestPlate;
    private final ModelRenderer waistPlate;
    private final ModelRenderer rightPauldron;
    private final ModelRenderer leftPauldron;
    private final ModelRenderer rightCuff;
    private final ModelRenderer leftCuff;
    private final ModelRenderer rightKnee;
    private final ModelRenderer leftKnee;
    private final ModelRenderer rightBootCuff;
    private final ModelRenderer leftBootCuff;

    public FluffArmorModel() {
        super(RenderType::entityCutoutNoCull, 1.0F, 0.0F, 128, 64);

        this.leftCheek = this.box(this.head, 64, 14, 3.7F, -3.35F, -0.55F);
        this.leftCheek.addBox(-0.2F, -2.9F, -2.4F, 2.4F, 5.2F, 4.8F, 0.22F);
        this.rightCheek = this.box(this.head, 64, 14, -3.7F, -3.35F, -0.55F);
        this.rightCheek.addBox(-2.2F, -2.9F, -2.4F, 2.4F, 5.2F, 4.8F, 0.22F);
        this.muzzle = this.box(this.head, 82, 0, 0.0F, -2.15F, -4.1F);
        this.muzzle.addBox(-2.8F, -1.6F, -2.35F, 5.6F, 3.4F, 2.6F, 0.12F);
        this.nose = this.box(this.head, 102, 0, 0.0F, -2.75F, -6.65F);
        this.nose.addBox(-1.45F, -0.9F, -0.8F, 2.9F, 1.8F, 1.0F, 0.08F);
        this.addEar(this.head, 2.7F, -0.19F);
        this.addEar(this.head, -2.7F, 0.19F);

        this.ruff = this.box(this.body, 64, 24, 0.0F, 0.0F, 0.0F);
        this.ruff.addBox(-5.3F, -1.8F, -3.0F, 10.6F, 4.5F, 6.0F, 0.28F);
        this.chestPlate = this.box(this.body, 64, 36, 0.0F, 0.0F, 0.0F);
        this.chestPlate.addBox(-4.4F, 2.2F, -3.05F, 8.8F, 6.2F, 1.1F, 0.08F);
        this.waistPlate = this.box(this.body, 86, 36, 0.0F, 0.0F, 0.0F);
        this.waistPlate.addBox(-4.55F, 8.1F, -3.0F, 9.1F, 3.2F, 1.0F, 0.08F);

        this.rightPauldron = this.box(this.rightArm, 96, 14, 0.0F, 0.0F, 0.0F);
        this.rightPauldron.addBox(-4.0F, -3.15F, -3.0F, 6.0F, 5.0F, 6.0F, 0.18F);
        this.leftPauldron = this.box(this.leftArm, 96, 14, 0.0F, 0.0F, 0.0F);
        this.leftPauldron.addBox(-2.0F, -3.15F, -3.0F, 6.0F, 5.0F, 6.0F, 0.18F);
        this.rightCuff = this.box(this.rightArm, 106, 28, 0.0F, 0.0F, 0.0F);
        this.rightCuff.addBox(-3.45F, 6.7F, -2.55F, 5.0F, 4.0F, 5.0F, 0.18F);
        this.leftCuff = this.box(this.leftArm, 106, 28, 0.0F, 0.0F, 0.0F);
        this.leftCuff.addBox(-1.55F, 6.7F, -2.55F, 5.0F, 4.0F, 5.0F, 0.18F);

        this.rightKnee = this.box(this.rightLeg, 64, 46, 0.0F, 0.0F, 0.0F);
        this.rightKnee.addBox(-2.7F, 3.7F, -3.35F, 5.4F, 4.4F, 1.8F, 0.12F);
        this.leftKnee = this.box(this.leftLeg, 64, 46, 0.0F, 0.0F, 0.0F);
        this.leftKnee.addBox(-2.7F, 3.7F, -3.35F, 5.4F, 4.4F, 1.8F, 0.12F);
        this.rightBootCuff = this.box(this.rightLeg, 78, 46, 0.0F, 0.0F, 0.0F);
        this.rightBootCuff.addBox(-2.6F, 7.2F, -2.6F, 5.2F, 3.3F, 5.2F, 0.12F);
        this.leftBootCuff = this.box(this.leftLeg, 78, 46, 0.0F, 0.0F, 0.0F);
        this.leftBootCuff.addBox(-2.6F, 7.2F, -2.6F, 5.2F, 3.3F, 5.2F, 0.12F);
    }

    public static FluffArmorModel get() {
        if (instance == null) {
            instance = new FluffArmorModel();
        }
        return instance;
    }

    private ModelRenderer box(ModelRenderer parent, int u, int v, float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.setPos(x, y, z);
        parent.addChild(part);
        return part;
    }

    private void addEar(ModelRenderer head, float x, float roll) {
        ModelRenderer ear = new ModelRenderer(this);
        ear.setPos(x, -7.35F, -0.15F);
        ear.xRot = -0.08F;
        ear.zRot = roll;
        ear.texOffs(64, 0).addBox(-1.6F, -3.55F, -1.0F, 3.2F, 3.8F, 2.0F, 0.12F);
        ear.texOffs(64, 8).addBox(-1.1F, -4.9F, -0.75F, 2.2F, 1.9F, 1.5F, 0.08F);
        ModelRenderer inner = new ModelRenderer(this, 76, 0);
        inner.addBox(-0.95F, -3.0F, -1.18F, 1.9F, 2.5F, 0.28F);
        ear.addChild(inner);
        head.addChild(ear);
    }

    public void setCustomVisibility(EquipmentSlotType slot) {
        boolean headPiece = slot == EquipmentSlotType.HEAD;
        this.muzzle.visible = headPiece;
        this.nose.visible = headPiece;
        this.leftCheek.visible = headPiece;
        this.rightCheek.visible = headPiece;

        boolean chestPiece = slot == EquipmentSlotType.CHEST;
        this.ruff.visible = chestPiece;
        this.chestPlate.visible = chestPiece;
        this.waistPlate.visible = chestPiece;
        this.rightPauldron.visible = chestPiece;
        this.leftPauldron.visible = chestPiece;
        this.rightCuff.visible = chestPiece;
        this.leftCuff.visible = chestPiece;

        boolean legsPiece = slot == EquipmentSlotType.LEGS;
        this.rightKnee.visible = legsPiece;
        this.leftKnee.visible = legsPiece;

        boolean feetPiece = slot == EquipmentSlotType.FEET;
        this.rightBootCuff.visible = feetPiece;
        this.leftBootCuff.visible = feetPiece;
    }
}
