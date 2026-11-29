package dev.jianghu;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

final class JianghuAttributesScreen extends Screen {
    private static final int WIDTH = 280;
    private static final int HEIGHT = 218;
    private static final int INK = 0xFF2D342B;
    private static final int MUTED = 0xFF53634F;
    private static final int ACCENT = 0xFF285541;
    private static final DecimalFormat NUMBER = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    JianghuAttributesScreen() {
        super(text("title"));
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        addRenderableWidget(Button.builder(text("back"), button -> onClose())
                .bounds(left + 16, top + 189, WIDTH - 32, 18).build());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xFF29423A);
        graphics.fill(left + 4, top + 4, left + WIDTH - 4, top + HEIGHT - 4, 0xFFF4EACD);
        graphics.drawString(font, title, left + 16, top + 13, INK, false);
        if (minecraft != null && minecraft.player != null) {
            Player player = minecraft.player;
            row(graphics, left, top + 33, player, JianghuAttributes.STRENGTH);
            row(graphics, left, top + 49, player, JianghuAttributes.AGILITY);
            row(graphics, left, top + 65, player, JianghuAttributes.CONSTITUTION);
            row(graphics, left, top + 81, player, JianghuAttributes.INSIGHT);
            graphics.fill(left + 16, top + 97, left + WIDTH - 16, top + 98, 0xFFB4BE9A);
            boolean inJianghu = player.level().dimension().equals(ArrivalTerminal.ARRIVAL_WORLD);
            graphics.drawString(font, text(inJianghu ? "active" : "outside"), left + 16, top + 108, MUTED, false);
            double attack = inJianghu ? JianghuStats.attackBonus(player.getAttributeValue(JianghuAttributes.STRENGTH)) : 0;
            double health = inJianghu ? JianghuStats.appliedBonus(player, Attributes.MAX_HEALTH, JianghuStats.HEALTH) : 0;
            double speed = inJianghu ? JianghuStats.appliedBonus(player, Attributes.MOVEMENT_SPEED, JianghuStats.MOVEMENT) * 100 : 0;
            graphics.drawString(font, text("attack", signed(attack)), left + 16, top + 126, INK, false);
            graphics.drawString(font, text("health", signed(health), NUMBER.format(player.getMaxHealth())),
                    left + 16, top + 141, INK, false);
            graphics.drawString(font, text("movement", signed(speed)), left + 16, top + 156, INK, false);
            graphics.drawString(font, text("combat",
                    NUMBER.format(JianghuCombat.rating(player, JianghuAttributes.ACCURACY)),
                    NUMBER.format(JianghuCombat.rating(player, JianghuAttributes.DODGE))),
                    left + 16, top + 171, INK, false);
        }

    }

    private void row(GuiGraphics graphics, int left, int y, Player player, Holder<Attribute> attribute) {
        row(graphics, font, player, attribute, left + 16, left + WIDTH - 16, y, true);
    }

    static void renderSidebar(GuiGraphics graphics, Font font, Player player, int x, int y, int width) {
        graphics.fill(x, y, x + width, y + 101, 0xFF29423A);
        graphics.fill(x + 2, y + 2, x + width - 2, y + 99, 0xFFF4EACD);
        graphics.drawString(font, text("button"), x + 8, y + 8, INK, false);
        int left = x + 8;
        int right = x + width - 8;
        row(graphics, font, player, JianghuAttributes.STRENGTH, left, right, y + 25, false);
        row(graphics, font, player, JianghuAttributes.AGILITY, left, right, y + 38, false);
        row(graphics, font, player, JianghuAttributes.CONSTITUTION, left, right, y + 51, false);
        row(graphics, font, player, JianghuAttributes.INSIGHT, left, right, y + 64, false);
    }

    private static void row(GuiGraphics graphics, Font font, Player player, Holder<Attribute> attribute,
                            int left, int right, int y, boolean showBase) {
        var instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        graphics.drawString(font, Component.translatable(attribute.value().getDescriptionId()), left, y, INK, false);
        String current = NUMBER.format(instance.getValue());
        Component value = showBase ? text("value", current, NUMBER.format(instance.getBaseValue())) : Component.literal(current);
        graphics.drawString(font, value, right - font.width(value), y, ACCENT, false);
    }

    private String signed(double value) {
        return (value >= 0 ? "+" : "") + NUMBER.format(value);
    }

    static Component text(String key, Object... args) {
        return Component.translatable("screen.baozou_world.stats." + key, args);
    }
}
