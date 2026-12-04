package com.betterorigins;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Coloured backgrounds of origins in the choose-origin and view-origin screens.
 * For an origin "namespace:path" it looks for:
 *   better_origins:textures/gui/origin_style/namespace/path_slot.png   (26x104: normal, selected, hovered, selected+hovered)
 *   better_origins:textures/gui/origin_style/namespace/path_plate.png  (150x26: strip behind the origin name)
 *   better_origins:textures/gui/origin_style/namespace/path_window.png (176x182: background of the origin window)
 *   better_origins:textures/gui/origin_style/namespace/path_border.png (176x182: frame of the origin window)
 *   better_origins:textures/gui/origin_style/namespace/path_text.json   (text colours in the window, for light
 *       backgrounds: {"text": "#RRGGBB", "title": "#RRGGBB", "shadow": false})
 * If a texture doesn't exist (for example an addon origin) the normal Origins look is used.
 * Resource packs can add or replace these textures.
 */
@OnlyIn(Dist.CLIENT)
public final class OriginStyles {
    public static final int SLOT_SIZE = 26, SLOT_TEXTURE_HEIGHT = 104, PLATE_WIDTH = 150, PLATE_HEIGHT = 26;
    private static final Map<ResourceLocation, Optional<ResourceLocation>> CACHE = new HashMap<>();
    private static final Map<ResourceLocation, TextColors> TEXT_CACHE = new HashMap<>();

    /** Colours of the description (text), of the ability names (title) and whether the text has a shadow. */
    public record TextColors(int text, int title, boolean shadow) {
        public static final TextColors DEFAULT = new TextColors(0xCCCCCC, 0xFFFFFF, true);
    }

    private OriginStyles() {
    }

    public static Optional<ResourceLocation> slot(ResourceLocation origin) {
        return find(origin, "_slot");
    }

    public static Optional<ResourceLocation> plate(ResourceLocation origin) {
        return find(origin, "_plate");
    }

    public static Optional<ResourceLocation> window(ResourceLocation origin) {
        return find(origin, "_window");
    }

    public static Optional<ResourceLocation> border(ResourceLocation origin) {
        return find(origin, "_border");
    }

    public static TextColors textColors(ResourceLocation origin) {
        if (origin == null) return TextColors.DEFAULT;
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(BetterOriginsIds.CONTENT_NS,
                "textures/gui/origin_style/" + origin.getNamespace() + "/" + origin.getPath() + "_text.json");
        return TEXT_CACHE.computeIfAbsent(file, f -> Minecraft.getInstance().getResourceManager().getResource(f).map(resource -> {
            try (Reader reader = resource.openAsReader()) {
                JsonObject json = GsonHelper.parse(reader);
                return new TextColors(color(json, "text", TextColors.DEFAULT.text()), color(json, "title", TextColors.DEFAULT.title()),
                        GsonHelper.getAsBoolean(json, "shadow", true));
            } catch (Exception e) {
                return TextColors.DEFAULT;
            }
        }).orElse(TextColors.DEFAULT));
    }

    private static int color(JsonObject json, String key, int fallback) {
        String value = GsonHelper.getAsString(json, key, null);
        if (value == null) return fallback;
        try {
            return Integer.parseInt(value.startsWith("#") ? value.substring(1) : value, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Forget cached lookups (called when the screen opens, so resource pack changes are picked up). */
    public static void clearCache() {
        CACHE.clear();
        TEXT_CACHE.clear();
    }

    private static Optional<ResourceLocation> find(ResourceLocation origin, String suffix) {
        if (origin == null) return Optional.empty();
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(BetterOriginsIds.CONTENT_NS,
                "textures/gui/origin_style/" + origin.getNamespace() + "/" + origin.getPath() + suffix + ".png");
        return CACHE.computeIfAbsent(texture, t ->
                Minecraft.getInstance().getResourceManager().getResource(t).isPresent() ? Optional.of(t) : Optional.empty());
    }
}
