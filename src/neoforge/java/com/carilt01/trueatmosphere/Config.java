package com.carilt01.trueatmosphere;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import org.slf4j.Logger;

public class Config {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue STAR_COUNT = BUILDER
            .comment("Number of stars. Vanilla: 1500")
            .defineInRange("starCount", 1500, 0, 65_535);

    public static final ModConfigSpec.DoubleValue STAR_SIZE_VARIATION = BUILDER
            .comment("Star Size Variation")
            .defineInRange("starSizeVariation", 0.1, 0, 10);

    public static final ModConfigSpec.DoubleValue STAR_MIN_SIZe = BUILDER
            .comment("Minimum Star Size")
            .defineInRange("minimumStarSize", 0.15, 0, 10);

    public static final ModConfigSpec.EnumValue<SkyMode> SKY_MODE = BUILDER
            .comment("Choose rendering geometry mode. QUAD (Fastest) renders one full quad for the sky. DOME renders a dome to cover the sky. VANILLA renders the vanilla sky. COMPAT might help with mod compatibility.")
            .defineEnum("skyMode", SkyMode.QUAD);

    public static final ModConfigSpec.BooleanValue BETTER_CLOUDS_TINT = BUILDER
            .comment("Experimental: Tint clouds from Better Clouds with prebaked data. Makes the clouds look less ugly.")
            .define("betterCloudsTint", false);

    public static final ModConfigSpec.BooleanValue WORLD_LIGHT_TINT = BUILDER
            .comment("Experimental: tint the world's sky light with the color of the baked sky. This makes the world look nicer and prettier.")
            .define("worldLightTint", true);

    public static final ModConfigSpec.DoubleValue WORLD_LIGHT_STRENGTH = BUILDER
            .comment("Strength of the world tint")
            .defineInRange("worldLightStrength", 0.25, 0.0, 1.0); // DO NOT TOUCH DEFAULT: USE 0.25

    static final ModConfigSpec SPEC = BUILDER.build();

    public static void apply() {
        AtmosphereSettings.skyMode = SKY_MODE.get();
        AtmosphereSettings.starCount = STAR_COUNT.getAsInt();
        AtmosphereSettings.starSizeVariation = STAR_SIZE_VARIATION.get().floatValue();
        AtmosphereSettings.minimumStarSize = STAR_MIN_SIZe.get().floatValue();
        AtmosphereSettings.betterCloudsTint = BETTER_CLOUDS_TINT.get();
        AtmosphereSettings.worldLightTint = WORLD_LIGHT_TINT.get();
        AtmosphereSettings.worldLightStrength = WORLD_LIGHT_STRENGTH.get().floatValue();
        //? if mc >= 1.21.2 && mc < 26.1 {
        if (AtmosphereSettings.worldLightTint) {
            LOGGER.warn("World light tint has no lightmap hook on this Minecraft version, so the world keeps the vanilla light colour");
        }
        //?}
    }

    public static void onLoad(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            apply();
        }
    }
}
