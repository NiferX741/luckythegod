package fr.niferx.lucky.registry;

import fr.niferx.lucky.LuckyMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, LuckyMod.MOD_ID);

    public static final RegistryObject<SoundEvent> LUCKY_BOSS = SOUNDS.register("lucky_boss",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(LuckyMod.MOD_ID, "lucky_boss")));

    private ModSounds() {
    }
}
