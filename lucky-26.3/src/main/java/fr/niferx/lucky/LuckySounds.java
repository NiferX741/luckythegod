package fr.niferx.lucky;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;

/**
 * Adult wolf barks moved into a sound-variant registry. Lucky keeps the classic set.
 */
public final class LuckySounds {
    private LuckySounds() {
    }

    private static WolfSoundVariant.WolfSoundSet classic() {
        return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds();
    }

    public static SoundEvent ambient() {
        return classic().ambientSound().value();
    }

    public static SoundEvent growl() {
        return classic().growlSound().value();
    }

    public static SoundEvent hurt() {
        return classic().hurtSound().value();
    }

    public static SoundEvent death() {
        return classic().deathSound().value();
    }

    public static SoundEvent step() {
        return SoundEvents.WOLF_STEP.value();
    }
}
