package com.lucasmellof.ae2filters.client.widgets;

import java.util.List;
import java.util.function.Supplier;

import com.lucasmellof.ae2filters.Constants;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import appeng.client.gui.style.Blitter;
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
    public void extractContents(GuiGraphicsExtractor graphics) {
        super.extractContents(graphics);

        var texture = Constants.id("textures/gui/" + state.get().icon() + ".png");
        var y = getY() + (isHovered() ? 2 : 1);
        Blitter.texture(texture, 16, 16).dest(getX(), y, 16, 16).blit(graphics);
    }

    @Nullable
    @Override
    protected Identifier getIcon() {
        return null;
    }

    @Override
    public List<Component> getTooltipMessage() {
        return state.get().tooltip();
    }
}
