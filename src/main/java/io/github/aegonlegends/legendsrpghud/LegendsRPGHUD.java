package io.github.aegonlegends.legendsrpghud;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(LegendsRPGHUD.MODID)
public class LegendsRPGHUD {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "legendsrpghud";

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public LegendsRPGHUD(IEventBus modEventBus, ModContainer modContainer) { //NOSONAR
        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }
}
