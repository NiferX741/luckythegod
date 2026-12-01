package fr.niferx.lucky.item;

import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.client.FluffArmorModel;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Fur armor is a plain item with the humanoid-armor component. A second attributes()
 * call replaces the material modifiers, so the extra hearts are added on top of them.
 */
public class FluffArmorItem extends Item {
    public FluffArmorItem(ArmorType type, Properties properties) {
        super(withHealth(properties.humanoidArmor(FluffArmorMaterial.FLUFF, type), type));
    }

    private static Properties withHealth(Properties properties, ArmorType type) {
        Identifier id = Identifier.fromNamespaceAndPath(LuckyMod.MOD_ID, "fluff_health_" + type.getName());
        return properties.attributes(FluffArmorMaterial.FLUFF.createAttributes(type).withModifierAdded(
                Attributes.MAX_HEALTH,
                new AttributeModifier(id, 4.0D, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.bySlot(type.getSlot())));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private HumanoidModel<?> model;

            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntityRenderState state, ItemStack stack,
                                                                    EquipmentSlot slot, HumanoidModel<?> original) {
                if (this.model == null) {
                    this.model = new FluffArmorModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(FluffArmorModel.LAYER));
                }
                copyPose(original, this.model);
                showOnly(this.model, slot);
                ((FluffArmorModel) this.model).setCustomVisibility(slot);
                return this.model;
            }
        });
    }

    private static void copyPose(HumanoidModel<?> from, HumanoidModel<?> to) {
        copyPart(from.head, to.head);
        copyPart(from.hat, to.hat);
        copyPart(from.body, to.body);
        copyPart(from.rightArm, to.rightArm);
        copyPart(from.leftArm, to.leftArm);
        copyPart(from.rightLeg, to.rightLeg);
        copyPart(from.leftLeg, to.leftLeg);
    }

    private static void copyPart(ModelPart from, ModelPart to) {
        to.x = from.x;
        to.y = from.y;
        to.z = from.z;
        to.xRot = from.xRot;
        to.yRot = from.yRot;
        to.zRot = from.zRot;
        to.xScale = from.xScale;
        to.yScale = from.yScale;
        to.zScale = from.zScale;
    }

    private static void showOnly(HumanoidModel<?> armor, EquipmentSlot slot) {
        armor.head.visible = false;
        armor.hat.visible = false;
        armor.body.visible = false;
        armor.rightArm.visible = false;
        armor.leftArm.visible = false;
        armor.rightLeg.visible = false;
        armor.leftLeg.visible = false;
        switch (slot) {
            case HEAD -> {
                armor.head.visible = true;
                armor.hat.visible = true;
            }
            case CHEST -> {
                armor.body.visible = true;
                armor.rightArm.visible = true;
                armor.leftArm.visible = true;
            }
            case LEGS -> {
                armor.body.visible = true;
                armor.rightLeg.visible = true;
                armor.leftLeg.visible = true;
            }
            case FEET -> {
                armor.rightLeg.visible = true;
                armor.leftLeg.visible = true;
            }
            default -> {
            }
        }
    }

    public static boolean wearingFullSet(Player player) {
        return isFluff(player.getItemBySlot(EquipmentSlot.HEAD))
                && isFluff(player.getItemBySlot(EquipmentSlot.CHEST))
                && isFluff(player.getItemBySlot(EquipmentSlot.LEGS))
                && isFluff(player.getItemBySlot(EquipmentSlot.FEET));
    }

    private static boolean isFluff(ItemStack stack) {
        return stack.getItem() instanceof FluffArmorItem;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.lucky.fluff_armor.tooltip").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.lucky.fluff_armor.hearts").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.lucky.fluff_armor.set").withStyle(ChatFormatting.GOLD));
    }
}
