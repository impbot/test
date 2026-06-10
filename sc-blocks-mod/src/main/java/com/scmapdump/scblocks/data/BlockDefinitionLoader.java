package com.scmapdump.scblocks.data;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Loads {@link BlockDefinition}s from the bundled {@code block_definitions.json}
 * resource (generated from the game data by {@code datagen/generate_block_data.py}).
 *
 * <p>Keeping parsing isolated here means the rest of the mod never touches the
 * on-disk format; if the data source changes, only this class changes.</p>
 */
public final class BlockDefinitionLoader {

    private static final String RESOURCE = "/assets/scblocks/block_definitions.json";

    private BlockDefinitionLoader() {
    }

    public static List<BlockDefinition> loadBundled() {
        try (InputStream in = BlockDefinitionLoader.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing bundled resource: " + RESOURCE);
            }
            return parse(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + RESOURCE, e);
        }
    }

    static List<BlockDefinition> parse(InputStreamReader reader) {
        JsonElement root = new JsonParser().parse(reader);
        JsonArray array = root.getAsJsonArray();
        List<BlockDefinition> result = new ArrayList<BlockDefinition>(array.size());
        for (JsonElement element : array) {
            result.add(fromJson(element.getAsJsonObject()));
        }
        return result;
    }

    private static BlockDefinition fromJson(JsonObject obj) {
        String name = obj.get("name").getAsString();
        int gameId = obj.get("game_id").getAsInt();
        BlockDefinition.Category category =
                BlockDefinition.Category.fromConfigType(optString(obj, "category"));
        String icon = optString(obj, "icon");

        boolean opaque = optBool(obj, "opaque", category == BlockDefinition.Category.BLOCK);
        boolean collide = optBool(obj, "collide", true);
        boolean rotatable = optBool(obj, "rotatable", false);
        boolean transparent = optBool(obj, "transparent", false);
        float[] bounds = optBounds(obj);

        String kind = optString(obj, "kind");
        int level = obj.has("level") && !obj.get("level").isJsonNull() ? obj.get("level").getAsInt() : 0;

        return new BlockDefinition(name, gameId, category, icon, opaque, collide,
                rotatable, transparent, bounds, kind, level);
    }

    private static String optString(JsonObject obj, String key) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        return obj.get(key).getAsString();
    }

    private static boolean optBool(JsonObject obj, String key, boolean fallback) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return fallback;
        }
        return obj.get(key).getAsBoolean();
    }

    private static float[] optBounds(JsonObject obj) {
        if (!obj.has("bounds") || obj.get("bounds").isJsonNull()) {
            return null;
        }
        JsonArray arr = obj.getAsJsonArray("bounds");
        if (arr.size() != 6) {
            return null;
        }
        float[] bounds = new float[6];
        for (int i = 0; i < 6; i++) {
            bounds[i] = arr.get(i).getAsFloat();
        }
        return bounds;
    }
}
