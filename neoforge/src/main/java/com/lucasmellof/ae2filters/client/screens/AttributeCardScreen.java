package com.lucasmellof.ae2filters.client.screens;

import java.util.ArrayList;
import java.util.List;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.attribute.AttributeRule;
import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.lucasmellof.ae2filters.attribute.list.PatternAttribute;
import com.lucasmellof.ae2filters.attribute.list.RecipeInputAttribute;
import com.lucasmellof.ae2filters.client.widgets.SlotBackgrounds;
import com.lucasmellof.ae2filters.client.widgets.ToolbarButton;
import com.lucasmellof.ae2filters.item.AttributeFilterConfig;
import com.lucasmellof.ae2filters.menu.AttributeCardMenu;
import com.mojang.blaze3d.platform.InputConstants;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

import appeng.api.stacks.AEKey;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.AETextField;
import appeng.client.gui.widgets.Scrollbar;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class AttributeCardScreen extends AEBaseScreen<AttributeCardMenu> {

    private static final int LIST_X = 8;
    private static final int LIST_Y = 42;
    private static final int LIST_WIDTH = 162;
    private static final int ROW_HEIGHT = 12;
    private static final int VISIBLE_ROWS = 7;

    private static final int LIST_COLOR = 0xFF2B2B33;
    private static final int HOVER_COLOR = 0x40FFFFFF;
    private static final int REQUIRED_COLOR = 0xFF7CE38B;
    private static final int INVERTED_COLOR = 0xFFFF8A80;
    private static final int SUGGESTION_COLOR = 0xFFB8B8C4;

    /** Either on the card already, or a suggestion if {@code ruleIndex} is negative. */
    private record Row(AttributeRule rule, int ruleIndex) {
        boolean isSuggestion() {
            return ruleIndex < 0;
        }
    }

    private final Scrollbar scrollbar;
    private final AETextField pattern;

    private List<Row> rows = List.of();
    private List<FilterAttribute> suggestions = List.of();
    @Nullable
    private AEKey suggestionsFor;

    public AttributeCardScreen(AttributeCardMenu menu, Inventory playerInventory, Component title,
            ScreenStyle style) {
        super(menu, playerInventory, title, style);
        this.scrollbar = widgets.addScrollBar("scrollbar");

        this.pattern = widgets.addTextField("pattern");
        pattern.setMaxLength(PatternAttribute.MAX_LENGTH);
        pattern.setPlaceholder(Constants.text("attribute.pattern.placeholder"));
        pattern.setTooltipMessage(List.of(Constants.text("attribute.pattern.hint"),
                Constants.text("attribute.pattern.hint.id"), Constants.text("attribute.pattern.hint.tag"),
                Constants.text("attribute.pattern.hint.mod"), Constants.text("attribute.pattern.hint.regex")));
        pattern.setResponder(text -> pattern.setTextColor(style.getColor(
                text.isBlank() || PatternAttribute.parse(text).isPresent()
                        ? PaletteColor.TEXTFIELD_TEXT
                        : PaletteColor.TEXTFIELD_ERROR)
                .toARGB()));

        addToLeftToolbar(new ToolbarButton(this::describeMode, menu::cycleMode));
        addToLeftToolbar(new ToolbarButton(
                () -> new ToolbarButton.State("clear",
                        List.of(Constants.text("clear"), Constants.text("attribute.clear.hint"))),
                () -> menu.setRules(List.of())));
    }

    private ToolbarButton.State describeMode() {
        var mode = menu.config.mode();
        var icon = switch (mode) {
            case ANY -> "allow";
            case ALL -> "allow_all";
            case NONE -> "deny";
        };
        return new ToolbarButton.State(icon, List.of(mode.describe(), Constants.text("match_mode.hint")));
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        var sample = menu.getSample();
        if (sample == null) {
            suggestions = List.of();
        } else if (!sample.equals(suggestionsFor)) {
            // Searches all recipes, so not every frame.
            suggestions = AttributeType.attributesOf(sample);
        }
        suggestionsFor = sample;

        rows = createRows(menu.config);
        scrollbar.setRange(0, Math.max(0, rows.size() - VISIBLE_ROWS), 2);
    }

    private List<Row> createRows(AttributeFilterConfig config) {
        var result = new ArrayList<Row>();
        for (var i = 0; i < config.rules().size(); i++) {
            result.add(new Row(config.rules().get(i), i));
        }
        for (var attribute : suggestions) {
            if (config.rules().stream().noneMatch(rule -> rule.attribute().equals(attribute))) {
                result.add(new Row(new AttributeRule(attribute, false), -1));
            }
        }
        if (menu.getSample() != null) {
            for (var type : menu.recipeSuggestions.types()) {
                var attribute = new RecipeInputAttribute(type);
                if (config.rules().stream().noneMatch(rule -> rule.attribute().equals(attribute))) {
                    result.add(new Row(new AttributeRule(attribute, false), -1));
                }
            }
        }
        return result;
    }

    @Override
    public void drawBG(GuiGraphicsExtractor graphics, int offsetX, int offsetY, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(graphics, offsetX, offsetY, mouseX, mouseY, partialTicks);
        SlotBackgrounds.draw(graphics, this);

        var left = offsetX + LIST_X;
        var top = offsetY + LIST_Y;
        graphics.fill(left - 1, top - 1, left + LIST_WIDTH + 1, top + VISIBLE_ROWS * ROW_HEIGHT + 1, LIST_COLOR);
        graphics.fill(left + LIST_WIDTH + 3, top - 1, left + LIST_WIDTH + 17, top + VISIBLE_ROWS * ROW_HEIGHT + 1,
                LIST_COLOR);

        if (rows.isEmpty()) {
            graphics.textWithWordWrap(font, Constants.text("attribute.empty"), left + 6, top + 6, LIST_WIDTH - 12,
                    SUGGESTION_COLOR);
        }

        var hovered = rowAt(mouseX, mouseY);
        for (var i = 0; i < VISIBLE_ROWS && i + scrollbar.getCurrentScroll() < rows.size(); i++) {
            var row = rows.get(i + scrollbar.getCurrentScroll());
            var y = top + i * ROW_HEIGHT;
            if (row == hovered) {
                graphics.fill(left, y, left + LIST_WIDTH, y + ROW_HEIGHT, HOVER_COLOR);
            }
            graphics.text(font, fit(label(row)), left + 3, y + 2, color(row), false);
        }
    }

    private static String label(Row row) {
        return (row.isSuggestion() ? "+ " : "") + row.rule().describe().getString();
    }

    private static int color(Row row) {
        if (row.isSuggestion()) {
            return SUGGESTION_COLOR;
        }
        return row.rule().inverted() ? INVERTED_COLOR : REQUIRED_COLOR;
    }

    private String fit(String text) {
        var width = LIST_WIDTH - 6;
        return font.width(text) <= width ? text : font.plainSubstrByWidth(text, width - font.width("…")) + "…";
    }

    @Nullable
    private Row rowAt(double mouseX, double mouseY) {
        var x = mouseX - leftPos - LIST_X;
        var y = mouseY - topPos - LIST_Y;
        if (x < 0 || x >= LIST_WIDTH || y < 0 || y >= VISIBLE_ROWS * ROW_HEIGHT) {
            return null;
        }
        var index = (int) y / ROW_HEIGHT + scrollbar.getCurrentScroll();
        return index < rows.size() ? rows.get(index) : null;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int x, int y) {
        var row = rowAt(x, y);
        if (row != null) {
            drawTooltip(graphics, x, y, List.of(row.rule().describe(),
                    Constants.text(row.isSuggestion() ? "attribute.suggestion.hint" : "attribute.rule.hint")));
        } else {
            super.extractTooltip(graphics, x, y);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (pattern.isFocused() && (event.key() == InputConstants.KEY_RETURN
                || event.key() == InputConstants.KEY_NUMPADENTER)) {
            PatternAttribute.parse(pattern.getValue()).ifPresent(this::addPattern);
            return true;
        }
        return super.keyPressed(event);
    }

    private void addPattern(PatternAttribute attribute) {
        var rules = new ArrayList<>(menu.config.rules());
        if (rules.size() >= AttributeFilterConfig.MAX_RULES) {
            return;
        }
        if (rules.stream().noneMatch(rule -> rule.attribute().equals(attribute))) {
            rules.add(new AttributeRule(attribute, false));
            menu.setRules(rules);
        }
        pattern.setValue("");
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        var button = event.button();
        var row = rowAt(event.x(), event.y());
        if (row == null || button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT) {
            return super.mouseClicked(event, doubleClick);
        }

        var secondary = button == InputConstants.MOUSE_BUTTON_RIGHT;
        var rules = new ArrayList<>(menu.config.rules());
        if (row.isSuggestion()) {
            rules.add(secondary ? row.rule().invert() : row.rule());
        } else if (secondary) {
            rules.remove(row.ruleIndex());
        } else {
            rules.set(row.ruleIndex(), row.rule().invert());
        }
        menu.setRules(rules);
        getMinecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }
}
