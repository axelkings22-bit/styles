package dev.mipack;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.util.Properties;

public class StylesScreen extends Screen {
    private final Properties selection = PackWriter.load();
    private int category = 0;
    private String error = "";

    public StylesScreen() {
        super(Text.literal("MiPack Styles"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 160;
        Category current = Category.ALL.get(category);

        for (int i = 0; i < Category.ALL.size(); i++) {
            int index = i;
            String name = Category.ALL.get(i).name();
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(i == category ? "> " + name : name),
                    b -> { category = index; clearAndInit(); })
                    .dimensions(left + (i % 5) * 64, 22 + (i / 5) * 22, 62, 20).build());
        }

        String chosen = selection.getProperty(current.id(), "default");
        for (int i = 0; i < Style.ALL.size(); i++) {
            Style style = Style.ALL.get(i);
            loadPreview(i, current, style);
            String label = style.id().equals(chosen) ? "[" + style.name() + "]" : style.name();
            addDrawableChild(ButtonWidget.builder(Text.literal("    " + label),
                    b -> { selection.setProperty(current.id(), style.id()); clearAndInit(); })
                    .dimensions(left + (i % 4) * 80, 72 + (i / 4) * 30, 78, 26).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Aplicar"), b -> applyPack())
                .dimensions(width / 2 - 102, height - 26, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), b -> close())
                .dimensions(width / 2 + 2, height - 26, 100, 20).build());
    }

    private static Identifier previewId(int i) {
        return Identifier.of("mipack", "preview/" + i);
    }

    private void loadPreview(int i, Category current, Style style) {
        String texture = current.textures().get(0);
        try {
            NativeImage img = Textures.vanilla(texture);
            Textures.apply(img, style, texture.startsWith("block/"));
            client.getTextureManager().registerTexture(previewId(i), new NativeImageBackedTexture(img));
        } catch (IOException e) {
            error = e.getMessage();
        }
    }

    private void applyPack() {
        try {
            PackWriter.apply(selection);
            close();
        } catch (IOException e) {
            error = "Error: " + e.getMessage();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFF);
        int left = width / 2 - 160;
        for (int i = 0; i < Style.ALL.size(); i++) {
            context.drawTexture(RenderLayer::getGuiTextured, previewId(i),
                    left + (i % 4) * 80 + 3, 77 + (i / 4) * 30, 0, 0, 16, 16, 16, 16);
        }
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(error),
                width / 2, height - 38, 0xFF5555);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
