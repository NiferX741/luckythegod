package fr.niferx.lucky.client;

import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.entity.LuckyEntity;
import fr.niferx.lucky.entity.SqueakyBallEntity;
import fr.niferx.lucky.registry.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.SpriteRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = LuckyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LuckyClient {
    private LuckyClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.LUCKY.get(),
                manager -> new LuckyRenderer<LuckyEntity>(manager, 1.0F, 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.LUCKY_COMPANION.get(),
                manager -> new LuckyRenderer<>(manager, 1.0F, 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.LUCKY_PUP.get(),
                manager -> new LuckyRenderer<>(manager, 0.55F, 0.25F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.SQUEAKY_BALL.get(),
                manager -> new SpriteRenderer<SqueakyBallEntity>(manager, Minecraft.getInstance().getItemRenderer(), 1.35F, false));
    }
}
