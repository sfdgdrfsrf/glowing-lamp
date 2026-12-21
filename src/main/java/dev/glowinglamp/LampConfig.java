package dev.glowinglamp;

import net.minecraftforge.common.ForgeConfigSpec;

public final class LampConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.ConfigValue<String> SCHEMATICRAFT_KEY;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ONLINE_AI;
    public static final ForgeConfigSpec.IntValue MAX_SCHEMATIC_BLOCKS;
    public static final ForgeConfigSpec.IntValue MAX_BUILD_RADIUS;
    public static final ForgeConfigSpec.IntValue PLACEMENTS_PER_TICK;
    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("schematicraft");
        SCHEMATICRAFT_KEY = BUILDER
                .comment("Schematicraft API key. Keep this private; do not share config files containing it.")
                .define("apiKey", "");
        BUILDER.pop();

        BUILDER.push("ai");
        ENABLE_ONLINE_AI = BUILDER
                .comment("Enable optional online AI planning. Disabled by default.")
                .define("enabled", false);
        BUILDER.pop();

        BUILDER.push("building");
        MAX_SCHEMATIC_BLOCKS = BUILDER
                .comment("Hard cap on blocks accepted into a build plan.")
                .defineInRange("maxSchematicBlocks", 12000, 1, 100000);
        MAX_BUILD_RADIUS = BUILDER
                .comment("Maximum distance from the assigned NPC/player anchor.")
                .defineInRange("maxBuildRadius", 48, 4, 128);
        PLACEMENTS_PER_TICK = BUILDER
                .comment("Upper bound for server-side placements per tick; survival placement must still consume inventory.")
                .defineInRange("placementsPerTick", 2, 1, 16);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private LampConfig() {}
}
