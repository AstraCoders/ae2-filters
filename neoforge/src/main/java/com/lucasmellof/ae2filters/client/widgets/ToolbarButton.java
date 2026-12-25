package com.lucasmellof.ae2filters.client.widgets;

import java.util.List;
import java.util.function.Supplier;

import com.lucasmellof.ae2filters.Constants;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import appeng.client.gui.Icon;
import appeng.client.gui.widgets.IconButton;

/**
 * A toolbar button that shows the current state of what it changes.
 */
public class ToolbarButton extends IconButton {

    public record State(String icon, List<Component> tooltip) {
    }

    private final Supplier<State> state;

    public ToolbarButton(Supplier<State> state, Runnable action) {
        super(button -> action.run());
        this.state = state;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        super.renderWidget(graphics, mouseX, mouseY, partial);

        var texture = Constants.id("textures/gui/" + state.get().icon() + ".png");
        var y = getY() + (isHovered() ? 2 : 1);
        graphics.blit(texture, getX(), y, 3, 0, 0, 16, 16, 16, 16);
    }

    @Nullable
    @Override
    protected Icon getIcon() {
        return null;
    }

    @Override
    public List<Component> getTooltipMessage() {
        return state.get().tooltip();
    }
}
