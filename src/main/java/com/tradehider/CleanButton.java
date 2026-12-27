package com.tradehider;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public class CleanButton extends AbstractButton {
    private final Runnable action;

    public CleanButton(int x, int y, String label, Runnable action) {
        super(x, y, 14, 14, Component.literal(label));
        this.action = action;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.run();
    }

    // Crystal "tink": higher when bringing back, lower when hiding
    @Override
    public void playDownSound(SoundManager sounds) {
        float pitch = getMessage().getString().equals("+") ? 1.6f : 1.1f;
        sounds.play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, pitch, 1.0f));
       sounds.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), pitch + 0.4f, 0.2f));
    }

    @Override
    protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float delta) {
        String s = getMessage().getString();
        int accent = s.equals("+") ? 0xFF5CD68A : 0xFFFF6B6B;
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        // border with clipped corners, then dark centre
        int border = isHoveredOrFocused() ? accent : 0xFF4A4A55;
        g.fill(x + 1, y, x + w - 1, y + h, border);
        g.fill(x, y + 1, x + w, y + h - 1, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, isHoveredOrFocused() ? 0xFF2C2C36 : 0xFF1C1C22);
        var font = Minecraft.getInstance().font;
        g.drawString(font, s, x + (w - font.width(s) + 1) / 2, y + 3, accent, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
