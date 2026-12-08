package com.example.nullmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class NullMenuScreen extends Screen {
    public NullMenuScreen() { super(Text.literal("Null Menu")); }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 35;
        addOption("The Totem of Null", "totem", x, y);
        addOption("The Null Fishing Rod", "rod", x, y + 28);
        addOption("The Null Sculk", "sculk", x, y + 56);
    }

    private void addOption(String label, String id, int x, int y) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            if (this.client != null && this.client.player != null) {
                this.client.player.networkHandler.sendChatCommand("unull give " + id);
            }
            this.close();
        }).dimensions(x, y, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFFFF);
    }
}
