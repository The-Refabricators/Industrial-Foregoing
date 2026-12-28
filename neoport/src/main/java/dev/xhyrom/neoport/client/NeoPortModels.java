package dev.xhyrom.neoport.client;

import dev.xhyrom.neoport.client.model.FluidContainerModel;
import dev.xhyrom.neoport.client.model.ObjModel;
import dev.xhyrom.neoport.client.model.ObjParser;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** Fabric model loading hooks replacing the NeoForge model loader types used by Industrial Foregoing. */
public final class NeoPortModels {
    private static final Logger LOGGER = LoggerFactory.getLogger("neoport");
    private static final String FLUID_CONTAINER_LOADER = "neoforge:fluid_container";
    private static final String OBJ_LOADER = "neoforge:obj";

    private NeoPortModels() {}

    public static void register() {
        ModelLoadingPlugin.register(context -> context.resolveModel().register(resolveContext -> {
            ResourceLocation id = resolveContext.id();
            JsonObject json = readModelJson(id);
            if (json == null) return null;
            JsonElement loader = json.get("loader");
            if (loader == null || !loader.isJsonPrimitive()) return null;
            if (OBJ_LOADER.equals(loader.getAsString())) {
                return resolveObj(id, json);
            }
            if (!FLUID_CONTAINER_LOADER.equals(loader.getAsString())) {
                return null;
            }
            ResourceLocation parent = json.has("parent")
                    ? ResourceLocation.parse(json.get("parent").getAsString())
                    : ResourceLocation.withDefaultNamespace("item/generated");
            Fluid fluid = Fluids.EMPTY;
            if (json.has("fluid")) {
                ResourceLocation fluidId = ResourceLocation.parse(json.get("fluid").getAsString());
                Fluid found = BuiltInRegistries.FLUID.get(fluidId);
                if (found == null) {
                    LOGGER.warn("Fluid container model {} references unknown fluid {}", id, fluidId);
                } else {
                    fluid = found;
                }
            }
            return new FluidContainerModel(parent, fluid);
        }));
    }

    private static UnbakedModel resolveObj(ResourceLocation modelId, JsonObject json) {
        if (!json.has("model")) return null;
        ResourceLocation modelPath = ResourceLocation.parse(json.get("model").getAsString());
        ResourceLocation fallbackTexture = ResourceLocation.withDefaultNamespace("block/oak_planks");
        if (json.has("textures") && json.get("textures").isJsonObject()) {
            for (JsonElement value : json.getAsJsonObject("textures").entrySet().stream().map(java.util.Map.Entry::getValue).toList()) {
                if (value.isJsonPrimitive()) {
                    String tex = value.getAsString();
                    fallbackTexture = tex.contains(":") ? ResourceLocation.parse(tex) : ResourceLocation.fromNamespaceAndPath(modelId.getNamespace(), tex);
                    break;
                }
            }
        }
        return ObjParser.parse(modelId, modelPath, fallbackTexture);
    }

    private static JsonObject readModelJson(ResourceLocation id) {
        ResourceLocation path = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "models/" + id.getPath() + ".json");
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(path);
        if (resource.isEmpty()) return null;
        try (InputStreamReader reader = new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            return element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (Exception e) {
            LOGGER.warn("Failed to read model json {}", path, e);
            return null;
        }
    }
}
