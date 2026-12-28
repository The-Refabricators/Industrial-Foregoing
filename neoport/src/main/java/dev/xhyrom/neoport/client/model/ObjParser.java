package dev.xhyrom.neoport.client.model;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ObjParser {
    private static final Logger LOGGER = LoggerFactory.getLogger("neoport");

    private ObjParser() {}

    public static ObjModel parse(ResourceLocation modelId, ResourceLocation modelPath, ResourceLocation fallbackTexture) {
        List<Vector3f> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<int[][]> rawFaces = new ArrayList<>();
        String mtllib = null;
        String material = null;
        ResourceLocation texture = fallbackTexture;
        try {
            List<String> lines = readLines(modelPath);
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                switch (parts[0]) {
                    case "v" -> positions.add(new Vector3f(Float.parseFloat(parts[1]), Float.parseFloat(parts[2]), Float.parseFloat(parts[3])));
                    case "vt" -> uvs.add(new float[]{Float.parseFloat(parts[1]), parts.length > 2 ? Float.parseFloat(parts[2]) : 0f});
                    case "mtllib" -> mtllib = parts[1];
                    case "usemtl" -> material = parts[1];
                    case "f" -> {
                        int[][] face = new int[parts.length - 1][];
                        for (int i = 1; i < parts.length; i++) {
                            String[] indices = parts[i].split("/");
                            int vi = Integer.parseInt(indices[0]) - 1;
                            int ti = indices.length > 1 && !indices[1].isEmpty() ? Integer.parseInt(indices[1]) - 1 : -1;
                            face[i - 1] = new int[]{vi, ti};
                        }
                        rawFaces.add(face);
                    }
                    default -> {}
                }
            }
            if (mtllib != null) {
                int slash = modelPath.getPath().lastIndexOf('/');
                String dir = slash >= 0 ? modelPath.getPath().substring(0, slash + 1) : "";
                ResourceLocation mtlId = ResourceLocation.fromNamespaceAndPath(modelPath.getNamespace(), dir + mtllib);
                for (String raw : readLines(mtlId)) {
                    String line = raw.trim();
                    if (line.startsWith("map_Kd ")) {
                        String tex = line.substring("map_Kd ".length()).trim();
                        texture = tex.contains(":") ? ResourceLocation.parse(tex) : ResourceLocation.fromNamespaceAndPath(modelPath.getNamespace(), tex);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to parse OBJ model {} ({})", modelId, modelPath, e);
        }

        List<float[][]> outFaces = new ArrayList<>();
        for (int[][] face : rawFaces) {
            for (int i = 1; i + 1 < face.length; i++) {
                int[][] tri = new int[][]{face[0], face[i], face[i + 1]};
                float[][] out = new float[3][];
                boolean ok = true;
                for (int j = 0; j < 3; j++) {
                    int vi = tri[j][0];
                    int ti = tri[j][1];
                    if (vi < 0 || vi >= positions.size()) { ok = false; break; }
                    Vector3f p = positions.get(vi);
                    float u = ti >= 0 && ti < uvs.size() ? uvs.get(ti)[0] : 0f;
                    float v = ti >= 0 && ti < uvs.size() ? uvs.get(ti)[1] : 0f;
                    out[j] = new float[]{p.x() * 16f, p.y() * 16f, p.z() * 16f, u, v};
                }
                if (ok) outFaces.add(out);
            }
        }
        return new ObjModel(texture, outFaces);
    }

    private static List<String> readLines(ResourceLocation path) throws Exception {
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(path);
        if (resource.isEmpty()) throw new java.io.FileNotFoundException(path.toString());
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) lines.add(line);
        }
        return lines;
    }
}
