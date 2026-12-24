package io.github.aegonlegends.legendsrpghud.elements;

import io.github.aegonlegends.legendsrpghud.ClientConfig;
import io.github.aegonlegends.legendsrpghud.LegendsRPGHUD;
import io.github.aegonlegends.legendsrpghud.utils.EffectHelper;
import io.github.aegonlegends.legendsrpghud.utils.PlayerHandler;
import io.github.aegonlegends.legendsrpghud.utils.TimeTextFormatter;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = LegendsRPGHUD.MODID, value = Dist.CLIENT)
public class EffectBar {
    private EffectBar() {
        /* This utility class should not be instantiated */
    }

    protected static List<MobEffectInstance> buffs = new ArrayList<>();
    protected static List<MobEffectInstance> debuffs = new ArrayList<>();
    protected static List<MobEffectInstance> neutrals = new ArrayList<>();

    private static final int ICON_SIZE = 8;
    private static final int SPACING = 11;

    private static int STARTING_X;
    private static int STARTING_Y;


    @SubscribeEvent
    public static void drawMenu(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(LegendsRPGHUD.MODID, "effects_bar"),
                (graphics, deltaTracker) -> {
                    if (Minecraft.getInstance().options.hideGui || ClientConfig.DISPLAY_EFFECT_BAR.isFalse()) {
                        return;
                    }
                    STARTING_X = graphics.guiWidth() / 2;
                    STARTING_Y = 3 + ClientConfig.EFFECT_BAR_Y.getAsInt();

                    updateEffects();
                    drawEffects(graphics);
                });
    }

    public static void updateEffects() {
        buffs.clear();
        debuffs.clear();
        neutrals.clear();

        Player player = (Player) PlayerHandler.getPlayerEntity();
        if (player == null) return;

        Iterator<MobEffectInstance> effects = player.getActiveEffects().iterator();

        if(!effects.hasNext()) return;
        MobEffectInstance effect;

        do{
            effect = effects.next();
            if(!effect.showIcon()) continue;

            switch (effect.getEffect().value().getCategory()){
                case BENEFICIAL :
                    buffs.add(effect); break;
                case HARMFUL:
                    debuffs.add(effect); break;
                case NEUTRAL:
                    neutrals.add(effect);
            }
        } while(effects.hasNext());

        buffs.sort(EffectHelper.EFFECT_COMPARATOR);
        debuffs.sort(EffectHelper.EFFECT_COMPARATOR);
        neutrals.sort(EffectHelper.EFFECT_COMPARATOR);
    }

    private static void drawEffect(GuiGraphics graphics, MobEffectInstance effect, int x, int y) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getMobEffectTextures().get(effect.getEffect());
        Font font = Minecraft.getInstance().font;

        RenderSystem.enableBlend();
        graphics.blit(x, y, 0, ICON_SIZE, ICON_SIZE, sprite);
        RenderSystem.disableBlend();

        String text = TimeTextFormatter.ticksToCompactTimeString(effect.isInfiniteDuration() ? -1 : effect.getDuration());
        float scale = 0.5f;
        float width = font.width(text) * scale;

        graphics.pose().pushPose();
        graphics.pose().translate(x + (ICON_SIZE/2.0f) - (width/2.0f), y + 2.0f + ICON_SIZE, 0);
        graphics.pose().scale(scale, scale, 1f);
        graphics.drawString(font, text, 0, 0, 0xFFFFFFFF, true);
        graphics.pose().popPose();
    }

    private static void drawEffects(GuiGraphics graphics){
        List<List<MobEffectInstance>> groups = new ArrayList<>();
        if (!buffs.isEmpty()) groups.add(buffs);
        if (!neutrals.isEmpty()) groups.add(neutrals);
        if (!debuffs.isEmpty()) groups.add(debuffs);
        if (groups.isEmpty()) return;

        int count = buffs.size() + debuffs.size() + neutrals.size();
        int gap = (SPACING / 2);
        int totalWidth = (count - 1) * SPACING + ICON_SIZE + (groups.size() - 1) * gap;
        int x = STARTING_X - totalWidth / 2;
        for (List<MobEffectInstance> group : groups) {
            for (MobEffectInstance effect : group) {
                drawEffect(graphics, effect, x, STARTING_Y);
                x += SPACING;
            }
            x += gap;
        }

    }
}
