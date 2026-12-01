package fr.niferx.lucky.item;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Collar luck and the full fluff-armor set. Worn armor no longer receives an inventory tick,
 * so both effects are refreshed from the player tick.
 */
public final class LuckyBuffs {
    private LuckyBuffs() {
    }

    public static void tick(Player player) {
        if (player.isSpectator() || player.tickCount % 40 != 0 || !(player instanceof ServerPlayer)) {
            return;
        }
        if (hasCollar(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 100, 0, true, false, true));
        }
        if (FluffArmorItem.wearingFullSet(player)) {
            grant(player, MobEffects.STRENGTH, 1);
            grant(player, MobEffects.SPEED, 1);
            grant(player, MobEffects.RESISTANCE, 1);
            grant(player, MobEffects.REGENERATION, 0);
            grant(player, MobEffects.LUCK, 1);
        }
    }

    private static void grant(Player player, Holder<MobEffect> effect, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, 120, amplifier, false, false, true));
    }

    private static boolean hasCollar(Player player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            if (inventory.getItem(slot).getItem() instanceof CollarItem) {
                return true;
            }
        }
        ItemStack offhand = inventory.getItem(Inventory.SLOT_OFFHAND);
        if (offhand.getItem() instanceof CollarItem) {
            return true;
        }
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (player.getItemBySlot(slot).getItem() instanceof CollarItem) {
                return true;
            }
        }
        return false;
    }
}
