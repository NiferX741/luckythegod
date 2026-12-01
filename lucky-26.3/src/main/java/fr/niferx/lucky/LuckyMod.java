package fr.niferx.lucky;

import fr.niferx.lucky.client.LuckyClient;
import fr.niferx.lucky.config.LuckyConfig;
import fr.niferx.lucky.item.LuckyBuffs;
import fr.niferx.lucky.registry.ModEntities;
import fr.niferx.lucky.registry.ModItems;
import fr.niferx.lucky.registry.ModSounds;
import fr.niferx.lucky.world.ModFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(LuckyMod.MOD_ID)
public final class LuckyMod {
    public static final String MOD_ID = "lucky";

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("lucky", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.lucky"))
            .icon(() -> new ItemStack(ModItems.WHISTLE.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.WHISTLE.get());
                output.accept(ModItems.COLLAR.get());
                output.accept(ModItems.FLUFF.get());
                output.accept(ModItems.FLUFF_HELMET.get());
                output.accept(ModItems.FLUFF_CHESTPLATE.get());
                output.accept(ModItems.FLUFF_LEGGINGS.get());
                output.accept(ModItems.FLUFF_BOOTS.get());
                output.accept(ModItems.SQUEAKY_BALL.get());
                output.accept(ModItems.LUCKY_SPAWN_EGG.get());
                output.accept(ModItems.LUCKY_PUP_SPAWN_EGG.get());
            })
            .build());

    public LuckyMod(FMLJavaModLoadingContext context) {
        var bus = context.getModBusGroup();
        ModEntities.ENTITIES.register(bus);
        ModItems.ITEMS.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModFeatures.FEATURE_TYPES.register(bus);
        TABS.register(bus);
        EntityAttributeCreationEvent.BUS.addListener(ModEntities::onAttributeCreation);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(event -> {
            if (event.side() == LogicalSide.SERVER) {
                LuckyBuffs.tick(event.player());
            }
        });
        context.registerConfig(ModConfig.Type.COMMON, LuckyConfig.SPEC);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            LuckyClient.register();
        }
    }
}
