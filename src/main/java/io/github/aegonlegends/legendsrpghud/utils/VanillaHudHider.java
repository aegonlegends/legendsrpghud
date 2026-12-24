package io.github.aegonlegends.legendsrpghud.utils;

import io.github.aegonlegends.legendsrpghud.ClientConfig;
import io.github.aegonlegends.legendsrpghud.LegendsRPGHUD;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Set;

@EventBusSubscriber(modid = LegendsRPGHUD.MODID, value = Dist.CLIENT)
public class VanillaHudHider {
    private VanillaHudHider() {
        /* This utility class should not be instantiated */
    }

    private static final Set<ResourceLocation> PARTY_MENU_LAYERS = Set.of(
            VanillaGuiLayers.PLAYER_HEALTH,
            VanillaGuiLayers.VEHICLE_HEALTH,
            VanillaGuiLayers.FOOD_LEVEL,
            VanillaGuiLayers.EXPERIENCE_LEVEL,
            VanillaGuiLayers.AIR_LEVEL);

    private static final Set<ResourceLocation> EFFECT_BAR_LAYERS = Set.of(
            VanillaGuiLayers.EFFECTS
    );

    private static boolean isLayerAlwaysVisible (ResourceLocation layer) {
        if(layer == VanillaGuiLayers.PLAYER_HEALTH) {
            return ClientConfig.ALWAYS_SHOW_PLAYER_HEALTH.isTrue();
        }
        else if(layer == VanillaGuiLayers.FOOD_LEVEL) {
            return ClientConfig.ALWAYS_SHOW_FOOD_LEVEL.isTrue();
        }
        else if(layer == VanillaGuiLayers.AIR_LEVEL) {
            return ClientConfig.ALWAYS_SHOW_AIR_LEVEL.isTrue();
        }
        else if(layer == VanillaGuiLayers.EXPERIENCE_LEVEL) {
            return ClientConfig.ALWAYS_SHOW_EXPERIENCE_LEVEL.isTrue();
        }
        else if(layer == VanillaGuiLayers.VEHICLE_HEALTH) {
            return ClientConfig.ALWAYS_SHOW_VEHICLE_HEALTH.isTrue();
        }
        else if(layer == VanillaGuiLayers.EFFECTS) {
            return ClientConfig.ALWAYS_SHOW_EFFECTS.isTrue();
        }
        return false;
    }

    @SubscribeEvent
    public static void onLayerPre(RenderGuiLayerEvent.Pre event) {
        ResourceLocation layer = event.getName();

        if(isLayerAlwaysVisible(layer)) return;

        if(PARTY_MENU_LAYERS.contains(layer)) {
            event.setCanceled(ClientConfig.DISPLAY_PARTY_MENU.isTrue()); // Disables it when custom HUD is visible
        }
        if(EFFECT_BAR_LAYERS.contains(layer)) {
            event.setCanceled(ClientConfig.DISPLAY_EFFECT_BAR.isTrue());
        }
    }
}