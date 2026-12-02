package com.github.steven23334.steven_mod_api.client;

import com.github.steven23334.steven_mod_api.ModItems;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.net.URI;

/**
 * 未安装车万女仆时显示的提示界面：说明依赖、给出 Modrinth 链接和退出按钮。
 */
public final class MissingTlmScreen extends Screen {
    private static final URI MODRINTH_URI = URI.create("https://modrinth.com/mod/touhou-little-maid");

    public MissingTlmScreen() {
        super(Component.translatable("gui.steven_mod_api.missing_tlm.title"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.steven_mod_api.missing_tlm.open_modrinth"),
                        button -> Util.getPlatform().openUri(MODRINTH_URI))
                .bounds(centerX - 105, this.height / 2 + 50, 100, 20).build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.steven_mod_api.missing_tlm.exit"),
                        button -> this.onClose())
                .bounds(centerX + 5, this.height / 2 + 50, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        graphics.renderItem(new ItemStack(ModItems.ANIMATION_WAND.get()), centerX - 8, centerY - 92);
        graphics.drawCenteredString(this.font, this.title, centerX, centerY - 66, 0xFFFFFFFF);

        Component line1 = Component.translatable("gui.steven_mod_api.missing_tlm.line1");
        Component line2 = Component.translatable("gui.steven_mod_api.missing_tlm.line2");
        int y = centerY - 40;
        for (var line : this.font.split(line1, this.width - 40)) {
            graphics.drawCenteredString(this.font, line, centerX, y, 0xFFCCCCCC);
            y += 12;
        }
        y += 4;
        for (var line : this.font.split(line2, this.width - 40)) {
            graphics.drawCenteredString(this.font, line, centerX, y, 0xFFCCCCCC);
            y += 12;
        }
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.steven_mod_api.missing_tlm.version"),
                centerX, y + 4, 0xFF888888);
        graphics.drawCenteredString(this.font,
                Component.literal(MODRINTH_URI.toString()), centerX, y + 18, 0xFF6FA8DC);

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
