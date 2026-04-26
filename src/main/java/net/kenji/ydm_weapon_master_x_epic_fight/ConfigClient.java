package net.kenji.ydm_weapon_master_x_epic_fight;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class ConfigClient {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.ConfigValue<Boolean> ALT_SHIELD_HOLSTER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("holster");

        ALT_SHIELD_HOLSTER = builder
                .comment("Use Alt Shield Holster")
                        .define("Instead of Holstering the Shield in the Hotbar, It Will instead Holster The Shieled In The Offhand when appropriate", true);

        builder.pop();
        SPEC = builder.build();
    }
}
