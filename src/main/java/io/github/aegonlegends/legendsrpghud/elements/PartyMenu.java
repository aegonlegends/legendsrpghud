package io.github.aegonlegends.legendsrpghud.elements;

import io.github.aegonlegends.legendsrpghud.ClientConfig;
import io.github.aegonlegends.legendsrpghud.LegendsRPGHUD;
import io.github.aegonlegends.legendsrpghud.utils.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import net.minecraft.client.gui.GuiGraphics;

import javax.annotation.Nullable;
import java.util.*;

import static net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE;

@EventBusSubscriber(modid = LegendsRPGHUD.MODID, value = Dist.CLIENT)
public class PartyMenu {

    private static int STARTING_X = 4;
    private static int STARTING_Y = 24;

    private static final RandomSource SHAKE_ANIM_RANDOM = RandomSource.create();
    private static final float REGEN_CYCLE_PADDING = 5f;
    private static final int ICON_SIZE = 8;

    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(LegendsRPGHUD.MODID, "textures/hud/backgrounds/partylist.png");
    private static final Map<String, ResourceLocation> HEARTS_ICONS;
    private static final String DAMAGED_INDICATOR = "_blink";
    private static final String VEHICLE_INDICATOR = "vehicle_";
    private static final String ABSORPTION_INDICATOR = "absorbing_";

    public static final String HEART_SPRITES_PATH = "hud/heart/";

    static {
        Map<String, ResourceLocation> map = new HashMap<>();

        map.put("base", ResourceLocation.withDefaultNamespace(HEART_SPRITES_PATH + "container"));
        map.put("base" + DAMAGED_INDICATOR, ResourceLocation.withDefaultNamespace(HEART_SPRITES_PATH + "container_blinking"));

        for (String variant : new String[]{"", "poisoned_", "withered_", "frozen_"}) {
            for (String shape : new String[]{"full", "half"}) {
                map.put(variant + shape,
                        ResourceLocation.withDefaultNamespace(HEART_SPRITES_PATH + variant + shape));
                map.put(variant + shape + DAMAGED_INDICATOR,
                        ResourceLocation.withDefaultNamespace(HEART_SPRITES_PATH + variant + shape + "_blinking"));
            }
        }
        for (String shape : new String[]{"full", "half"}) {
            map.put(ABSORPTION_INDICATOR + shape,
                    ResourceLocation.fromNamespaceAndPath(LegendsRPGHUD.MODID, "textures/" + HEART_SPRITES_PATH + "absorption_" + shape + ".png"));
            map.put(VEHICLE_INDICATOR + shape,
                    ResourceLocation.withDefaultNamespace("textures/gui/sprites/" + HEART_SPRITES_PATH + VEHICLE_INDICATOR + shape + ".png"));
        }
        HEARTS_ICONS = Map.copyOf(map);
    }
    private static final Map<String, ResourceLocation> FOOD_ICONS;
    static {
        Map<String, ResourceLocation> map = new HashMap<>();
        for (String variant : new String[]{"", "_hunger"}) {
            for (String shape : new String[]{"empty", "half", "full"}) {
                map.put(shape + variant,
                        ResourceLocation.withDefaultNamespace("textures/gui/sprites/hud/food_" + shape + variant + ".png"));
            }
        }
        FOOD_ICONS = Map.copyOf(map);
    }
    private static final Map<String, ResourceLocation> AIR_ICONS;
    static {
        Map<String, ResourceLocation> map = new HashMap<>();
        for (String variant : new String[]{"", "_bursting"}) {
            map.put(variant, ResourceLocation.withDefaultNamespace("hud/air" + variant));
        }
        AIR_ICONS = Map.copyOf(map);
    }
    private static final HealthTracker HealthData = new HealthTracker();
    private static AirTracker AirData;

    private static final int MAX_EFFECTS = 3;
    private static final int DEBUFF_PRIORITY_SLOTS = 2;
    private static final int BUFF_PRIORITY_SLOTS = 1;

    private static int extraY;

    @SubscribeEvent
    public static void drawMenu(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(LegendsRPGHUD.MODID, "party_menu"),
                (graphics, deltaTracker) -> {
                    if (Minecraft.getInstance().options.hideGui || ClientConfig.DISPLAY_PARTY_MENU.isFalse()) {
                        return;
                    }
                    STARTING_X = 4 + ClientConfig.PARTY_MENU_X.getAsInt();
                    STARTING_Y = 24 + ClientConfig.PARTY_MENU_Y.getAsInt();
                    extraY = 0;
                    drawPlayer(graphics);
                    drawPet(graphics);
                });
    }

    private static boolean shouldDrawAir(LivingEntity entity) {
        return entity.isEyeInFluidType(WATER_TYPE.value()) || entity.getAirSupply() < entity.getMaxAirSupply();
    }

    private static void drawPlayer(GuiGraphics graphics) {
        LivingEntity player = PlayerHandler.getPlayerEntity();
        if(player == null) return;

        HPBarData data = getHPInfo();
        int heartCount = data != null ? data.heartCount : 0;
        if (heartCount > 20) heartCount = 20;
        int extraHeight = Mth.floor((heartCount - 1) / 10f) * (ICON_SIZE - 1) -2;
        if (heartCount <= 10) extraHeight = 0;

        drawBackground(graphics, 0, extraHeight);
        drawFace(graphics);
        drawLevelAndName(graphics);
        drawEffects(graphics);
        drawHPBar(graphics);
        if(shouldDrawAir(player))
            drawAir(graphics);
        else
            drawFood(graphics);
    }

    private static void drawPet(GuiGraphics graphics) {
        LivingEntity pet = PetFinder.find((LocalPlayer) PlayerHandler.getPlayerEntity());
        if(pet == null) return;
        drawBackground(graphics);
        drawPetFace(graphics, pet);
        drawPetName(graphics, pet);
        drawPetHPBar(graphics, pet);
    }

    private static void drawBackground(GuiGraphics graphics, int i, boolean petBar, int extraHeight) {
        int texW = 128;
        int texH = 64;
        int cropW = 0;
        int cropH = 36;
        int extraW = 16;

        if(petBar){
            cropH += 4;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(BACKGROUND, STARTING_X, STARTING_Y + (28 * i) + extraY,
                (texW - cropW) + extraW, texH - cropH + extraHeight,
                (float) cropW, (float) cropH,
                texW - cropW, texH - cropH,
                texW, texH);
        RenderSystem.disableBlend();
    }
    private static void drawBackground(GuiGraphics graphics, int i, boolean petBar) {
        drawBackground(graphics, i, petBar, 0);
    }
    private static void drawBackground(GuiGraphics graphics, int i, int extraHeight) {
        drawBackground(graphics, i, false, extraHeight);
    }
    private static void drawBackground(GuiGraphics graphics, int i) {
        drawBackground(graphics, i, false);
    }
    // Hardcoded pet version
    private static void drawBackground(GuiGraphics graphics) {
        drawBackground(graphics, 1, true);
    }

    private static void drawFace(GuiGraphics graphics) {
        PlayerSkin skin = PlayerHandler.getPlayerSkin();
        if(skin == null) return;
        PlayerFaceRenderer.draw(graphics, skin, STARTING_X +3, STARTING_Y +4 + extraY, 20);
    }
    private static void drawPetFace(GuiGraphics graphics, Entity pet) {
        Item itemForIcon;
        if (pet.getType() == EntityType.WOLF) itemForIcon = Items.BONE;
        else if (pet instanceof AbstractHorse) itemForIcon = Items.SADDLE;
        else
            itemForIcon = SpawnEggItem.byId(pet.getType());
        if (itemForIcon == null) return;

        graphics.pose().pushPose();
        graphics.pose().translate((float)STARTING_X + 19, (float)STARTING_Y + 30 + extraY, 0);
        graphics.pose().scale(1, 1, 1);
        graphics.renderItem(new ItemStack(itemForIcon), 0, 0);
        graphics.pose().popPose();
    }

    private static void drawLevelAndName(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        String playerName = PlayerHandler.getPlayerName();
        Integer playerLevel = PlayerHandler.getPlayerLevel();
        if(playerName == null || playerLevel == null) return;
        MutableComponent playerNameText = Component.literal(playerName);
        MutableComponent playerLevelText = Component.literal("Lv " + playerLevel + " ").withStyle(ChatFormatting.ITALIC);

        graphics.pose().pushPose();
        graphics.pose().translate((float)STARTING_X +28, (float)STARTING_Y +2 +extraY, 0);
        graphics.pose().scale(0.75f, 0.75f, 1.0f);

        graphics.drawString(font, playerLevelText.append(playerNameText),0,0, 0xFFFFFFFF);

        graphics.pose().popPose();
    }
    private static void drawPetName(GuiGraphics graphics, Entity pet) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        String name = pet.getName().getString();
        MutableComponent playerNameText = Component.literal(name);

        graphics.pose().pushPose();
        graphics.pose().translate((float)STARTING_X +27+11, (float)STARTING_Y + 2 + 28 + extraY, 0);
        graphics.pose().scale(0.75f, 0.75f, 1.0f);

        graphics.drawString(font,playerNameText,0,0, 0xFFFFFFFF);

        graphics.pose().popPose();
    }

    private enum HEART_FILL {
        EMPTY(null),
        HALF("half"),
        FULL("full");

        public final String value;

        HEART_FILL(String value) {
            this.value = value;
        }
    }

    private static HEART_FILL getHeartFill(int i, int hp){
        if(i*2 < hp){
            if(i*2 + 1 == hp){
              return HEART_FILL.HALF;
            }
            return HEART_FILL.FULL;
        }
        return HEART_FILL.EMPTY;
    }

    private static void drawHeart(GuiGraphics graphics, int x, int y, boolean blinking, String blinkingHP, String hp, String absorption){
        graphics.blitSprite(HEARTS_ICONS.get("base" + (blinking ? DAMAGED_INDICATOR : "")), x, y, ICON_SIZE, ICON_SIZE);
        if(hp != null) {
            if (blinkingHP != null)
                graphics.blitSprite(HEARTS_ICONS.get(hp + DAMAGED_INDICATOR), x, y, ICON_SIZE, ICON_SIZE);
            if(hp.startsWith(VEHICLE_INDICATOR)){
                graphics.blit(HEARTS_ICONS.get(hp), x, y, ICON_SIZE, ICON_SIZE, 9, 0, -9, 9, 9, 9);
            } else {
                graphics.blitSprite(HEARTS_ICONS.get(hp), x, y, ICON_SIZE, ICON_SIZE);
            }
        }
        if(absorption != null)
          graphics.blit(HEARTS_ICONS.get(absorption), x, y, ICON_SIZE, ICON_SIZE, 0, 0, 36, 36, 36, 36);
    }

    private record HPBarData(
            int heartCount,
            int regenAnimationHeartIndex,
            boolean isLowHealth,
            boolean isBlinking,
            HealthTracker.HealthData  healthData,
            String heartEffectPrefix) {}

    @Nullable
    private static HPBarData getHPInfo(){
        Float maxHealth = PlayerHandler.getPlayerMaxHP();
        LivingEntity player = PlayerHandler.getPlayerEntity();
        if(maxHealth == null || player == null) return null;

        HealthData.update();
        float currentHealth = (float) HealthData.health();
        float previousHealth = (float) HealthData.previousHealth();
        boolean blinking = HealthData.isBlinking();

        // Variant heart colors
        String heartPrefix = "";
        if (player.isFullyFrozen()){
            heartPrefix = "frozen_";
        } else if (player.hasEffect(MobEffects.POISON))
        {
            heartPrefix = "poisoned_";
        } else if (player.hasEffect(MobEffects.WITHER)) {
            heartPrefix = "wither_";
        }

        // Low HP Shake
        int tick = player.tickCount;
        boolean lowHealth = Mth.ceil(currentHealth) <= 4;
        SHAKE_ANIM_RANDOM.setSeed(tick * 312871L);

        // Regen effect
        int regenAnimHeartIndex = -1;
        if (player.hasEffect(MobEffects.REGENERATION)) {
            regenAnimHeartIndex = tick % Mth.ceil(maxHealth + REGEN_CYCLE_PADDING);
        }

        int hearts = Mth.ceil(maxHealth / 2f);
        int absorption = Mth.ceil(player.getAbsorptionAmount());

        return new HPBarData(hearts, regenAnimHeartIndex, lowHealth, blinking, new HealthTracker.HealthData((int) currentHealth, (int) previousHealth, absorption), heartPrefix);
    }
    private static HPBarData getHPInfo(LivingEntity pet){
        float maxHealth = pet.getMaxHealth();
        float currentHealth = pet.getHealth();

        // Low HP Shake
        int tick = pet.tickCount;
        boolean lowHealth = Mth.ceil(currentHealth) <= 4;
        SHAKE_ANIM_RANDOM.setSeed(tick * 312871L);

        int hearts = Mth.ceil(maxHealth / 2f);
        int absorption = Mth.ceil(pet.getAbsorptionAmount());

        return new HPBarData(hearts, -1, lowHealth, false, new HealthTracker.HealthData((int) currentHealth, 0, absorption), "");
    }

    private static void drawHPBar(GuiGraphics graphics) {
        HPBarData data = getHPInfo();
        if (data == null) return;

        int baseY = STARTING_Y + 9 + extraY;
        RenderSystem.enableBlend();
        // TODO: Properly handle Max HP above 40 (20 hearts).
        int heartCount = Math.min(data.heartCount, 20);
        for (int i = 0; i < heartCount; i++) {
            int localX = STARTING_X + 26 + (i % 10) * (ICON_SIZE - 1) + Mth.floor(i / 10f) * 4;
            int localY = baseY + Mth.floor(i / 10f) * (ICON_SIZE - 1);
            if (data.isLowHealth) localY += SHAKE_ANIM_RANDOM.nextInt(2);
            if (i == data.regenAnimationHeartIndex) localY -= 2;

            HEART_FILL drawPreviousHP = getHeartFill(i, data.healthData.previousHealth());
            HEART_FILL drawHP = getHeartFill(i, data.healthData.health());
            HEART_FILL drawAbsorption = getHeartFill(i, data.healthData.absorption());

            drawHeart(graphics, localX, localY, data.isBlinking,
                    (drawPreviousHP.value != null ? data.heartEffectPrefix + drawPreviousHP.value : null),
                    (drawHP.value != null ? data.heartEffectPrefix + drawHP.value : null),
                    (drawAbsorption.value != null ? ABSORPTION_INDICATOR + drawAbsorption.value : null)
                    );
        }
        RenderSystem.disableBlend();

        if(heartCount > 10) extraY += Mth.floor((heartCount - 1) / 10f) * (ICON_SIZE - 1) -2;
    }
    private static void drawPetHPBar(GuiGraphics graphics, LivingEntity pet){
        int baseY = STARTING_Y + 9 + 27 + extraY;
        HPBarData data = getHPInfo(pet);
        int heartCount = Math.min(data.heartCount, 40);

        RenderSystem.enableBlend();
        for (int i = 0; i < heartCount; i++) {
            int localX = STARTING_X + 26 + 12 + (i % 10) * (ICON_SIZE - 1) + Mth.floor(i / 10f) * 4;
            int localY = baseY + Mth.floor(i / 10f) * (ICON_SIZE - 1);
            if (data.isLowHealth) localY += SHAKE_ANIM_RANDOM.nextInt(2);

            HEART_FILL drawHP = getHeartFill(i, data.healthData.health());
            HEART_FILL drawAbsorption = getHeartFill(i, data.healthData.absorption());

            graphics.pose().pushPose();
            drawHeart(graphics, localX, localY, false,
                    null,
                    (drawHP.value != null ? VEHICLE_INDICATOR + drawHP.value : null),
                    (drawAbsorption.value != null ? ABSORPTION_INDICATOR + drawAbsorption.value : null)
            );
            graphics.pose().popPose();
        }
        RenderSystem.disableBlend();
    }
    private static void drawFood(GuiGraphics graphics) {
        Player player = (Player) PlayerHandler.getPlayerEntity();
        if (player == null) return;

        FoodData foodData = player.getFoodData();
        int food = foodData.getFoodLevel();
        String variant = player.hasEffect(MobEffects.HUNGER) ? "_hunger" : "";

        int tick = player.tickCount;
        boolean shaking = foodData.getSaturationLevel() <= 0f && tick % (food * 3 + 1) == 0;
        SHAKE_ANIM_RANDOM.setSeed(tick * 4517L);

        int baseY = STARTING_Y + 19 + extraY;

        for (int i = 0; i < 10; i++) {
            int localX = STARTING_X + 26 + i * (ICON_SIZE - 1);
            int localY = baseY;
            if (shaking) localY += SHAKE_ANIM_RANDOM.nextInt(3) - 1;
            graphics.blit(FOOD_ICONS.get("empty" + variant), localX, localY, ICON_SIZE, ICON_SIZE, 9, 0, -9, 9, 9, 9);

            if (i * 2 + 1 < food) {
                graphics.blit(FOOD_ICONS.get("full" + variant), localX, localY, ICON_SIZE, ICON_SIZE, 9, 0, -9, 9, 9, 9);
            } else if (i * 2 + 1 == food) {
                graphics.blit(FOOD_ICONS.get("half" + variant), localX, localY, ICON_SIZE, ICON_SIZE, 9, 0, -9, 9, 9, 9);
            }
        }
    }

    private static void drawAir(GuiGraphics graphics) {
        LivingEntity player = PlayerHandler.getPlayerEntity();
        if (player == null) return;

        if(AirData == null){
            AirData = new AirTracker(player);
        }
        AirData.update();
        int airSupply = AirData.air();
        int previousAir = AirData.previousAir();
        int max = Mth.ceil(player.getMaxAirSupply() / 30f);
        boolean popping = AirData.isPopping();

        int baseY = STARTING_Y + 19 + extraY;
        for (int i = 0; i < max; i++) {
            int localX = STARTING_X + 26 + i * (ICON_SIZE - 1);
            if(i < Math.min(airSupply, previousAir)){
                graphics.blitSprite(AIR_ICONS.get(""), localX, baseY, ICON_SIZE, ICON_SIZE);
            }
            else if(i < Math.max(airSupply, previousAir)){
                String sprite = popping ? "" : "_bursting";
                graphics.blitSprite(AIR_ICONS.get(sprite), localX, baseY, ICON_SIZE, ICON_SIZE);
                }
            else break;
            }
        }

    private static void drawEffect(GuiGraphics graphics, MobEffectInstance effect, int position){
        int localX = STARTING_X + 102;
        int localY = STARTING_Y + 10 + extraY;

        TextureAtlasSprite sprite = Minecraft.getInstance().getMobEffectTextures().get(effect.getEffect());
        Font font = Minecraft.getInstance().font;
        int spacing = (11 * position);

        RenderSystem.enableBlend();
        graphics.blit(localX + spacing, localY, 0, ICON_SIZE, ICON_SIZE, sprite);
        RenderSystem.disableBlend();

        String text = TimeTextFormatter.ticksToCompactTimeString(effect.isInfiniteDuration() ? -1 : effect.getDuration());
        float scale = 0.5f;
        float width = font.width(text) * scale;

        graphics.pose().pushPose();
        graphics.pose().translate(localX + (ICON_SIZE/2.0f) - (width/2.0f) + spacing, localY + 2.0f + ICON_SIZE, 0);
        graphics.pose().scale(scale, scale, 1f);
        graphics.drawString(font, text, 0, 0, 0xFFFFFFFF, true);
        graphics.pose().popPose();
    }

    private static List<MobEffectInstance> prioritizeEffects(
            List<MobEffectInstance> effects, List<Holder<MobEffect>> prioritizedEffects) {

        List<MobEffectInstance> ordered = new ArrayList<>();

        for (Holder<MobEffect> prioritized : prioritizedEffects) {
            effects.stream()
                    .filter(e -> e.getEffect().equals(prioritized) && !e.isInfiniteDuration())
                    .findFirst()
                    .ifPresent(ordered::add);
        }

        for (MobEffectInstance effect : effects) {
            if (prioritizedEffects.contains(effect.getEffect()) || effect.isInfiniteDuration()) continue;
            ordered.add(effect);
        }
        return ordered;
    }

    @Nullable
    private static EffectHelper.EffectLists getEffects(){
        EffectHelper.EffectLists effectLists = EffectHelper.getEffects(PlayerHandler.getPlayerEntity());
        List<MobEffectInstance> buffs = new ArrayList<>();
        List<MobEffectInstance> debuffs = new ArrayList<>();
        List<MobEffectInstance> neutrals;

        if (effectLists == null) return null;
        if(effectLists.buffs() != null && !effectLists.buffs().isEmpty())
            buffs = prioritizeEffects(effectLists.buffs(), List.of(MobEffects.ABSORPTION));
        if(effectLists.debuffs() != null && !effectLists.debuffs().isEmpty())
            debuffs = prioritizeEffects(effectLists.debuffs(), List.of(MobEffects.POISON, MobEffects.WITHER));
        neutrals = effectLists.neutrals();
        return new EffectHelper.EffectLists(buffs, debuffs, neutrals);
    }

    private static void drawEffects(GuiGraphics graphics) {
        EffectHelper.EffectLists effectLists = getEffects();
        if(effectLists == null) return;

        List<MobEffectInstance> buffs = effectLists.buffs();
        List<MobEffectInstance> debuffs = effectLists.debuffs();
        List<MobEffectInstance> neutrals = effectLists.neutrals();

        List<MobEffectInstance> effects = new ArrayList<>();

        int buffIterator;
        int debuffIterator;
        int neutralIterator;

        for(buffIterator=0; buffIterator < BUFF_PRIORITY_SLOTS && buffIterator < buffs.size(); buffIterator++) {
            effects.add(buffs.get(buffIterator));
        }
        for(debuffIterator=0; debuffIterator < DEBUFF_PRIORITY_SLOTS && debuffIterator < debuffs.size(); debuffIterator++) {
            effects.add(debuffs.get(debuffIterator));
        }
        for(neutralIterator=0; neutralIterator + effects.size() < MAX_EFFECTS && neutralIterator < neutrals.size(); neutralIterator++) {
            effects.add(neutrals.get(neutralIterator));
        }

        while(effects.size() < MAX_EFFECTS) {
            if(buffIterator < buffs.size()){
                effects.add(buffs.get(buffIterator));
                buffIterator++;
            } else if(debuffIterator < debuffs.size()){
                effects.add(debuffs.get(debuffIterator));
                debuffIterator++;
            } else if(neutralIterator < neutrals.size()){
                effects.add(neutrals.get(neutralIterator));
                neutralIterator++;
            }
            else{
                break;
            }
        }

        for (int i = 0; i < effects.size(); i++) {
            drawEffect(graphics, effects.get(i), i);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        HealthData.reset();
        AirData = null;
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        HealthData.reset();
        AirData = null;
    }

    @SubscribeEvent
    public static void onRespawn(ClientPlayerNetworkEvent.Clone event) {
        HealthData.reset();
        AirData = null;
    }
}