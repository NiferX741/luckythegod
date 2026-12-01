package fr.niferx.lucky.client;

import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.entity.LuckyEntity;
import fr.niferx.lucky.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = LuckyMod.MOD_ID, value = Dist.CLIENT)
public final class LuckyBossMusic {
    private static final double RANGE = 48.0D;
    private static LuckyBossTrack current;

    private LuckyBossMusic() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        if (!bossNearby(minecraft)) {
            return;
        }
        minecraft.getMusicManager().stopPlaying();
        if (current == null || current.isStopped()) {
            current = new LuckyBossTrack();
            minecraft.getSoundManager().play(current);
        }
    }

    private static boolean bossNearby(Minecraft minecraft) {
        if (minecraft.level == null || minecraft.player == null) {
            return false;
        }
        return !minecraft.level.getEntitiesOfClass(
                LuckyEntity.class,
                minecraft.player.getBoundingBox().inflate(RANGE),
                LuckyEntity::isAlive).isEmpty();
    }

    private static final class LuckyBossTrack extends AbstractTickableSoundInstance {
        private int goneTicks;

        private LuckyBossTrack() {
            super(ModSounds.LUCKY_BOSS.get(), SoundSource.MUSIC, RandomSource.create());
            this.looping = true;
            this.delay = 0;
            this.volume = 0.12F;
            this.pitch = 1.0F;
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public void tick() {
            if (bossNearby(Minecraft.getInstance())) {
                this.goneTicks = 0;
                this.volume = Math.min(0.72F, this.volume + 0.03F);
                return;
            }
            this.goneTicks++;
            this.volume = Math.max(0.0F, this.volume - 0.035F);
            if (this.goneTicks > 45 || this.volume <= 0.01F) {
                this.stop();
            }
        }
    }
}
