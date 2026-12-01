package fr.niferx.lucky.item;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class CollarItem extends Item {
    public CollarItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, World level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof PlayerEntity) || entity.isSpectator()) {
            return;
        }
        PlayerEntity player = (PlayerEntity) entity;
        if (player.tickCount % 40 == 0) {
            player.addEffect(new EffectInstance(Effects.LUCK, 100, 0, true, false));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("item.lucky.collar.tooltip").withStyle(TextFormatting.GRAY));
    }
}
