package fr.niferx.lucky.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import fr.niferx.lucky.client.FluffArmorModel;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FluffArmorItem extends ArmorItem {
    /** Two extra hearts on each piece. UUIDs differ per slot so the bonuses stack. */
    private static final Map<EquipmentSlotType, UUID> HEALTH_IDS = new HashMap<EquipmentSlotType, UUID>();

    static {
        HEALTH_IDS.put(EquipmentSlotType.FEET, UUID.fromString("6a1c0e40-7b21-4d5a-9c10-f11a0b220001"));
        HEALTH_IDS.put(EquipmentSlotType.LEGS, UUID.fromString("6a1c0e40-7b21-4d5a-9c10-f11a0b220002"));
        HEALTH_IDS.put(EquipmentSlotType.CHEST, UUID.fromString("6a1c0e40-7b21-4d5a-9c10-f11a0b220003"));
        HEALTH_IDS.put(EquipmentSlotType.HEAD, UUID.fromString("6a1c0e40-7b21-4d5a-9c10-f11a0b220004"));
    }

    private final EquipmentSlotType slot;

    public FluffArmorItem(EquipmentSlotType slot, Properties properties) {
        super(FluffArmorMaterial.FLUFF, slot, properties);
        this.slot = slot;
    }

    @Override
    public boolean isFireResistant() {
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <A extends BipedModel<?>> A getArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlotType slot, A defaultModel) {
        FluffArmorModel model = FluffArmorModel.get();
        copyArmorPose(defaultModel, model);
        model.setAllVisible(false);
        if (slot == EquipmentSlotType.HEAD) {
            model.head.visible = true;
            model.hat.visible = true;
        } else if (slot == EquipmentSlotType.CHEST) {
            model.body.visible = true;
            model.rightArm.visible = true;
            model.leftArm.visible = true;
        } else if (slot == EquipmentSlotType.LEGS) {
            model.body.visible = true;
            model.rightLeg.visible = true;
            model.leftLeg.visible = true;
        } else if (slot == EquipmentSlotType.FEET) {
            model.rightLeg.visible = true;
            model.leftLeg.visible = true;
        }
        model.setCustomVisibility(slot);
        return (A) model;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void copyArmorPose(BipedModel from, BipedModel to) {
        from.copyPropertiesTo(to);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlotType slot) {
        Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create(super.getDefaultAttributeModifiers(slot));
        if (slot == this.slot) {
            modifiers.put(Attributes.MAX_HEALTH, new AttributeModifier(
                    HEALTH_IDS.get(slot), "Lucky fluff health", 4.0D, AttributeModifier.Operation.ADDITION));
        }
        return modifiers;
    }

    @Override
    public void inventoryTick(ItemStack stack, World level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof PlayerEntity) || entity.isSpectator()) {
            return;
        }
        PlayerEntity player = (PlayerEntity) entity;
        if (player.getItemBySlot(this.slot) != stack || player.tickCount % 40 != 0) {
            return;
        }
        if (!wearingFullSet(player)) {
            return;
        }
        grant(player, Effects.DAMAGE_BOOST, 1);
        grant(player, Effects.MOVEMENT_SPEED, 1);
        grant(player, Effects.DAMAGE_RESISTANCE, 1);
        grant(player, Effects.REGENERATION, 0);
        grant(player, Effects.LUCK, 1);
    }

    private static void grant(PlayerEntity player, Effect effect, int amplifier) {
        player.addEffect(new EffectInstance(effect, 120, amplifier, false, false, true));
    }

    public static boolean wearingFullSet(PlayerEntity player) {
        return isFluff(player.getItemBySlot(EquipmentSlotType.HEAD))
                && isFluff(player.getItemBySlot(EquipmentSlotType.CHEST))
                && isFluff(player.getItemBySlot(EquipmentSlotType.LEGS))
                && isFluff(player.getItemBySlot(EquipmentSlotType.FEET));
    }

    private static boolean isFluff(ItemStack stack) {
        return stack.getItem() instanceof FluffArmorItem;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("item.lucky.fluff_armor.tooltip").withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("item.lucky.fluff_armor.hearts").withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("item.lucky.fluff_armor.set").withStyle(TextFormatting.GOLD));
    }
}
