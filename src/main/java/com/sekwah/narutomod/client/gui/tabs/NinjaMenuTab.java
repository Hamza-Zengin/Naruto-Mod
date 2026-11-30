package com.sekwah.narutomod.client.gui.tabs;

import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.capabilities.INinjaData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Contract for modular tabs rendered inside {@link com.sekwah.narutomod.client.gui.NinjaMenuScreen}.
 */
public interface NinjaMenuTab {

    interface TabContext {
        Font font();

        int width();

        int height();

        int centerX();

        int boxY();

        int boxWidth();

        int boxHeight();

        @Nullable
        INinjaData ninjaData();

        List<Ability> unlockedAbilities();

        <T extends AbstractWidget> T addWidget(T widget);

        void reinit();

        void closeScreen();
    }

    Component getTitle();

    default void onSelected() {
    }

    void init(TabContext context);

    void render(GuiGraphicsExtractor graphics, TabContext context, int mouseX, int mouseY);

    default void renderPostWidgets(GuiGraphicsExtractor graphics, TabContext context, int mouseX, int mouseY) {
    }

    default boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return false;
    }
}
