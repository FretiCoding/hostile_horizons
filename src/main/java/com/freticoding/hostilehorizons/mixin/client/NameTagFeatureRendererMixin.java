package com.freticoding.hostilehorizons.mixin.client;

import com.freticoding.hostilehorizons.client.label.TargetMobState;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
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
public abstract class NameTagFeatureRendererMixin extends RenderTypeFeatureRenderer<NameTagFeatureRenderer.Submit> {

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

    @Inject(
            method = "buildGroup",
            at = @At("TAIL")
    )
    private void regional_mob_scaling$buildTargetHeartGroup(
            FeatureFrameContext context,
            List<NameTagFeatureRenderer.Submit> submits,
            CallbackInfo ci
    ) {
        LivingEntity target = TargetMobState.getCurrentTarget();

        if (target == null || !target.isAlive()) {
            return;
        }

        Component targetLabel = target.getCustomName();

        if (targetLabel == null) {
            return;
        }

        renderMatchingNameTagHearts(
                context.font(),
                submits,
                target,
                targetLabel
        );
    }

    private void renderMatchingNameTagHearts(
            Font font,
            List<NameTagFeatureRenderer.Submit> submits,
            LivingEntity target,
            Component targetLabel
    ) {
        String targetLabelText = targetLabel.getString();

        for (NameTagFeatureRenderer.Submit submit : submits) {
            if (!submit.text().getString().equals(targetLabelText)) {
                continue;
            }

            renderHeartsForSubmit(font, submit, target);
            return;
        }
    }

    private void renderHeartsForSubmit(
            Font font,
            NameTagFeatureRenderer.Submit submit,
            LivingEntity target
    ) {
        int currentHalfHearts = Math.max(0, (int) Math.ceil(target.getHealth()));
        int maxHalfHearts = Math.max(1, (int) Math.ceil(target.getMaxHealth()));

        int actualMaxHearts = (int) Math.ceil(maxHalfHearts / 2.0D);
        int renderedMaxHearts = Math.min(actualMaxHearts, MAX_RENDERED_HEARTS);

        int textWidth = font.width(submit.text());
        Matrix4fc pose = submit.pose();

        for (int heartIndex = 0; heartIndex < renderedMaxHearts; heartIndex++) {
            int row = heartIndex / MAX_HEARTS_PER_ROW;
            int column = heartIndex % MAX_HEARTS_PER_ROW;

            int heartsInThisRow = Math.min(
                    renderedMaxHearts - (row * MAX_HEARTS_PER_ROW),
                    MAX_HEARTS_PER_ROW
            );

            int rowWidth = heartsInThisRow * HEART_SPACING + 1;

            float rowStartX = submit.x() + ((textWidth - rowWidth) / 2.0F);
            float x = rowStartX + column * HEART_SPACING;
            float y = submit.y() + HEART_ROW_OFFSET_Y + row * HEART_SIZE;

            drawHeart(HEART_CONTAINER_TEXTURE, pose, x, y, submit.lightCoords());
            drawFilledHeart(heartIndex, currentHalfHearts, pose, x, y, submit.lightCoords());
        }
    }

    private void drawFilledHeart(
            int heartIndex,
            int currentHalfHearts,
            Matrix4fc pose,
            float x,
            float y,
            int lightCoords
    ) {
        int firstHalf = heartIndex * 2 + 1;
        int secondHalf = heartIndex * 2 + 2;

        if (currentHalfHearts >= secondHalf) {
            drawHeart(HEART_FULL_TEXTURE, pose, x, y, lightCoords);
        } else if (currentHalfHearts >= firstHalf) {
            drawHeart(HEART_HALF_TEXTURE, pose, x, y, lightCoords);
        }
    }

    private void drawHeart(
            Identifier texture,
            Matrix4fc pose,
            float x,
            float y,
            int lightCoords
    ) {
        VertexConsumer vertexConsumer = getVertexBuilder(getHeartRenderType(texture));

        float x1 = x;
        float y1 = y;
        float x2 = x + HEART_SIZE;
        float y2 = y + HEART_SIZE;

        addHeartVertex(vertexConsumer, pose, x1, y2, 0.0F, 1.0F, lightCoords);
        addHeartVertex(vertexConsumer, pose, x2, y2, 1.0F, 1.0F, lightCoords);
        addHeartVertex(vertexConsumer, pose, x2, y1, 1.0F, 0.0F, lightCoords);
        addHeartVertex(vertexConsumer, pose, x1, y1, 0.0F, 0.0F, lightCoords);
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
