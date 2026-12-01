package fr.niferx.lucky.world;

import fr.niferx.lucky.LuckyMod;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.placement.NoPlacementConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, LuckyMod.MOD_ID);

    public static final RegistryObject<Feature<NoFeatureConfig>> LUCKY_STATUE =
            FEATURES.register("lucky_statue", LuckyStatueFeature::new);

    private ModFeatures() {
    }

    public static void onBiomeLoad(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (category == Biome.Category.NETHER || category == Biome.Category.THEEND
                || category == Biome.Category.OCEAN || category == Biome.Category.RIVER) {
            return;
        }
        event.getGeneration().getFeatures(GenerationStage.Decoration.SURFACE_STRUCTURES).add(() ->
                LUCKY_STATUE.get().configured(NoFeatureConfig.INSTANCE)
                        .decorated(Placement.HEIGHTMAP.configured(NoPlacementConfig.INSTANCE))
                        .decorated(Placement.SQUARE.configured(NoPlacementConfig.INSTANCE)));
    }
}
