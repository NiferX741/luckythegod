package fr.niferx.lucky.world;

import fr.niferx.lucky.LuckyMod;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, LuckyMod.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> LUCKY_STATUE =
            FEATURES.register("lucky_statue", () -> new LuckyStatueFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }
}
