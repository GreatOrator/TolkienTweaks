package com.greatorator.tolkienmobs.entity.boss.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.greatorator.tolkienmobs.entity.boss.DragonWightEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.dragon.EnderDragonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * Draws the Dragon Wight on the vanilla Ender Dragon model and flight, with its own skin and eye
 * overlay under {@code textures/entity/dragonwight/}.
 */
public class DragonWightRender extends EntityRenderer<DragonWightEntity, EnderDragonRenderState> {
    private static final Identifier DRAGON_EXPLODING_LOCATION =
            Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier DRAGON_TEXTURE_LOCATION =
            Identifier.fromNamespaceAndPath(MODID, "textures/entity/dragonwight/dragonwight.png");
    private static final Identifier DRAGON_EYES_LOCATION =
            Identifier.fromNamespaceAndPath(MODID, "textures/entity/dragonwight/dragonwight_eyes.png");
    private static final RenderType DYING_RENDER_TYPE =
            RenderTypes.entityCutoutDissolve(DRAGON_TEXTURE_LOCATION, DRAGON_EXPLODING_LOCATION);
    private static final RenderType EYES = RenderTypes.eyes(DRAGON_EYES_LOCATION);
    private static final float HALF_SQRT_3 = (float) (Math.sqrt(3.0) / 2.0);
    private final EnderDragonModel model;

    public DragonWightRender(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        this.model = new EnderDragonModel(context.bakeLayer(ModelLayers.ENDER_DRAGON));
    }

    @Override
    public void submit(EnderDragonRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        float yr = state.getHistoricalPos(7).yRot();
        float rot2 = (float) (state.getHistoricalPos(5).y() - state.getHistoricalPos(10).y());
        poseStack.mulPose(Axis.YP.rotationDegrees(-yr));
        poseStack.mulPose(Axis.XP.rotationDegrees(rot2 * 10.0F));
        poseStack.translate(0.0F, 0.0F, 1.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        int overlayCoords = OverlayTexture.pack(0.0F, state.hasRedOverlay);
        if (state.deathTime > 0.0F) {
            int color = ARGB.white(1.0F - state.deathTime / 200.0F);
            submitNodeCollector.submitModel(
                    this.model, state, poseStack, DYING_RENDER_TYPE, state.lightCoords, OverlayTexture.NO_OVERLAY,
                    color, null, state.outlineColor, null);
        } else {
            submitNodeCollector.submitModel(this.model, state, poseStack, DRAGON_TEXTURE_LOCATION, state.lightCoords,
                    overlayCoords, state.outlineColor, null);
        }

        submitNodeCollector.submitModel(this.model, state, poseStack, EYES, state.lightCoords, OverlayTexture.NO_OVERLAY,
                state.outlineColor, null);
        if (state.deathTime > 0.0F) {
            float deathTime = state.deathTime / 200.0F;
            poseStack.pushPose();
            poseStack.translate(0.0F, -1.0F, -2.0F);
            submitRays(poseStack, deathTime, submitNodeCollector, RenderTypes.dragonRays());
            submitRays(poseStack, deathTime, submitNodeCollector, RenderTypes.dragonRaysDepth());
            poseStack.popPose();
        }

        poseStack.popPose();
        if (state.beamOffset != null) {
            EnderDragonRenderer.submitCrystalBeams(
                    (float) state.beamOffset.x, (float) state.beamOffset.y, (float) state.beamOffset.z,
                    state.ageInTicks, poseStack, submitNodeCollector, state.lightCoords);
        }

        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private static void submitRays(PoseStack poseStack, float deathTime, SubmitNodeCollector submitNodeCollector, RenderType renderType) {
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            float overDrive = Math.min(deathTime > 0.8F ? (deathTime - 0.8F) / 0.2F : 0.0F, 1.0F);
            int innerColor = ARGB.colorFromFloat(1.0F - overDrive, 1.0F, 1.0F, 1.0F);
            int outerColor = 16711935;
            RandomSource random = RandomSource.createThreadLocalInstance(432L);
            Vector3f origin = new Vector3f();
            Vector3f outerLeft = new Vector3f();
            Vector3f outerRight = new Vector3f();
            Vector3f outerBottom = new Vector3f();
            Quaternionf rayRotation = new Quaternionf();
            int rayCount = Mth.floor((deathTime + deathTime * deathTime) / 2.0F * 60.0F);

            for (int i = 0; i < rayCount; i++) {
                rayRotation.rotationXYZ(
                                random.nextFloat() * (float) (Math.PI * 2),
                                random.nextFloat() * (float) (Math.PI * 2),
                                random.nextFloat() * (float) (Math.PI * 2))
                        .rotateXYZ(
                                random.nextFloat() * (float) (Math.PI * 2),
                                random.nextFloat() * (float) (Math.PI * 2),
                                random.nextFloat() * (float) (Math.PI * 2) + deathTime * (float) (Math.PI / 2));
                pose.rotate(rayRotation);
                float length = random.nextFloat() * 20.0F + 5.0F + overDrive * 10.0F;
                float width = random.nextFloat() * 2.0F + 1.0F + overDrive * 2.0F;
                outerLeft.set(-HALF_SQRT_3 * width, length, -0.5F * width);
                outerRight.set(HALF_SQRT_3 * width, length, -0.5F * width);
                outerBottom.set(0.0F, length, width);
                buffer.addVertex(pose, origin).setColor(innerColor);
                buffer.addVertex(pose, outerLeft).setColor(outerColor);
                buffer.addVertex(pose, outerRight).setColor(outerColor);
                buffer.addVertex(pose, origin).setColor(innerColor);
                buffer.addVertex(pose, outerRight).setColor(outerColor);
                buffer.addVertex(pose, outerBottom).setColor(outerColor);
                buffer.addVertex(pose, origin).setColor(innerColor);
                buffer.addVertex(pose, outerBottom).setColor(outerColor);
                buffer.addVertex(pose, outerLeft).setColor(outerColor);
            }
        });
    }

    @Override
    public EnderDragonRenderState createRenderState() {
        return new EnderDragonRenderState();
    }

    @Override
    public void extractRenderState(DragonWightEntity entity, EnderDragonRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.flapTime = Mth.lerp(partialTicks, entity.oFlapTime, entity.flapTime);
        state.deathTime = entity.dragonDeathTime > 0 ? entity.dragonDeathTime + partialTicks : 0.0F;
        state.hasRedOverlay = entity.hurtTime > 0;
        EndCrystal nearestCrystal = entity.nearestCrystal;
        if (nearestCrystal != null) {
            Vec3 crystalPosition = nearestCrystal.getPosition(partialTicks)
                    .add(0.0, net.minecraft.client.renderer.entity.EndCrystalRenderer.getY(nearestCrystal.time + partialTicks), 0.0);
            state.beamOffset = crystalPosition.subtract(entity.getPosition(partialTicks));
        } else {
            state.beamOffset = null;
        }

        DragonPhaseInstance phase = entity.getPhaseManager().getCurrentPhase();
        state.isLandingOrTakingOff = phase == EnderDragonPhase.LANDING || phase == EnderDragonPhase.TAKEOFF;
        state.isSitting = phase.isSitting();
        BlockPos egg = entity.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                EndPodiumFeature.getLocation(entity.getFightOrigin()));
        state.distanceToEgg = egg.distToCenterSqr(entity.position());
        state.partialTicks = entity.isDeadOrDying() ? 0.0F : partialTicks;
        state.flightHistory.copyFrom(entity.flightHistory);
    }

    @Override
    protected boolean affectedByCulling(DragonWightEntity entity) {
        return false;
    }
}
