package dev.minephone.settings;

import com.mojang.blaze3d.platform.NativeImage;
import dev.minephone.MinePhone;
import dev.minephone.client.Store;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Four colors plus any PNG you drop in config/minephone/wallpapers. */
public final class Wallpapers {
    private static final int[] COLORS = {0xFF27496D, 0xFF4B2E63, 0xFF1F5C4A, 0xFF7A3B2E};
    private static final Identifier ID = Identifier.fromNamespaceAndPath(MinePhone.ID, "custom_wallpaper");
    private static String loaded = "";
    private static int imageW, imageH;

    private static Path folder() { return Store.dir().resolve("wallpapers"); }

    private static List<String> choices() {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < COLORS.length; i++) list.add("color:" + i);
        try {
            Files.createDirectories(folder());
            try (Stream<Path> files = Files.list(folder())) {
                files.map(p -> p.getFileName().toString()).filter(n -> n.toLowerCase().endsWith(".png"))
                        .sorted().forEach(list::add);
            }
        } catch (IOException e) {
            System.err.println("[MinePhone] wallpaper folder: " + e.getMessage());
        }
        return list;
    }

    public static void next() {
        List<String> list = choices();
        String current = PhoneSettings.data().wallpaper;
        PhoneSettings.data().wallpaper = list.get((list.indexOf(current) + 1) % list.size());
        PhoneSettings.save();
    }

    public static int color() {
        String w = PhoneSettings.data().wallpaper;
        for (int i = 0; i < COLORS.length; i++) if (w.equals("color:" + i)) return COLORS[i];
        return COLORS[0];
    }

    public static void draw(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        String name = PhoneSettings.data().wallpaper;
        if (name.startsWith("color:")) return;
        if (!name.equals(loaded)) {
            loaded = name;
            imageW = 0;
            try (InputStream in = Files.newInputStream(folder().resolve(name))) {
                NativeImage image = NativeImage.read(in);
                imageW = image.getWidth();
                imageH = image.getHeight();
                Minecraft.getInstance().getTextureManager().register(ID, new DynamicTexture(() -> "minephone wallpaper", image));
            } catch (IOException e) {
                System.err.println("[MinePhone] wallpaper " + name + ": " + e.getMessage());
            }
        }
        if (imageW > 0) g.blit(RenderPipelines.GUI_TEXTURED, ID, x, y, 0f, 0f, w, h, imageW, imageH, imageW, imageH);
    }
}
