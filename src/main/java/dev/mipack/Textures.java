package dev.mipack;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;

public final class Textures {
    /** Lee la textura original del juego (ignora otros texturepacks). */
    public static NativeImage vanilla(String path) throws IOException {
        Identifier id = Identifier.ofVanilla("textures/" + path + ".png");
        InputSupplier<InputStream> in = MinecraftClient.getInstance()
                .getDefaultResourcePack().open(ResourceType.CLIENT_RESOURCES, id);
        if (in == null) throw new IOException("No existe la textura " + id);
        try (InputStream stream = in.get()) {
            return NativeImage.read(stream);
        }
    }

    /** Recolorea conservando las sombras y la transparencia. */
    public static void apply(NativeImage img, Style style, boolean isBlock) {
        if (style.id().equals("default")) return;
        int w = img.getWidth(), h = img.getHeight();

        int min = 255, max = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = img.getColorArgb(x, y);
                if ((c >>> 24) == 0) continue;
                int l = light(c);
                min = Math.min(min, l);
                max = Math.max(max, l);
            }
        }

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = img.getColorArgb(x, y);
                if ((c >>> 24) == 0) continue;
                float t = max > min ? (light(c) - min) / (float) (max - min) : 0.5f;
                int rgb = shade(style.rgb(), t);
                if (style.border() && isBlock && (x == 0 || y == 0 || x == w - 1 || y == h - 1)) {
                    rgb = shade(style.rgb(), 0.9f);
                }
                img.setColorArgb(x, y, (c & 0xFF000000) | rgb);
            }
        }
    }

    private static int light(int c) {
        return (((c >> 16) & 255) * 30 + ((c >> 8) & 255) * 59 + (c & 255) * 11) / 100;
    }

    /** t = 0 sombra, 0.6 color puro, 1 casi blanco. */
    private static int shade(int rgb, float t) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int base = (rgb >> shift) & 255;
            float v = t < 0.6f
                    ? base * (0.3f + 0.7f * t / 0.6f)
                    : base + (255 - base) * ((t - 0.6f) / 0.4f) * 0.75f;
            out |= Math.min(255, Math.round(v)) << shift;
        }
        return out;
    }
}
