package dev.jianghu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = BaozouWorld.ID, dist = Dist.CLIENT)
public final class ArrivalClient {
    public ArrivalClient(IEventBus bus) {
        bus.addListener(this::registerScreens);
        bus.addListener(this::registerEntityRenderers);
        NeoForge.EVENT_BUS.addListener(this::addInventoryButton);
    }

    private void addInventoryButton(ScreenEvent.Init.Post event) {
        var screen = event.getScreen();
        if (!(screen instanceof AbstractContainerScreen<?> container)
                || (!(container.getMenu() instanceof InventoryMenu) && !(screen instanceof CreativeModeInventoryScreen))) {
            return;
        }
        event.addListener(new InventoryStatsButton(container));
    }

    private static final class InventoryStatsButton extends Button {
        private final AbstractContainerScreen<?> inventory;

        private InventoryStatsButton(AbstractContainerScreen<?> inventory) {
            super(Button.builder(JianghuAttributesScreen.text("button"), button ->
                    Minecraft.getInstance().pushGuiLayer(new JianghuAttributesScreen())).size(75, 16));
            this.inventory = inventory;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            Minecraft client = Minecraft.getInstance();
            int left = inventory.getGuiLeft();
            int top = inventory.getGuiTop();
            int right = left + inventory.getXSize();
            int panelWidth = Math.max(94, client.font.width(JianghuAttributesScreen.text("button")) + 18);
            boolean bookOpen = inventory instanceof RecipeUpdateListener recipe && recipe.getRecipeBookComponent().isVisible();
            boolean hasEffects = client.player != null && !client.player.getActiveEffects().isEmpty();
            int gap = inventory instanceof InventoryScreen || inventory instanceof CreativeModeInventoryScreen ? 4 : 22;
            int panelX = -1;
            if (!hasEffects && inventory.width - right >= panelWidth + gap + 4) {
                panelX = right + gap;
            } else if (!bookOpen && inventory instanceof InventoryScreen && left >= panelWidth + 8) {
                panelX = left - panelWidth - 4;
            }

            if (panelX >= 0 && client.player != null) {
                JianghuAttributesScreen.renderSidebar(graphics, client.font, client.player, panelX, top, panelWidth);
                setMessage(JianghuAttributesScreen.text("details"));
                setWidth(panelWidth - 12);
                setPosition(panelX + 6, top + 79);
            } else {
                setMessage(JianghuAttributesScreen.text("button"));
                setWidth(Math.max(75, client.font.width(getMessage()) + 12));
                int offset = inventory instanceof CreativeModeInventoryScreen ? 45 : 19;
                setPosition(right - getWidth() - 1, Math.max(0, top - offset));
            }
            // The recipe book can move the inventory without reinitializing the screen.
            isHovered = mouseX >= getX() && mouseY >= getY()
                    && mouseX < getX() + getWidth() && mouseY < getY() + getHeight();
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
        }
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(BaozouWorld.ARRIVAL_MENU.get(), ArrivalScreen::new);
    }

    private void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BaozouWorld.CONCEALED_PROJECTILE.get(), context -> new ThrownItemRenderer<>(context, 0.6F, false));
    }
}
