package io.github.aegonlegends.legendsrpghud;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {
    private ClientConfig() {
        /* This utility class should not be instantiated */
    }

    public static final ModConfigSpec.BooleanValue ALWAYS_SHOW_EFFECTS;
    public static final ModConfigSpec.BooleanValue ALWAYS_SHOW_PLAYER_HEALTH;
    public static final ModConfigSpec.BooleanValue ALWAYS_SHOW_VEHICLE_HEALTH;
    public static final ModConfigSpec.BooleanValue ALWAYS_SHOW_FOOD_LEVEL;
    public static final ModConfigSpec.BooleanValue ALWAYS_SHOW_EXPERIENCE_LEVEL;
    public static final ModConfigSpec.BooleanValue ALWAYS_SHOW_AIR_LEVEL;

    public static final ModConfigSpec.BooleanValue DISPLAY_PARTY_MENU;
    public static final ModConfigSpec.BooleanValue DISPLAY_EFFECT_BAR;
    public static final ModConfigSpec.BooleanValue DISPLAY_ARMOR_DURABILITY_BAR;
    public static final ModConfigSpec.BooleanValue DISPLAY_INVENTORY_GRID;

    public static final ModConfigSpec.IntValue PARTY_MENU_X;
    public static final ModConfigSpec.IntValue PARTY_MENU_Y;
    public static final ModConfigSpec.IntValue EFFECT_BAR_Y;
    public static final ModConfigSpec.IntValue ARMOR_DURABILITY_X;
    public static final ModConfigSpec.IntValue ARMOR_DURABILITY_Y;
    public static final ModConfigSpec.IntValue INVENTORY_GRID_X;
    public static final ModConfigSpec.IntValue INVENTORY_GRID_Y;

    static final ModConfigSpec SPEC;


    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("vanilla_visibility");
        ALWAYS_SHOW_PLAYER_HEALTH = builder.comment("Show Player HP").define("showPlayerHP", false);
        ALWAYS_SHOW_FOOD_LEVEL = builder.comment("Show Player Hunger").define("showPlayerHunger", false);
        ALWAYS_SHOW_AIR_LEVEL = builder.comment("Show Player Air").define("showPlayerAir", false);
        ALWAYS_SHOW_EXPERIENCE_LEVEL = builder.comment("Show Player Level").define("showPlayerLvl", false);
        ALWAYS_SHOW_VEHICLE_HEALTH = builder.comment("Show Mount HP").define("showMountHP", false);
        ALWAYS_SHOW_EFFECTS = builder.comment("Show Effects").define("showEffects", false);
        builder.pop();


        builder.push("hud_visibility");
        DISPLAY_PARTY_MENU = builder.comment("Display Party Menu").define("showPartyMenu", true);
        DISPLAY_EFFECT_BAR = builder.comment("Display Effect Bar").define("showEffectBar", true);
        DISPLAY_ARMOR_DURABILITY_BAR = builder.comment("Display Armor Durability Bar").define("showArmorDurabilityBar", true);
        DISPLAY_INVENTORY_GRID = builder.comment("Display Inventory Grid").define("showDisplayInventoryGrid", true);
        builder.pop();

        builder.push("hud_position");
        PARTY_MENU_X = builder.comment("Party Menu X").defineInRange("partyMenuX", 0, -1000, 1000);
        PARTY_MENU_Y = builder.comment("Party Menu Y").defineInRange("partyMenuY", 0, -1000, 1000);
        EFFECT_BAR_Y = builder.comment("Effect Bar Y").defineInRange("effectBarY", 0, -1000, 1000);
        ARMOR_DURABILITY_X = builder.comment("Armor Durability X").defineInRange("armorDurabilityX", 0, -1000, 1000);
        ARMOR_DURABILITY_Y = builder.comment("Armor Durability Y").defineInRange("armorDurabilityY", 0, -1000, 1000);
        INVENTORY_GRID_X = builder.comment("Inventory Grid X").defineInRange("inventoryGridX", 0, -1000, 1000);
        INVENTORY_GRID_Y = builder.comment("Inventory Grid Y").defineInRange("inventoryGridY", 0, -1000, 1000);
        builder.pop();

        SPEC = builder.build();
    }
}
