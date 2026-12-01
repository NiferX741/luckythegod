package fr.niferx.lucky.registry;

import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.item.CollarItem;
import fr.niferx.lucky.item.FluffArmorItem;
import fr.niferx.lucky.item.LuckyWhistleItem;
import fr.niferx.lucky.item.SqueakyBallItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Consumer;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, LuckyMod.MOD_ID);

    public static final RegistryObject<Item> WHISTLE = ITEMS.register("whistle",
            () -> new LuckyWhistleItem(new Item.Properties().setId(ITEMS.key("whistle")).stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> COLLAR = ITEMS.register("collar",
            () -> new CollarItem(new Item.Properties().setId(ITEMS.key("collar")).stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> FLUFF = ITEMS.register("fluff",
            () -> new Item(new Item.Properties().setId(ITEMS.key("fluff"))) {
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                            Consumer<Component> tooltip, TooltipFlag flag) {
                    tooltip.accept(Component.translatable("item.lucky.fluff.tooltip").withStyle(ChatFormatting.GRAY));
                }
            });

    public static final RegistryObject<Item> FLUFF_HELMET = ITEMS.register("fluff_helmet",
            () -> new FluffArmorItem(ArmorType.HELMET, armorProperties("fluff_helmet")));

    public static final RegistryObject<Item> FLUFF_CHESTPLATE = ITEMS.register("fluff_chestplate",
            () -> new FluffArmorItem(ArmorType.CHESTPLATE, armorProperties("fluff_chestplate")));

    public static final RegistryObject<Item> FLUFF_LEGGINGS = ITEMS.register("fluff_leggings",
            () -> new FluffArmorItem(ArmorType.LEGGINGS, armorProperties("fluff_leggings")));

    public static final RegistryObject<Item> FLUFF_BOOTS = ITEMS.register("fluff_boots",
            () -> new FluffArmorItem(ArmorType.BOOTS, armorProperties("fluff_boots")));

    public static final RegistryObject<Item> SQUEAKY_BALL = ITEMS.register("squeaky_ball",
            () -> new SqueakyBallItem(new Item.Properties().setId(ITEMS.key("squeaky_ball")).stacksTo(16)));

    public static final RegistryObject<Item> LUCKY_SPAWN_EGG = ITEMS.register("lucky_spawn_egg",
            () -> new SpawnEggItem(new Item.Properties().setId(ITEMS.key("lucky_spawn_egg")).spawnEgg(ModEntities.LUCKY.get())));

    public static final RegistryObject<Item> LUCKY_PUP_SPAWN_EGG = ITEMS.register("lucky_pup_spawn_egg",
            () -> new SpawnEggItem(new Item.Properties().setId(ITEMS.key("lucky_pup_spawn_egg")).spawnEgg(ModEntities.LUCKY_PUP.get())));

    private static Item.Properties armorProperties(String name) {
        return new Item.Properties().setId(ITEMS.key(name)).stacksTo(1).rarity(Rarity.EPIC).fireResistant();
    }

    private ModItems() {
    }
}
