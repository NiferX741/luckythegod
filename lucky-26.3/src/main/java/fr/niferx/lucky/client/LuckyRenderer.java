package fr.niferx.lucky.client;

import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.entity.LuckyCompanionEntity;
import fr.niferx.lucky.entity.LuckyEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class LuckyRenderer extends MobRenderer<Mob, LuckyRenderState, LuckyModel> {
    private static final Identifier CALM = Identifier.fromNamespaceAndPath(LuckyMod.MOD_ID, "textures/entity/lucky.png");
    private static final Identifier ENRAGED = Identifier.fromNamespaceAndPath(LuckyMod.MOD_ID, "textures/entity/lucky_enraged.png");

    private final float modelScale;

    public LuckyRenderer(EntityRendererProvider.Context context, float modelScale, float shadow) {
        super(context, new LuckyModel(context.bakeLayer(LuckyModel.LAYER)), shadow);
        this.modelScale = modelScale;
    }

    @Override
    public LuckyRenderState createRenderState() {
        return new LuckyRenderState();
    }

    @Override
    public void extractRenderState(Mob entity, LuckyRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.modelScale = this.modelScale;
        if (entity instanceof LuckyEntity lucky) {
            state.attackMode = lucky.getAttackMode();
            state.phase = lucky.getPhase();
            if (lucky.getPhase() >= 2) {
                state.modelScale *= 1.05F;
            }
            if (lucky.getAttackMode() == LuckyEntity.MODE_SPIN) {
                state.modelScale *= 1.0F + Mth.sin((entity.tickCount + partialTick) * 0.7F) * 0.05F;
            }
        }
        if (entity instanceof LuckyCompanionEntity dog) {
            state.sitting = dog.isInSittingPose();
            state.barking = dog.isBarking();
        }
        state.scale = state.modelScale;
    }

    @Override
    public Identifier getTextureLocation(LuckyRenderState state) {
        return state.phase >= 1 ? ENRAGED : CALM;
    }
}
