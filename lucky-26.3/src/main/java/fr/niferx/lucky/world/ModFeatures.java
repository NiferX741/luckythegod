package fr.niferx.lucky.world;

import com.mojang.serialization.MapCodec;
import fr.niferx.lucky.LuckyMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES =
            DeferredRegister.create(Registries.FEATURE_TYPE, LuckyMod.MOD_ID);

    public static final RegistryObject<MapCodec<LuckyStatueFeature>> LUCKY_STATUE =
            FEATURE_TYPES.register("lucky_statue", () -> LuckyStatueFeature.CODEC);

    private ModFeatures() {
    }
}
