package dev.xhyrom.neoport.client.model;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Minimal Wavefront OBJ model support for NeoForge's {@code neoforge:obj} model loader type. */
public class ObjModel implements UnbakedModel {
    /** Each vertex is {x, y, z, u, v}; each face has 3 or 4 vertices. */
    private final ResourceLocation texture;
    private final List<float[][]> faces;

    public ObjModel(ResourceLocation texture, List<float[][]> faces) {
        this.texture = texture;
        this.faces = faces;
    }

    public static ObjModel fromQuads(ResourceLocation texture, List<float[][]> faces) {
        return new ObjModel(texture, faces);
    }

    @Override
    public Collection<ResourceLocation> getDependencies() {
        return List.of();
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
    }

    @Override
    public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state) {
        TextureAtlasSprite sprite = sprites.apply(new Material(TextureAtlas.LOCATION_BLOCKS, this.texture));
        List<BakedQuad> quads = new ArrayList<>();
        for (float[][] face : this.faces) {
            int[] data = new int[32];
            for (int i = 0; i < 4; i++) {
                float[] vertex = face[Math.min(i, face.length - 1)];
                int base = i * 8;
                data[base] = Float.floatToRawIntBits(vertex[0]);
                data[base + 1] = Float.floatToRawIntBits(vertex[1]);
                data[base + 2] = Float.floatToRawIntBits(vertex[2]);
                data[base + 3] = -1;
                data[base + 4] = Float.floatToRawIntBits(sprite.getU(vertex[3]));
                data[base + 5] = Float.floatToRawIntBits(sprite.getV(1.0f - vertex[4]));
            }
            Direction direction = computeDirection(face);
            quads.add(new BakedQuad(data, -1, direction, sprite, false));
        }
        Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            culled.put(direction, List.of());
        }
        return new SimpleBakedModel(quads, culled, false, false, false, sprite, ItemTransforms.NO_TRANSFORMS, ItemOverrides.EMPTY);
    }

    private static Direction computeDirection(float[][] face) {
        Vector3f a = new Vector3f(face[0][0], face[0][1], face[0][2]);
        Vector3f b = new Vector3f(face[1][0], face[1][1], face[1][2]);
        Vector3f c = new Vector3f(face[2][0], face[2][1], face[2][2]);
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
        if (normal.lengthSquared() == 0) return Direction.UP;
        float ax = Math.abs(normal.x());
        float ay = Math.abs(normal.y());
        float az = Math.abs(normal.z());
        if (ay >= ax && ay >= az) return normal.y() >= 0 ? Direction.UP : Direction.DOWN;
        if (ax >= az) return normal.x() >= 0 ? Direction.EAST : Direction.WEST;
        return normal.z() >= 0 ? Direction.SOUTH : Direction.NORTH;
    }
}
