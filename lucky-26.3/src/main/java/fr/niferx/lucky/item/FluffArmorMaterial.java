package fr.niferx.lucky.item;

import fr.niferx.lucky.LuckyMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;

import java.util.EnumMap;

/**
 * White spitz fur beaten into plates. Past netherite, because the coat is ridiculous.
 * Defense is feet, legs, chest, helmet, then the body slot used by animal armor.
 */
public final class FluffArmorMaterial {
    public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(
            ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("equipment_asset")),
            Identifier.fromNamespaceAndPath(LuckyMod.MOD_ID, "fluff"));

    public static final TagKey<Item> REPAIR = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(LuckyMod.MOD_ID, "fluff_repair"));

    public static final ArmorMaterial FLUFF = new ArmorMaterial(
            48,
            Util.make(new EnumMap<>(ArmorType.class), map -> {
                map.put(ArmorType.BOOTS, 6);
                map.put(ArmorType.LEGGINGS, 10);
                map.put(ArmorType.CHESTPLATE, 12);
                map.put(ArmorType.HELMET, 6);
                map.put(ArmorType.BODY, 8);
            }),
            28,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            6.0F,
            0.2F,
            REPAIR,
            ASSET);

    private FluffArmorMaterial() {
    }
}
