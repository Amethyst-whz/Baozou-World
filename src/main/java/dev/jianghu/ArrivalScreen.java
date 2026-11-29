package dev.jianghu;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Arrays;

public final class ArrivalScreen extends AbstractContainerScreen<ArrivalMenu> {
    private static final int PAPER = 0xFFF3E9CA;
    private static final int INK = 0xFF283128;
    private static final int ACCENT = 0xFF426349;
    private static final int MUTED = 0xFF505A45;
    private static final String[] ATTRIBUTES = {"strength", "agility", "constitution", "insight"};

    private final Inventory playerInventory;
    private final int[] attributes = new int[ATTRIBUTES.length];
    private Page page = Page.DESTINATION;
    private boolean initialReview;
    private int background;
    private int appearance;
    private boolean feminine;
    private int talent;
    private String nickname;
    private EditBox nicknameField;
    private Button nextButton;
    private Runnable repeatAction;
    private long repeatAt;

    public ArrivalScreen(ArrivalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        playerInventory = inventory;
        imageWidth = 300;
        imageHeight = 222;
        ArrivalProfile saved = menu.profile();
        if (saved.valid()) {
            nickname = saved.nickname();
            background = saved.background();
            appearance = saved.appearance();
            feminine = saved.feminine();
            talent = saved.talent();
            attributes[0] = saved.strength();
            attributes[1] = saved.agility();
            attributes[2] = saved.constitution();
            attributes[3] = saved.insight();
            page = Page.REVIEW;
            initialReview = true;
        } else {
            nickname = inventory.player.getGameProfile().getName();
            Arrays.fill(attributes, ArrivalProfile.BASE);
        }
        if (menu.returning()) {
            page = Page.RETURN;
        }
    }

    @Override
    protected void init() {
        super.init();
        nicknameField = null;
        nextButton = null;
        repeatAction = null;
        switch (page) {
            case DESTINATION -> {
                button("location", 63, 70, 174, () -> setPage(Page.PRESENTATION));
                button("castle", 63, 98, 174, () -> {}).active = false;
                button("metropolis", 63, 126, 174, () -> {}).active = false;
            }
            case PRESENTATION -> {
                button("presentation.masculine", 53, 76, 194, () -> selectPresentation(false));
                button("presentation.feminine", 53, 108, 194, () -> selectPresentation(true));
                button("back", 22, 184, 118, () -> setPage(Page.DESTINATION));
            }
            case BACKGROUND, APPEARANCE, TALENT -> buildChoices();
            case ATTRIBUTES -> buildAttributes();
            case RETURN -> button("return.confirm", 61, 90, 178,
                    () -> PacketDistributor.sendToServer(new ArrivalPayload(menu.containerId, ArrivalProfile.EMPTY)));
            case REVIEW -> {
                button(initialReview ? "edit" : "back", 22, 184, 118,
                        () -> setPage(initialReview ? Page.DESTINATION : Page.ATTRIBUTES));
                nextButton = button("arrive", 154, 184, 124, this::submit);
                updateNextButton();
            }
        }
    }

    private void selectPresentation(boolean feminine) {
        this.feminine = feminine;
        setPage(Page.BACKGROUND);
    }

    private void buildChoices() {
        int count = page == Page.TALENT ? ArrivalProfile.TALENT_COUNT : ArrivalProfile.CHOICE_COUNT;
        for (int row = 0; row < count; row++) {
            int choice = page == Page.TALENT ? (row + 1) % count : count - 1 - row;
            int price = switch (page) {
                case BACKGROUND -> menu.gold().backgroundDue(choice);
                case APPEARANCE -> menu.gold().appearanceDue(background, choice);
                default -> menu.gold().talentDue(choice);
            };
            Component name = switch (page) {
                case BACKGROUND -> backgroundName(choice);
                case APPEARANCE -> appearanceName(choice);
                default -> text("talent." + choice);
            };
            Component label = price == 0 ? text("tier.free", name) : text("tier.price", name, price);
            Button choiceButton = button(label, 36, 64 + row * (count == 5 ? 22 : 25), 228, () -> selectChoice(choice));
            if (page == Page.BACKGROUND) {
                choiceButton.setTooltip(Tooltip.create(text("rewards." + choice)));
            }
        }
        button("back", 22, 184, 118, () -> setPage(Page.values()[page.ordinal() - 1]));
    }

    private void selectChoice(int choice) {
        switch (page) {
            case BACKGROUND -> {
                background = choice;
                setPage(Page.APPEARANCE);
            }
            case APPEARANCE -> {
                appearance = choice;
                setPage(Page.TALENT);
            }
            case TALENT -> {
                talent = choice;
                setPage(Page.ATTRIBUTES);
            }
            default -> throw new IllegalStateException("No choice available on " + page);
        }
    }

    private Component backgroundName(int tier) {
        return text("origin." + tier + (feminine ? ".f" : ".m"));
    }

    private Component appearanceName(int tier) {
        return text("look." + background + "." + tier + (feminine ? ".f" : ".m"));
    }

    private void buildAttributes() {
        button("auto_assign", 153, 50, 106, this::autoAssign);
        for (int index = 0; index < ATTRIBUTES.length; index++) {
            int attribute = index;
            int row = 70 + index * 19;
            repeatButton("minus", 180, row, () -> adjust(attribute, -1));
            repeatButton("plus", 238, row, () -> adjust(attribute, 1));
        }
        nicknameField = addRenderableWidget(new EditBox(font, leftPos + 116, topPos + 149, 143, 18, text("nickname")));
        nicknameField.setMaxLength(ArrivalProfile.NICKNAME_LIMIT);
        nicknameField.setValue(nickname);
        nicknameField.setResponder(value -> {
            nickname = value;
            updateNextButton();
        });
        button("back", 22, 184, 118, () -> setPage(Page.TALENT));
        nextButton = button("review", 154, 184, 124, () -> setPage(Page.REVIEW));
        updateNextButton();
    }

    private void repeatButton(String key, int x, int y, Runnable action) {
        addRenderableWidget(new TerminalButton(leftPos + x, topPos + y, 21, text(key), action) {
            @Override
            public void onClick(double mouseX, double mouseY) {
                super.onClick(mouseX, mouseY);
                repeatAction = action;
                repeatAt = Util.getMillis() + 280;
            }
        });
    }

    @Override
    protected void containerTick() {
        if (page == Page.REVIEW) {
            updateNextButton();
        }
        if (repeatAction == null || minecraft == null) {
            return;
        }
        if (GLFW.glfwGetMouseButton(minecraft.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_RELEASE) {
            repeatAction = null;
            return;
        }
        long now = Util.getMillis();
        if (now >= repeatAt) {
            repeatAction.run();
            repeatAt = now + 58;
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int mouseButton) {
        if (mouseButton == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            repeatAction = null;
        }
        return super.mouseReleased(mouseX, mouseY, mouseButton);
    }

    private void autoAssign() {
        while (remainingPoints() > 0) {
            int lowest = 0;
            for (int index = 1; index < attributes.length; index++) {
                if (attributes[index] < attributes[lowest]) {
                    lowest = index;
                }
            }
            attributes[lowest]++;
        }
        updateNextButton();
    }

    private void adjust(int index, int delta) {
        if (delta < 0 ? attributes[index] > ArrivalProfile.BASE : remainingPoints() > 0) {
            attributes[index] += delta;
            updateNextButton();
        }
    }

    private int remainingPoints() {
        return 4 * ArrivalProfile.BASE + ArrivalProfile.POINTS - Arrays.stream(attributes).sum();
    }

    private void updateNextButton() {
        if (nextButton != null) {
            ArrivalProfile draft = profile();
            nextButton.active = draft.valid() && (page != Page.REVIEW
                    || ArrivalGold.carriedBy(playerInventory) >= menu.gold().totalDue(draft));
        }
    }

    private ArrivalProfile profile() {
        return new ArrivalProfile(nickname.strip(), background, appearance,
                attributes[0], attributes[1], attributes[2], attributes[3], feminine, talent);
    }

    private void submit() {
        ArrivalProfile profile = profile();
        if (profile.valid() && ArrivalGold.carriedBy(playerInventory) >= menu.gold().totalDue(profile)) {
            PacketDistributor.sendToServer(new ArrivalPayload(menu.containerId, profile));
        }
    }

    private void setPage(Page next) {
        initialReview = false;
        page = next;
        rebuildWidgets();
    }

    private Button button(String key, int x, int y, int width, Runnable action) {
        return button(text(key), x, y, width, action);
    }

    private Button button(Component label, int x, int y, int width, Runnable action) {
        return addRenderableWidget(new TerminalButton(leftPos + x, topPos + y, width, label, action));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x - 3, y - 3, x + imageWidth + 3, y + imageHeight + 3, 0xFF080E10);
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF395358);
        graphics.fill(x + 8, y + 30, x + 292, y + 205, 0xFF253433);
        graphics.fill(x + 12, y + 34, x + 288, y + 202, PAPER);
        graphics.fill(x + 8, y + 7, x + 292, y + 26, 0xFF263B39);
        graphics.fill(x + 244, y + 13, x + 249, y + 19, 0xFF9BD7AB);
        graphics.fill(x + 254, y + 13, x + 278, y + 19, 0xFF142221);
        for (int key = 0; key < 6; key++) {
            int keyX = x + 26 + key * 12;
            graphics.fill(keyX, y + 210, keyX + 8, y + 215, 0xFFBBC8A5);
        }
        graphics.fill(x + 196, y + 210, x + 272, y + 215, 0xFF253433);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 16, 12, PAPER, false);
        if (page != Page.ATTRIBUTES) {
            Component heading = text("page." + page.name().toLowerCase(java.util.Locale.ROOT));
            graphics.drawString(font, heading, (imageWidth - font.width(heading)) / 2, 46, INK, false);
        }

        switch (page) {
            case DESTINATION -> graphics.drawString(font, text("route_hint"), 63, 158, MUTED, false);
            case ATTRIBUTES -> {
                graphics.drawString(font, text("points", remainingPoints()), 24, 56, MUTED, false);
                for (int index = 0; index < ATTRIBUTES.length; index++) {
                    int row = 75 + index * 19;
                    graphics.drawString(font, text(ATTRIBUTES[index]), 25, row, INK, false);
                    String value = attributes[index] + (talent == index + 1 ? " +10" : "");
                    graphics.drawString(font, value, 219 - font.width(value) / 2, row, INK, false);
                }
                graphics.drawString(font, text("nickname"), 25, 154, INK, false);
            }
            case REVIEW -> {
                graphics.drawString(font, text("profile_name", nickname.strip()), 24, 63, INK, false);
                graphics.drawString(font, text("location"), 24, 77, INK, false);
                graphics.drawString(font, backgroundName(background), 24, 91, INK, false);
                graphics.drawString(font, appearanceName(appearance), 24, 105, INK, false);
                graphics.drawString(font, text("talent." + talent), 24, 119, INK, false);
                for (int index = 0; index < ATTRIBUTES.length; index++) {
                    graphics.drawString(font, text("attribute_value", text(ATTRIBUTES[index]), attributes[index] + (talent == index + 1 ? 10 : 0)),
                            24 + (index % 2) * 130, 138 + (index / 2) * 13, ACCENT, false);
                }
                int due = menu.gold().totalDue(profile());
                int carried = ArrivalGold.carriedBy(playerInventory);
                graphics.drawString(font, text("total_gold", due, carried), 24, 171,
                        carried >= due ? ACCENT : 0xFF8F3829, false);
            }
            default -> {
            }
        }
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("screen.baozou_world." + key, args);
    }

    private static class TerminalButton extends Button {
        TerminalButton(int x, int y, int width, Component text, Runnable action) {
            super(x, y, width, 18, text, ignored -> action.run(), DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int x = getX();
            int y = getY();
            boolean highlighted = active && isHoveredOrFocused();
            graphics.fill(x, y, x + getWidth(), y + getHeight(), highlighted ? 0xFF41684A : 0xFF786F54);
            graphics.fill(x + 1, y + 1, x + getWidth() - 1, y + getHeight() - 1,
                    highlighted ? 0xFFE1EDBE : active ? 0xFFFFF2CA : 0xFFE3DBBF);
            var font = Minecraft.getInstance().font;
            graphics.drawString(font, getMessage(), x + (getWidth() - font.width(getMessage())) / 2, y + 5,
                    active ? INK : 0xFF696651, false);
        }
    }

    private enum Page {
        DESTINATION, PRESENTATION, BACKGROUND, APPEARANCE, TALENT, ATTRIBUTES, REVIEW, RETURN
    }
}
