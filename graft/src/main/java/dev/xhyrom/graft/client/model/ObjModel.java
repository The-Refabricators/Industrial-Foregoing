package dev.xhyrom.graft.client.model;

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

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Minimal baked OBJ model for NeoForge's {@code neoforge:obj} loader. */
public class ObjModel implements UnbakedModel {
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
    public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {}

    @Override
    public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state) {
        TextureAtlasSprite sprite = sprites.apply(new Material(TextureAtlas.LOCATION_BLOCKS, this.texture));
        List<BakedQuad> quads = new ArrayList<>(this.faces.size());
        for (float[][] face : this.faces) {
            int[] vertexData = new int[32];
            for (int vertex = 0; vertex < 4; vertex++) {
                float[] data = face[Math.min(vertex, face.length - 1)];
                int base = vertex * 8;
                vertexData[base] = Float.floatToRawIntBits(data[0]);
                vertexData[base + 1] = Float.floatToRawIntBits(data[1]);
                vertexData[base + 2] = Float.floatToRawIntBits(data[2]);
                vertexData[base + 3] = -1;
                vertexData[base + 4] = Float.floatToRawIntBits(sprite.getU(data[3]));
                vertexData[base + 5] = Float.floatToRawIntBits(sprite.getV(1.0F - data[4]));
            }
            quads.add(new BakedQuad(vertexData, -1, computeDirection(face), sprite, false));
        }
        Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) culled.put(direction, List.of());
        return new SimpleBakedModel(quads, culled, false, false, false, sprite, ItemTransforms.NO_TRANSFORMS, ItemOverrides.EMPTY);
    }

    private static Direction computeDirection(float[][] face) {
        float ax = face[1][0] - face[0][0];
        float ay = face[1][1] - face[0][1];
        float az = face[1][2] - face[0][2];
        float bx = face[2][0] - face[0][0];
        float by = face[2][1] - face[0][1];
        float bz = face[2][2] - face[0][2];
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;
        if (nx == 0 && ny == 0 && nz == 0) return Direction.UP;
        float axAbs = Math.abs(nx);
        float ayAbs = Math.abs(ny);
        float azAbs = Math.abs(nz);
        if (ayAbs >= axAbs && ayAbs >= azAbs) return ny >= 0 ? Direction.UP : Direction.DOWN;
        if (axAbs >= azAbs) return nx >= 0 ? Direction.EAST : Direction.WEST;
        return nz >= 0 ? Direction.SOUTH : Direction.NORTH;
    }
}
