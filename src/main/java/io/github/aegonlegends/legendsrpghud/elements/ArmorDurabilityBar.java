package io.github.aegonlegends.legendsrpghud.elements;

import io.github.aegonlegends.legendsrpghud.ClientConfig;
import io.github.aegonlegends.legendsrpghud.LegendsRPGHUD;
import io.github.aegonlegends.legendsrpghud.utils.PlayerHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = LegendsRPGHUD.MODID, value = Dist.CLIENT)
public class ArmorDurabilityBar {

    private ArmorDurabilityBar(){}

    @SubscribeEvent
    public static void drawMenu(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(LegendsRPGHUD.MODID, "armor_durability"),
                (graphics, deltaTracker) -> {
                    if (Minecraft.getInstance().options.hideGui || ClientConfig.DISPLAY_ARMOR_DURABILITY_BAR.isFalse()) {
                        return;
                    }
                    drawArmorAndDurability(graphics);
                });
    }

    private static void drawArmorAndDurability(GuiGraphics graphics) {
        LivingEntity player = PlayerHandler.getPlayerEntity();
        if (player == null) return;

        EquipmentSlot[] armorSlots =
                {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

        int baseX = graphics.guiWidth() / 2 + 78 + ClientConfig.ARMOR_DURABILITY_X.getAsInt();
        int baseY = graphics.guiHeight() - 42 + ClientConfig.ARMOR_DURABILITY_Y.getAsInt();
        int x = 0;
        int i = 0;

        for (EquipmentSlot slot : armorSlots) {
            ItemStack itemStack = player.getItemBySlot(slot);
            if (itemStack.isEmpty()) continue;

            x = i * 12;
            graphics.pose().pushPose();
            graphics.pose().translate((float) baseX - x, (float) baseY, 0);
            graphics.pose().scale(0.75f, 0.75f, 1f);
            graphics.renderItem(itemStack, 0, 0);
            graphics.renderItemDecorations(Minecraft.getInstance().font, itemStack, 0, 0);
            graphics.pose().popPose();
            i++;
        }

    }
}
