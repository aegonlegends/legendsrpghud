package io.github.aegonlegends.legendsrpghud.elements;

import io.github.aegonlegends.legendsrpghud.LegendsRPGHUDClient;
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

@EventBusSubscriber(modid = LegendsRPGHUDClient.MODID, value = Dist.CLIENT)
public class ArmorDurabilityBar {

    private ArmorDurabilityBar(){}

    @SubscribeEvent
    public static void drawMenu(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(LegendsRPGHUDClient.MODID, "armor_durability"),
                (graphics, deltaTracker) -> {
                    if (Minecraft.getInstance().options.hideGui) {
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

        int baseX = graphics.guiWidth() / 2 + 78;
        int baseY = graphics.guiHeight() - 42;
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
