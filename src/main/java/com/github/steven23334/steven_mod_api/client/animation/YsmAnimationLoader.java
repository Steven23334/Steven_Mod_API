package com.github.steven23334.steven_mod_api.client.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.neoforged.fml.loading.FMLPaths;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 从 YSM 模型资源中读取轮盘动画列表。
 *
 * <p>查找顺序：</p>
 * <ol>
 *     <li>YSM 模组 jar / 资源包里的 {@code assets/yes_steve_model/builtin/<model>/ysm.json}</li>
 *     <li>游戏目录下的 {@code ysm/custom}、{@code ysm/auth}、{@code ysm/cache/remote}</li>
 *     <li>旧版 {@code config/yes_steve_model/custom}</li>
 * </ol>
 */
final class YsmAnimationLoader {
    private static final String MANIFEST = "ysm.json";
    private static final String DEFAULT_EXTRA_ANIMATION = "animations/extra.animation.json";

    private YsmAnimationLoader() {
    }

    static List<AnimationEntry> load(String rawModelId) {
        return load(rawModelId, "");
    }

    static List<AnimationEntry> load(String rawModelId, String displayName) {
        String modelId = cleanModelId(rawModelId);
        if (modelId.isEmpty() && (displayName == null || displayName.isBlank())) {
            return fallbackEntries();
        }

        LinkedHashMap<String, String> names = new LinkedHashMap<>();
        Set<String> ignored = new LinkedHashSet<>();

        String resourceBase = null;
        JsonObject manifest = null;
        if (!modelId.isEmpty()) {
            for (ResourceLocation location : manifestCandidates(modelId)) {
                manifest = readResourceJson(location);
                if (manifest != null) {
                    String path = location.getPath();
                    if (path.endsWith("/" + MANIFEST)) {
                        resourceBase = path.substring(0, path.length() - MANIFEST.length() - 1);
                    }
                    break;
                }
            }
        }

        // 有些 YSM 版本给的 modelId 不是目录名，而是显示名/内部 ID；此时用模型显示名反查内置清单。
        if (manifest == null) {
            ManifestMatch match = findManifestByDisplayName(displayName);
            if (match != null) {
                manifest = match.manifest();
                resourceBase = match.resourceBase();
            }
        }

        Path root = null;
        if (manifest == null && !modelId.isEmpty()) {
            for (Path candidate : filesystemRoots(modelId)) {
                JsonObject json = readPathJson(candidate.resolve(MANIFEST));
                if (json != null) {
                    manifest = json;
                    root = candidate;
                    break;
                }
            }
        }

        if (manifest != null) {
            collectManifestAnimations(manifest, names, ignored);
            String relative = extraAnimationPath(manifest);
            JsonObject extra = readRelativeJson(relative, root, resourceBase);
            if (extra != null) {
                collectAnimationKeys(extra, names, ignored);
            }
        } else {
            JsonObject extra = readResourceJson(
                    ResourceLocation.tryBuild("yes_steve_model", "builtin/" + modelId + "/" + DEFAULT_EXTRA_ANIMATION));
            if (extra == null) {
                for (Path candidate : filesystemRoots(modelId)) {
                    extra = readPathJson(candidate.resolve(DEFAULT_EXTRA_ANIMATION));
                    if (extra != null) {
                        break;
                    }
                }
            }
            if (extra != null) {
                collectAnimationKeys(extra, names, ignored);
            }
        }

        if (names.isEmpty()) {
            return fallbackEntries();
        }
        return toEntries(names);
    }

    private static List<ResourceLocation> manifestCandidates(String modelId) {
        List<ResourceLocation> candidates = new ArrayList<>();
        addCandidate(candidates, "yes_steve_model", "builtin/" + modelId + "/" + MANIFEST);
        addCandidate(candidates, "yes_steve_model", modelId + "/" + MANIFEST);

        int colon = modelId.indexOf(':');
        if (colon > 0 && colon < modelId.length() - 1) {
            String namespace = modelId.substring(0, colon);
            String path = modelId.substring(colon + 1);
            addCandidate(candidates, namespace, path + "/" + MANIFEST);
        }
        return candidates;
    }

    private static void addCandidate(List<ResourceLocation> candidates, String namespace, String path) {
        ResourceLocation location = ResourceLocation.tryBuild(namespace, path);
        if (location != null && !candidates.contains(location)) {
            candidates.add(location);
        }
    }

    private static List<Path> filesystemRoots(String modelId) {
        List<Path> roots = new ArrayList<>();
        if (modelId.contains("..")) {
            return roots;
        }
        Path gameDirectory = FMLPaths.GAMEDIR.get();
        for (String base : List.of("ysm/custom", "ysm/auth", "ysm/cache/remote",
                "config/yes_steve_model/custom", "config/yes_steve_model")) {
            roots.add(gameDirectory.resolve(base).resolve(modelId));
        }
        roots.add(gameDirectory.resolve("ysm").resolve(modelId));
        return roots;
    }

    private static void collectManifestAnimations(JsonObject manifest, Map<String, String> names,
                                                  Set<String> ignored) {
        // 兼容新旧两种清单结构：旧版把 extra_animation 放在根节点，新版放在 properties 下。
        collectExtraAnimationMap(object(manifest, "extra_animation"), names, ignored);
        JsonObject properties = object(manifest, "properties");
        if (properties == null) {
            return;
        }
        collectExtraAnimationMap(object(properties, "extra_animation"), names, ignored);

        JsonArray classify = array(properties, "extra_animation_classify");
        if (classify != null) {
            for (JsonElement element : classify) {
                if (element != null && element.isJsonObject()) {
                    collectExtraAnimationMap(object(element.getAsJsonObject(), "extra_animation"), names, ignored);
                }
            }
        }
    }

    private static void collectExtraAnimationMap(JsonObject map, Map<String, String> names, Set<String> ignored) {
        if (map == null) {
            return;
        }
        for (Map.Entry<String, JsonElement> entry : map.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.isBlank() || key.startsWith("#")) {
                continue;
            }
            JsonElement valueElement = entry.getValue();
            String value = valueElement != null && valueElement.isJsonPrimitive()
                    ? valueElement.getAsString() : "";
            if (value.startsWith("#")) {
                // 子轮盘 / 配置按钮，不是直接播放的动画。
                ignored.add(key);
                continue;
            }
            names.putIfAbsent(key, value);
        }
    }

    private static String extraAnimationPath(JsonObject manifest) {
        JsonObject files = object(manifest, "files");
        JsonObject player = object(files, "player");
        JsonObject animation = object(player, "animation");
        if (animation == null) {
            return null;
        }
        JsonElement extra = animation.get("extra");
        return extra != null && extra.isJsonPrimitive() ? extra.getAsString() : null;
    }

    private static void collectAnimationKeys(JsonObject animationFile, Map<String, String> names,
                                             Set<String> ignored) {
        JsonObject animations = object(animationFile, "animations");
        if (animations == null) {
            return;
        }
        for (String key : animations.keySet()) {
            if (key == null || key.isBlank() || key.startsWith("#") || ignored.contains(key)) {
                continue;
            }
            names.putIfAbsent(key, "");
        }
    }

    private static JsonObject readRelativeJson(String relative, Path root, String resourceBase) {
        String path = relative == null || relative.isBlank() ? DEFAULT_EXTRA_ANIMATION : relative;
        path = path.replace('\\', '/');
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        if (resourceBase != null) {
            ResourceLocation location = ResourceLocation.tryBuild("yes_steve_model", resourceBase + "/" + path);
            if (location != null) {
                JsonObject json = readResourceJson(location);
                if (json != null) {
                    return json;
                }
            }
        }
        if (root != null && !path.contains("..")) {
            return readPathJson(root.resolve(path));
        }
        return null;
    }

    private static ManifestMatch findManifestByDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getResourceManager() == null) {
            return null;
        }
        Map<ResourceLocation, Resource> resources = minecraft.getResourceManager().listResources(
                "builtin", location -> location.getPath().endsWith("/" + MANIFEST));
        ManifestMatch contains = null;
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            JsonObject manifest = readResourceJson(entry.getKey());
            if (manifest == null) {
                continue;
            }
            JsonObject metadata = object(manifest, "metadata");
            if (metadata == null) {
                continue;
            }
            JsonElement nameElement = metadata.get("name");
            if (nameElement == null || !nameElement.isJsonPrimitive()) {
                continue;
            }
            String name = nameElement.getAsString();
            String base = resourceBase(entry.getKey());
            if (name.equals(displayName)) {
                return new ManifestMatch(manifest, base);
            }
            if (contains == null && (name.contains(displayName) || displayName.contains(name))) {
                contains = new ManifestMatch(manifest, base);
            }
        }
        return contains;
    }

    private static String resourceBase(ResourceLocation location) {
        String path = location.getPath();
        return path.endsWith("/" + MANIFEST)
                ? path.substring(0, path.length() - MANIFEST.length() - 1) : path;
    }

    private record ManifestMatch(JsonObject manifest, String resourceBase) {
    }

    private static JsonObject readResourceJson(ResourceLocation location) {
        if (location == null) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getResourceManager() == null) {
            return null;
        }
        Optional<Resource> resource = minecraft.getResourceManager().getResource(location);
        if (resource.isEmpty()) {
            return null;
        }
        try (InputStream stream = resource.get().open();
             InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static JsonObject readPathJson(Path path) {
        if (path == null || !Files.isRegularFile(path)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static JsonObject object(JsonObject parent, String key) {
        if (parent == null || key == null || !parent.has(key)) {
            return null;
        }
        JsonElement element = parent.get(key);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
    }

    private static JsonArray array(JsonObject parent, String key) {
        if (parent == null || key == null || !parent.has(key)) {
            return null;
        }
        JsonElement element = parent.get(key);
        return element != null && element.isJsonArray() ? element.getAsJsonArray() : null;
    }

    private static String cleanModelId(String modelId) {
        if (modelId == null) {
            return "";
        }
        String result = modelId.trim().replace('\\', '/');
        while (result.startsWith("/")) {
            result = result.substring(1);
        }
        if (result.startsWith("builtin/")) {
            result = result.substring("builtin/".length());
        }
        if (result.startsWith("custom/")) {
            result = result.substring("custom/".length());
        }
        if (result.startsWith("auth/")) {
            result = result.substring("auth/".length());
        }
        if (result.endsWith(".ysm")) {
            result = result.substring(0, result.length() - ".ysm".length());
        }
        int colon = result.indexOf(':');
        if (colon > 0 && result.startsWith("yes_steve_model:")) {
            result = result.substring("yes_steve_model:".length());
            if (result.startsWith("builtin/")) {
                result = result.substring("builtin/".length());
            }
        }
        return result;
    }

    private static List<AnimationEntry> fallbackEntries() {
        LinkedHashMap<String, String> names = new LinkedHashMap<>();
        for (int i = 0; i < 8; i++) {
            names.put("extra" + i, "");
        }
        return toEntries(names);
    }

    private static List<AnimationEntry> toEntries(Map<String, String> names) {
        List<AnimationEntry> entries = new ArrayList<>(names.size());
        names.forEach((id, display) -> {
            Component name = display == null || display.isBlank()
                    ? Component.literal(id) : Component.translatable(display);
            entries.add(new AnimationEntry(id, name, true, 0.0F));
        });
        entries.sort(Comparator.comparing(AnimationEntry::id));
        return entries;
    }
}
