package fr.niferx.lucky.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LuckyRenderState extends LivingEntityRenderState {
    public int attackMode;
    public int phase;
    public boolean sitting;
    public boolean barking;
    public float modelScale = 1.0F;
}
