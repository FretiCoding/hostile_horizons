package com.freticoding.hostilehorizons.mixin.client;

import com.freticoding.hostilehorizons.client.label.TargetMobState;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(NameTagFeatureRenderer.class)
public abstract class NameTagFeatureRendererMixin {

    private static final Identifier HEART_CONTAINER_TEXTURE
            = Identifier.withDefaultNamespace("textures/gui/sprites/hud/heart/container.png");
    private static final Identifier HEART_FULL_TEXTURE
            = Identifier.withDefaultNamespace("textures/gui/sprites/hud/heart/full.png");
    private static final Identifier HEART_HALF_TEXTURE
            = Identifier.withDefaultNamespace("textures/gui/sprites/hud/heart/half.png");

    private static final int HEART_SIZE = 5;
    private static final int HEART_SPACING = 4;
    private static final int HEART_ROW_OFFSET_Y = 12;
    private static final int MAX_HEARTS_PER_ROW = 10;
    private static final int MAX_RENDERED_HEARTS = 40;
    private static final float HEART_Z_OFFSET = -0.01F;
    private static final int WHITE_ARGB = 0xFFFFFFFF;

    @Inject(method = "renderTranslucent", at = @At("TAIL"))
    private void hostile_horizons$renderTargetHearts(
            SubmitNodeCollection submitNodeCollection,
            MultiBufferSource.BufferSource bufferSource,
            Font font,
            CallbackInfo ci
    ) {
        LivingEntity target = TargetMobState.getCurrentTarget();

        if (target == null || !target.isAlive() || target.getCustomName() == null) {
            return;
        }

        Object storage = submitNodeCollection.getNameTagSubmits();

        if (storage instanceof NameTagFeatureRendererStorageAccessor accessor) {
            renderMatchingNameTagHearts(
                    accessor.hostile_horizons$getNameTagSubmitsNormal(),
                    target,
                    target.getCustomName(),
                    bufferSource,
                    font
            );
        }
    }

    private static void renderMatchingNameTagHearts(
            List<SubmitNodeStorage.NameTagSubmit> submits,
            LivingEntity target,
            Component targetLabel,
            MultiBufferSource.BufferSource bufferSource,
            Font font
    ) {
        String targetLabelText = targetLabel.getString();

        for (SubmitNodeStorage.NameTagSubmit submit : submits) {
            if (submit.text().getString().equals(targetLabelText)) {
                renderHeartsForSubmit(submit, target, bufferSource, font);
                return;
            }
        }
    }

    private static void renderHeartsForSubmit(
            SubmitNodeStorage.NameTagSubmit submit,
            LivingEntity target,
            MultiBufferSource.BufferSource bufferSource,
            Font font
    ) {
        int currentHalfHearts = Math.max(0, (int) Math.ceil(target.getHealth()));
        int maxHalfHearts = Math.max(1, (int) Math.ceil(target.getMaxHealth()));
        int maxHearts = Math.min((int) Math.ceil(maxHalfHearts / 2.0D), MAX_RENDERED_HEARTS);

        Matrix4fc pose = submit.pose();
        int textWidth = font.width(submit.text());

        for (int heartIndex = 0; heartIndex < maxHearts; heartIndex++) {
            int row = heartIndex / MAX_HEARTS_PER_ROW;
            int column = heartIndex % MAX_HEARTS_PER_ROW;
            int heartsInRow = Math.min(maxHearts - (row * MAX_HEARTS_PER_ROW), MAX_HEARTS_PER_ROW);
            int rowWidth = heartsInRow * HEART_SPACING + 1;

            float x = submit.x() + ((textWidth - rowWidth) / 2.0F) + (column * HEART_SPACING);
            float y = submit.y() + HEART_ROW_OFFSET_Y + (row * HEART_SIZE);

            drawHeart(bufferSource, pose, HEART_CONTAINER_TEXTURE, x, y, submit.lightCoords());
            drawFilledHeart(bufferSource, pose, currentHalfHearts, heartIndex, x, y, submit.lightCoords());
        }
    }

    private static void drawFilledHeart(
            MultiBufferSource.BufferSource bufferSource,
            Matrix4fc pose,
            int currentHalfHearts,
            int heartIndex,
            float x,
            float y,
            int lightCoords
    ) {
        int firstHalf = heartIndex * 2 + 1;
        int secondHalf = heartIndex * 2 + 2;

        if (currentHalfHearts >= secondHalf) {
            drawHeart(bufferSource, pose, HEART_FULL_TEXTURE, x, y, lightCoords);
        } else if (currentHalfHearts >= firstHalf) {
            drawHeart(bufferSource, pose, HEART_HALF_TEXTURE, x, y, lightCoords);
        }
    }

    private static void drawHeart(
            MultiBufferSource.BufferSource bufferSource,
            Matrix4fc pose,
            Identifier texture,
            float x,
            float y,
            int lightCoords
    ) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(getHeartRenderType(texture));
        float x2 = x + HEART_SIZE;
        float y2 = y + HEART_SIZE;

        addHeartVertex(vertexConsumer, pose, x, y2, 0.0F, 1.0F, lightCoords);
        addHeartVertex(vertexConsumer, pose, x2, y2, 1.0F, 1.0F, lightCoords);
        addHeartVertex(vertexConsumer, pose, x2, y, 1.0F, 0.0F, lightCoords);
        addHeartVertex(vertexConsumer, pose, x, y, 0.0F, 0.0F, lightCoords);
    }

    private static void addHeartVertex(
            VertexConsumer vertexConsumer,
            Matrix4fc pose,
            float x,
            float y,
            float u,
            float v,
            int lightCoords
    ) {
        vertexConsumer.addVertex(pose, x, y, HEART_Z_OFFSET)
                .setColor(WHITE_ARGB)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(lightCoords)
                .setNormal(0.0F, 0.0F, 1.0F);
    }

    private static RenderType getHeartRenderType(Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}
