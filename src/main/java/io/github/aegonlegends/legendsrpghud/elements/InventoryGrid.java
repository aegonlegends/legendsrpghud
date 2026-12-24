package io.github.aegonlegends.legendsrpghud.elements;

import io.github.aegonlegends.legendsrpghud.ClientConfig;
import io.github.aegonlegends.legendsrpghud.LegendsRPGHUD;
import io.github.aegonlegends.legendsrpghud.utils.PlayerHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = LegendsRPGHUD.MODID, value = Dist.CLIENT)
public class InventoryGrid {
    private InventoryGrid() {}

    private static final int COLOR_EMPTY         = 0x33FFFFFF;
    private static final int COLOR_PARTIAL       = 0xFF4594FF;
    private static final int COLOR_FULL          = 0xFFFF4D4D;
    private static final int COLOR_UNSTACKABLE   = 0xFF699439;

    private static final int BORDER_EMPTY        = 0x99999999;
    private static final int BORDER_PARTIAL      = 0xFF3A7BFF;
    private static final int BORDER_FULL         = 0xFFE04040;
    private static final int BORDER_UNSTACKABLE  = 0xFF577C2E;

    @SubscribeEvent
    public static void drawMenu(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(LegendsRPGHUD.MODID, "inventory_grid"),
                (graphics, deltaTracker) -> {
                    if (Minecraft.getInstance().options.hideGui || ClientConfig.DISPLAY_INVENTORY_GRID.isFalse()) {
                        return;
                    }
                    drawInventoryMap(graphics);
                });
    }

    private static int getSlotColor(ItemStack stack) {
        if (stack.isEmpty()) return COLOR_EMPTY;

        int max = stack.getMaxStackSize();
        if (max == 1) return COLOR_UNSTACKABLE;
        return stack.getCount() >= max ? COLOR_FULL : COLOR_PARTIAL;
    }

    private static int getBorderColor(ItemStack stack) {
        return switch (getSlotColor(stack)) {
            case COLOR_PARTIAL -> BORDER_PARTIAL;
            case COLOR_FULL -> BORDER_FULL;
            case COLOR_UNSTACKABLE -> BORDER_UNSTACKABLE;
            default -> BORDER_EMPTY;
        };
    }

    public static void drawInventoryMap(GuiGraphics graphics) {
        Player player = (Player) PlayerHandler.getPlayerEntity();
        if (player == null) return;
        Inventory inv = player.getInventory();

        int baseX = (graphics.guiWidth() / 2 + 166) + ClientConfig.INVENTORY_GRID_X.getAsInt();
        int baseY = graphics.guiHeight() - 18  + ClientConfig.INVENTORY_GRID_Y.getAsInt();
        int cell = 4;

        for (int row = 0; row < 3; row++) { // 3 rows to ignore the hotbar
            for (int col = 0; col < 9; col++) {
                int slot = 9 + row * 9 + col;

                int x = baseX + col * (cell + 1);
                int y = baseY + row * (cell + 1) ;
                graphics.fill(x, y, x + cell, y + cell, getBorderColor(inv.getItem(slot)));
                graphics.fill(x+1, y+1, x + cell, y + cell, getSlotColor(inv.getItem(slot)));
            }
        }
    }
}
