package fr.niferx.lucky;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * The defeat advancement is what unlocks Lucky as a companion.
 */
public final class LuckyProgress {
    public static final Identifier DEFEAT_ID =
            Identifier.fromNamespaceAndPath(LuckyMod.MOD_ID, "defeat_lucky");

    private LuckyProgress() {
    }

    public static boolean hasDefeated(ServerPlayer player) {
        AdvancementProgress progress = progress(player);
        return progress != null && progress.isDone();
    }

    public static void grantDefeat(ServerPlayer player) {
        AdvancementHolder advancement = find(player);
        if (advancement == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
        if (progress.isDone()) {
            return;
        }
        for (String criterion : progress.getRemainingCriteria()) {
            player.getAdvancements().award(advancement, criterion);
        }
    }

    private static AdvancementProgress progress(ServerPlayer player) {
        AdvancementHolder advancement = find(player);
        if (advancement == null) {
            return null;
        }
        return player.getAdvancements().getOrStartProgress(advancement);
    }

    private static AdvancementHolder find(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        for (AdvancementHolder holder : server.getAdvancements().getAllAdvancements()) {
            if (DEFEAT_ID.equals(holder.id())) {
                return holder;
            }
        }
        return null;
    }
}
