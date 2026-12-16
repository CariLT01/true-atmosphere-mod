package com.carilt01.trueatmosphere.fabric.mixin;

import com.carilt01.trueatmosphere.client.IrisCompat;
import com.carilt01.trueatmosphere.client.SkyDomeRenderer;
import com.carilt01.trueatmosphere.client.WeatherBlend;

//? if mc < 1.21.6 {
import com.mojang.blaze3d.systems.RenderSystem;
//?}
//? if mc >= 1.21.11 {
import org.joml.Vector3fc;
//?} else {
import org.joml.Vector3f;
//?}
//? if mc >= 1.21.2 {
import org.joml.Vector4f;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//? if mc == 1.21.1 || mc >= 26.1 {
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} else {
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
//? if mc >= 1.21.6 {
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
//?} else {
import net.minecraft.client.renderer.FogRenderer;
//?}
//? if mc >= 1.21.2 && mc < 1.21.6 {
import net.minecraft.client.renderer.FogParameters;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    //? if mc >= 26.1 {

    @Inject(method = "computeFogColor", at = @At("TAIL"))
    private void trueatmosphere$atmosphericFog(Camera camera, float partialTick, ClientLevel level,
            int renderDistance, float darkenWorldAmount, Vector4f dest, CallbackInfo info) {
        if (IrisCompat.shadersInUse()) {
            return;
        }
        SkyDomeRenderer renderer = SkyDomeRenderer.instance;
        if (level == null || renderer == null || !renderer.isReady() || dest == null) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (camera.getFluidInCamera() != FogType.NONE) {
            return;
        }

        Vector3fc look = camera.forwardVector();
        float[] colour = new float[3];
        if (!renderer.horizonColour(level, look.x(), look.z(), colour)) {
            return;
        }

        dest.set(colour[0], colour[1], colour[2], dest.w);
    }
    //?} else if mc == 1.21.1 {
    @Inject(method = "levelFogColor", at = @At("TAIL"))
    private static void trueatmosphere$atmosphericFog(CallbackInfo info) {
        if (IrisCompat.shadersInUse()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (IrisCompat.shadersInUse()) {
            return;
        }
        SkyDomeRenderer renderer = SkyDomeRenderer.instance;
        if (level == null || renderer == null || !renderer.isReady()) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        Camera camera = minecraft.gameRenderer.getMainCamera();
        if (camera.getFluidInCamera() != FogType.NONE) {
            return;
        }

        Vector3f look = camera.getLookVector();
        float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        float[] colour = new float[3];
        if (!renderer.horizonColour(level, partialTick, look.x, look.z, colour)) {
            return;
        }

        RenderSystem.setShaderFogColor(colour[0], colour[1], colour[2]);
    }
    //?} else if mc == 1.21.11 {
    @Inject(method = "computeFogColor", at = @At("RETURN"))
    private void trueatmosphere$atmosphericFog(Camera camera, float partialTick, ClientLevel level,
            int renderDistance, float darkenWorldAmount, CallbackInfoReturnable<Vector4f> info) {
        if (IrisCompat.shadersInUse()) {
            return;
        }
        SkyDomeRenderer renderer = SkyDomeRenderer.instance;
        if (level == null || renderer == null || !renderer.isReady()) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (camera.getFluidInCamera() != FogType.NONE) {
            return;
        }

        Vector3fc look = camera.forwardVector();
        float[] colour = new float[3];
        if (!renderer.horizonColour(level, look.x(), look.z(), colour)) {
            return;
        }

        Vector4f current = info.getReturnValue();
        if (current == null) {
            return;
        }
        current.set(colour[0], colour[1], colour[2], current.w);
    }
    //?} else if mc >= 1.21.6 {
    @Inject(method = "computeFogColor", at = @At("RETURN"))
    private void trueatmosphere$atmosphericFog(Camera camera, float partialTick, ClientLevel level,
            int renderDistance, float darkenWorldAmount, boolean isFoggy,
            CallbackInfoReturnable<Vector4f> info) {
        if (IrisCompat.shadersInUse()) {
            return;
        }
        SkyDomeRenderer renderer = SkyDomeRenderer.instance;
        if (level == null || renderer == null || !renderer.isReady()) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (camera.getFluidInCamera() != FogType.NONE) {
            return;
        }

        Vector3f look = camera.getLookVector();
        float[] colour = new float[3];
        if (!renderer.horizonColour(level, partialTick, look.x, look.z, colour)) {
            return;
        }

        Vector4f current = info.getReturnValue();
        if (current == null) {
            return;
        }
        current.set(colour[0], colour[1], colour[2], current.w);
    }
    //?} else {
    @Inject(method = "computeFogColor", at = @At("RETURN"))
    private static void trueatmosphere$atmosphericFog(Camera camera, float partialTick, ClientLevel level,
            int renderDistance, float darkenWorldAmount, CallbackInfoReturnable<Vector4f> info) {
        if (IrisCompat.shadersInUse()) {
            return;
        }
        SkyDomeRenderer renderer = SkyDomeRenderer.instance;
        if (level == null || renderer == null || !renderer.isReady()) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (camera.getFluidInCamera() != FogType.NONE) {
            return;
        }

        Vector3f look = camera.getLookVector();
        float[] colour = new float[3];
        if (!renderer.horizonColour(level, partialTick, look.x, look.z, colour)) {
            return;
        }

        Vector4f current = info.getReturnValue();
        if (current == null) {
            return;
        }
        current.set(colour[0], colour[1], colour[2], current.w);
    }
    //?}

    //? if mc == 1.21.1 {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void trueatmosphere$rainFogStart(Camera camera, FogRenderer.FogMode mode, float renderDistance,
            boolean thickFog, float partialTick, CallbackInfo info) {
        if (mode != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        float wet = wetness(camera, partialTick);
        if (wet <= 0.0F) {
            return;
        }
        RenderSystem.setShaderFogStart(RenderSystem.getShaderFogStart() * (1.0F - wet));
    }
    //?} else if mc < 1.21.6 {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private static void trueatmosphere$rainFogStart(Camera camera, FogRenderer.FogMode mode, Vector4f color,
            float renderDistance, boolean thickFog, float partialTick, CallbackInfoReturnable<FogParameters> info) {
        if (mode != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        float wet = wetness(camera, partialTick);
        if (wet <= 0.0F) {
            return;
        }
        FogParameters current = info.getReturnValue();
        if (current == null || current == FogParameters.NO_FOG) {
            return;
        }
        info.setReturnValue(new FogParameters(current.start() * (1.0F - wet), current.end(), current.shape(),
                current.red(), current.green(), current.blue(), current.alpha()));
    }
    //?} else if mc < 26.1 {
    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float trueatmosphere$rainFogStart(float start) {
        float wet = wetness(1.0F);
        return wet <= 0.0F ? start : start * (1.0F - wet);
    }

    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float trueatmosphere$rainFogStartRenderDistance(float start) {
        float wet = wetness(1.0F);
        return wet <= 0.0F ? start : start * (1.0F - wet);
    }
    //?} else {
    @Inject(method = "updateBuffer(Lnet/minecraft/client/renderer/fog/FogData;)V", at = @At("HEAD"))
    private void trueatmosphere$rainFogStart(FogData fog, CallbackInfo info) {
        float wet = wetness(1.0F);
        if (wet <= 0.0F) {
            return;
        }
        float scale = 1.0F - wet;
        fog.environmentalStart *= scale;
        fog.renderDistanceStart *= scale;
    }
    //?}

    private static float wetness(Camera camera, float partialTick) {
        if (camera.getFluidInCamera() != FogType.NONE) {
            return 0.0F;
        }
        return wetness(partialTick);
    }

    private static float wetness(float partialTick) {
        if (IrisCompat.shadersInUse()) {
            return 0.0F;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || level.dimension() != Level.OVERWORLD) {
            return 0.0F;
        }
        //? if mc >= 26.2 {
        Camera camera = minecraft.gameRenderer.mainCamera();
        //?} else {
        Camera camera = minecraft.gameRenderer.getMainCamera();
        //?}
        if (camera.getFluidInCamera() != FogType.NONE) {
            return 0.0F;
        }
        //? if mc >= 1.21.6 && mc < 1.21.11 {
        if (level.effects().isFoggyAt(camera.getBlockPosition().getX(), camera.getBlockPosition().getZ())
                || minecraft.gui.getBossOverlay().shouldCreateWorldFog()) {
            return 0.0F;
        }
        //?}
        return WeatherBlend.wetness(level, partialTick);
    }
}
