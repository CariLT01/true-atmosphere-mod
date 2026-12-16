package com.carilt01.trueatmosphere.client;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

//? if mc >= 1.21.11 {
import org.joml.Vector3fc;

import net.minecraft.util.Util;
//?} else {
import org.joml.Vector3f;

import net.minecraft.Util;
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
//? if mc < 1.21.9 {
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
//?}
import net.minecraft.world.level.material.FogType;
//? if mc < 1.21.6 {
import net.minecraft.client.renderer.FogRenderer;
//?}
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
//? if mc < 1.21.9 {
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
//?}
//? if mc < 1.21.9 {
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
//?}
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

//? if mc == 1.21.1 {
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
//?}

import com.carilt01.trueatmosphere.TrueAtmosphere;

public final class AtmosphereSkyClient {
    private static final Logger LOGGER = LogUtils.getLogger();

    //? if mc == 1.21.1 {
    private static final ResourceLocation SKY_DOME_SHADER =
            ResourceLocation.fromNamespaceAndPath(TrueAtmosphere.MODID, "sky_dome");
    private static final ResourceLocation SKY_QUAD_SHADER =
            ResourceLocation.fromNamespaceAndPath(TrueAtmosphere.MODID, "sky_quad");

    private static ShaderInstance domeShader;
    private static ShaderInstance quadShader;
    //?}

    private static SkyLut[] luts;
    private static SkyDomeRenderer renderer;
    private static CompletableFuture<SkyLut[]> lutLoad;
    private static boolean lutFailed;

    private AtmosphereSkyClient() {
    }

    public static void init(ModContainer container) {

        TrueAtmosphere.LOGGER.info("Initializing true atmosphere!");

        //? if mc == 1.21.1 {
        IEventBus bus = container.getEventBus();
        bus.addListener(AtmosphereSkyClient::onRegisterShaders);
        bus.addListener(AtmosphereSkyClient::onRegisterDimensionEffects);
        //?} else if mc < 1.21.9 {
        container.getEventBus().addListener(AtmosphereSkyClient::onRegisterDimensionEffects);
        //?}

        NeoForge.EVENT_BUS.addListener(AtmosphereSkyClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(AtmosphereSkyClient::onComputeFogColor);
        NeoForge.EVENT_BUS.addListener(AtmosphereSkyClient::onRenderFog);
        //? if mc < 1.21.9 {
        NeoForge.EVENT_BUS.addListener(AtmosphereSkyClient::onAfterSky);
        //?}
    }

    public static SkyDomeRenderer renderer() {
        return renderer;
    }

    //? if mc == 1.21.1 {
    private static void onRegisterShaders(RegisterShadersEvent event) {

        try {
            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), SKY_DOME_SHADER,
                            DefaultVertexFormat.POSITION_COLOR),
                    loaded -> {
                        domeShader = loaded;
                        pushShaders();
                    });
        } catch (IOException e) {
            LOGGER.error("Could not load the atmospheric dome shader", e);
        }
        try {
            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), SKY_QUAD_SHADER,
                            DefaultVertexFormat.POSITION),
                    loaded -> {
                        quadShader = loaded;
                        pushShaders();
                    });
        } catch (IOException e) {
            LOGGER.error("Could not load the atmospheric quad shader", e);
        }
    }

    private static void pushShaders() {
        if (renderer != null) {
            renderer.setShaders(domeShader, quadShader);
        }
    }
    //?}

    //? if mc < 1.21.9 {
    private static void onRegisterDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(BuiltinDimensionTypes.OVERWORLD_EFFECTS, new AtmosphereEffects());
        LOGGER.info("Registered atmospheric sky effects for minecraft:overworld");
    }
    //?}

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ensureLoaded(minecraft);
        SkyBench.tick(minecraft);
        SkySelfTest.tick(minecraft);
        CloudBaseTint.tick(minecraft);
    }

    private static void ensureLoaded(Minecraft minecraft) {
        if (luts == null && lutLoad == null && !lutFailed) {
            lutLoad = CompletableFuture.supplyAsync(() -> {
                try {
                    return SkyLut.loadAll(minecraft.getResourceManager());
                } catch (IOException e) {
                    throw new CompletionException(e);
                }
            }, Util.backgroundExecutor());
        }

        if (luts == null && lutLoad != null && lutLoad.isDone()) {
            try {
                luts = lutLoad.join();
                renderer = new SkyDomeRenderer(luts);
                //? if mc == 1.21.1 {
                renderer.setShaders(domeShader, quadShader);
                //?}
            } catch (CompletionException e) {
                lutFailed = true;
                LOGGER.error("Atmospheric sky disabled: could not load the baked LUT", e.getCause());
            }
        }
    }

    //? if mc < 1.21.9 {
    //? if mc >= 1.21.6 {
    private static void onAfterSky(RenderLevelStageEvent.AfterSky event) {
        SkyBench.endSkyStage();
    }
    //?} else {

    private static void onAfterSky(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            SkyBench.endSkyStage();
        }
    }
    //?}
    //?}

    private static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (IrisCompat.shadersInUse()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        SkyDomeRenderer sky = renderer;
        if (level == null || sky == null || !sky.isReady()) {
            return;
        }
        //? if mc >= 1.21.9 {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        //?} else {
        if (!(level.effects() instanceof AtmosphereEffects)) {
            return;
        }
        //?}
        if (event.getCamera().getFluidInCamera() != FogType.NONE) {
            return;
        }

        //? if mc >= 1.21.11 {
        Vector3fc look = event.getCamera().forwardVector();
        float[] color = new float[3];
        if (!sky.horizonColour(level, look.x(), look.z(), color)) {
            return;
        }
        //?} else {
        Vector3f look = event.getCamera().getLookVector();
        float[] color = new float[3];
        if (!sky.horizonColour(level, (float) event.getPartialTick(), look.x, look.z, color)) {
            return;
        }
        //?}

        event.setRed(color[0]);
        event.setGreen(color[1]);
        event.setBlue(color[2]);
    }

    // Rain and thunder fade the fog start toward the camera with the weather
    // wetness.  The vanilla value is recomputed every frame, so doing nothing
    // when clear leaves it untouched without storing a copy.
    private static void onRenderFog(ViewportEvent.RenderFog event) {
        if (IrisCompat.shadersInUse()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || level.dimension() != Level.OVERWORLD) {
            return;
        }
        //? if mc >= 1.21.6 {
        if (event.getType() != FogType.ATMOSPHERIC) {
            return;
        }
        //?} else {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || event.getType() != FogType.NONE) {
            return;
        }
        //?}
        float wet = WeatherBlend.wetness(level, (float) event.getPartialTick());
        if (wet <= 0.0F) {
            return;
        }
        float scale = 1.0F - wet;
        //? if mc >= 1.21.6 {
        event.setNearPlaneDistance(event.getNearPlaneDistance() * scale);
        event.getFogData().renderDistanceStart *= scale;
        //?} else {
        event.setNearPlaneDistance(event.getNearPlaneDistance() * scale);
        event.setCanceled(true);
        //?}
    }
}
