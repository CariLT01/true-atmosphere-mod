package com.carilt01.trueatmosphere.mixin;

//? if mc == 1.21.1 {

import com.carilt01.trueatmosphere.SkyMode;
import com.carilt01.trueatmosphere.client.IrisCompat;
import com.carilt01.trueatmosphere.client.SkyBench;
import com.carilt01.trueatmosphere.client.SkyDomeRenderer;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.Level;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererSkyMixin {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void trueatmosphere$replaceSky(Matrix4f pose, Matrix4f projection, float partialTick, Camera camera,
            boolean thickFog, Runnable skyFogSetup, CallbackInfo info) {
        SkyMode mode = SkyDomeRenderer.mode();
        if (mode == SkyMode.VANILLA || mode == SkyMode.COMPAT || IrisCompat.shadersInUse()) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        SkyDomeRenderer renderer = SkyDomeRenderer.instance;
        if (level == null || level.dimension() != Level.OVERWORLD || renderer == null || !renderer.isReady()) {
            return;
        }

        SkyBench.beginSkyStage();
        try {
            renderer.render(level, new Matrix4f(pose), new Matrix4f(projection), partialTick, skyFogSetup);
        } finally {
            SkyBench.endSkyStage();
        }
        info.cancel();
    }

    @Inject(method = "renderSky", require = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V",
            ordinal = 0, shift = At.Shift.AFTER))
    private void trueatmosphere$compatSky(Matrix4f pose, Matrix4f projection, float partialTick, Camera camera,
            boolean thickFog, Runnable skyFogSetup, CallbackInfo info) {
        if (SkyDomeRenderer.mode() != SkyMode.COMPAT || IrisCompat.shadersInUse() || thickFog) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        SkyDomeRenderer renderer = SkyDomeRenderer.instance;
        if (level == null || level.dimension() != Level.OVERWORLD || renderer == null || !renderer.isReady()) {
            return;
        }

        SkyBench.beginSkyStage();
        try {
            renderer.render(level, new Matrix4f(pose), new Matrix4f(projection), partialTick, skyFogSetup);
        } finally {
            SkyBench.endSkyStage();
        }
    }

    @Redirect(method = "renderSky", require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/DimensionSpecialEffects;getSunriseColor(FF)[F"))
    private float[] trueatmosphere$hideSunriseBand(DimensionSpecialEffects effects, float dayTime, float partialTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (SkyDomeRenderer.mode() == SkyMode.COMPAT && !IrisCompat.shadersInUse()
                && level != null && level.dimension() == Level.OVERWORLD) {
            return null;
        }
        return effects.getSunriseColor(dayTime, partialTick);
    }
}

//?}
