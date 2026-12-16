package dev.mipack;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.ResourcePackManager;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Guarda la seleccion, genera el texturepack y lo activa. */
public final class PackWriter {
    private static final String NAME = "MiPack";

    private static Path config() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config/mipack.properties");
    }

    public static Properties load() {
        Properties p = new Properties();
        if (Files.exists(config())) {
            try (Reader r = Files.newBufferedReader(config())) {
                p.load(r);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return p;
    }

    public static void apply(Properties selection) throws IOException {
        MinecraftClient client = MinecraftClient.getInstance();
        Files.createDirectories(config().getParent());
        try (Writer w = Files.newBufferedWriter(config())) {
            selection.store(w, "MiPack Styles");
        }

        Path pack = client.getResourcePackDir().resolve(NAME);
        Files.createDirectories(pack);
        Files.writeString(pack.resolve("pack.mcmeta"),
                "{\"pack\":{\"pack_format\":46,\"description\":\"Mi texturepack\"}}");

        for (Category category : Category.ALL) {
            Style style = Style.byId(selection.getProperty(category.id(), "default"));
            for (String texture : category.textures()) {
                Path file = pack.resolve("assets/minecraft/textures/" + texture + ".png");
                if (style.id().equals("default")) {
                    Files.deleteIfExists(file);
                    continue;
                }
                Files.createDirectories(file.getParent());
                try (NativeImage img = Textures.vanilla(texture)) {
                    Textures.apply(img, style, texture.startsWith("block/"));
                    img.writeTo(file);
                }
            }
        }

        ResourcePackManager manager = client.getResourcePackManager();
        manager.scanPacks();
        String id = "file/" + NAME;
        if (manager.getEnabledIds().contains(id)) {
            client.reloadResources();
        } else {
            manager.enable(id);
            client.options.refreshResourcePacks(manager);
        }
        client.options.write();
    }
}
