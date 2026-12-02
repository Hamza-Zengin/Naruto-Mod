package com.sekwah.narutomod.client.model.jutsu;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Matrix4f;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight Wavefront OBJ mesh loader and renderer for high-detail 3D jutsu geometry.
 * Parses {@code v}, {@code vt}, {@code vn}, and {@code f} directives (triangles and polygons
 * via fan triangulation) and emits quad-compatible vertices to Minecraft's {@link VertexConsumer}.
 */
public final class JutsuObjMesh {

    public static final JutsuObjMesh EMPTY = new JutsuObjMesh(
            0,
            new float[0], new float[0], new float[0],
            new float[0], new float[0],
            new float[0], new float[0], new float[0]
    );

    private static final ConcurrentHashMap<Identifier, JutsuObjMesh> CACHE = new ConcurrentHashMap<>();

    private final int triangleCount;
    private final float[] px;
    private final float[] py;
    private final float[] pz;
    private final float[] tu;
    private final float[] tv;
    private final float[] nx;
    private final float[] ny;
    private final float[] nz;

    private JutsuObjMesh(
            int triangleCount,
            float[] px, float[] py, float[] pz,
            float[] tu, float[] tv,
            float[] nx, float[] ny, float[] nz
    ) {
        this.triangleCount = triangleCount;
        this.px = px;
        this.py = py;
        this.pz = pz;
        this.tu = tu;
        this.tv = tv;
        this.nx = nx;
        this.ny = ny;
        this.nz = nz;
    }

    public static JutsuObjMesh getOrLoad(Identifier location) {
        if (location == null) {
            return EMPTY;
        }
        return CACHE.computeIfAbsent(location, JutsuObjMesh::loadFromResourceManager);
    }

    private static JutsuObjMesh loadFromResourceManager(Identifier location) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getResourceManager() == null) {
                return EMPTY;
            }
            Optional<Resource> resource = mc.getResourceManager().getResource(location);
            if (resource.isEmpty()) {
                return EMPTY;
            }
            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = resource.get().openAsReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }
            return parse(lines);
        } catch (IOException | RuntimeException e) {
            return EMPTY;
        }
    }

    public static JutsuObjMesh parse(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return EMPTY;
        }

        List<float[]> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();

        List<Float> outPx = new ArrayList<>();
        List<Float> outPy = new ArrayList<>();
        List<Float> outPz = new ArrayList<>();
        List<Float> outTu = new ArrayList<>();
        List<Float> outTv = new ArrayList<>();
        List<Float> outNx = new ArrayList<>();
        List<Float> outNy = new ArrayList<>();
        List<Float> outNz = new ArrayList<>();

        for (String rawLine : lines) {
            if (rawLine == null) {
                continue;
            }
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length == 0) {
                continue;
            }
            String cmd = parts[0];
            if ("v".equals(cmd) && parts.length >= 4) {
                positions.add(new float[]{
                        parseFloatSafe(parts[1]),
                        parseFloatSafe(parts[2]),
                        parseFloatSafe(parts[3])
                });
            } else if ("vt".equals(cmd) && parts.length >= 3) {
                uvs.add(new float[]{
                        parseFloatSafe(parts[1]),
                        1.0F - parseFloatSafe(parts[2])
                });
            } else if ("vn".equals(cmd) && parts.length >= 4) {
                normals.add(new float[]{
                        parseFloatSafe(parts[1]),
                        parseFloatSafe(parts[2]),
                        parseFloatSafe(parts[3])
                });
            } else if ("f".equals(cmd) && parts.length >= 4) {
                int vertCount = parts.length - 1;
                int[] vIdx = new int[vertCount];
                int[] vtIdx = new int[vertCount];
                int[] vnIdx = new int[vertCount];
                boolean validFace = true;

                for (int i = 0; i < vertCount; i++) {
                    String[] comps = parts[i + 1].split("/", -1);
                    int vi = resolveIndex(parseIntSafe(comps[0]), positions.size());
                    if (vi < 0 || vi >= positions.size()) {
                        validFace = false;
                        break;
                    }
                    int vti = (comps.length > 1 && !comps[1].isEmpty())
                            ? resolveIndex(parseIntSafe(comps[1]), uvs.size())
                            : -1;
                    int vni = (comps.length > 2 && !comps[2].isEmpty())
                            ? resolveIndex(parseIntSafe(comps[2]), normals.size())
                            : -1;
                    vIdx[i] = vi;
                    vtIdx[i] = (vti >= 0 && vti < uvs.size()) ? vti : -1;
                    vnIdx[i] = (vni >= 0 && vni < normals.size()) ? vni : -1;
                }

                if (!validFace) {
                    continue;
                }

                // Fan triangulation for triangles, quads, and n-gons
                for (int i = 1; i < vertCount - 1; i++) {
                    int[] triV = {vIdx[0], vIdx[i], vIdx[i + 1]};
                    int[] triVt = {vtIdx[0], vtIdx[i], vtIdx[i + 1]};
                    int[] triVn = {vnIdx[0], vnIdx[i], vnIdx[i + 1]};

                    float[] flatNormal = null;
                    if (triVn[0] < 0 || triVn[1] < 0 || triVn[2] < 0) {
                        flatNormal = computeFlatNormal(
                                positions.get(triV[0]),
                                positions.get(triV[1]),
                                positions.get(triV[2])
                        );
                    }

                    for (int k = 0; k < 3; k++) {
                        float[] p = positions.get(triV[k]);
                        outPx.add(p[0]);
                        outPy.add(p[1]);
                        outPz.add(p[2]);

                        if (triVt[k] >= 0) {
                            float[] uv = uvs.get(triVt[k]);
                            outTu.add(uv[0]);
                            outTv.add(uv[1]);
                        } else {
                            outTu.add(0.0F);
                            outTv.add(0.0F);
                        }

                        float[] n = triVn[k] >= 0 ? normals.get(triVn[k]) : flatNormal;
                        outNx.add(n[0]);
                        outNy.add(n[1]);
                        outNz.add(n[2]);
                    }
                }
            }
        }

        int vertexCount = outPx.size();
        if (vertexCount == 0) {
            return EMPTY;
        }
        int triCount = vertexCount / 3;
        return new JutsuObjMesh(
                triCount,
                toFloatArray(outPx), toFloatArray(outPy), toFloatArray(outPz),
                toFloatArray(outTu), toFloatArray(outTv),
                toFloatArray(outNx), toFloatArray(outNy), toFloatArray(outNz)
        );
    }

    public int getTriangleCount() {
        return this.triangleCount;
    }

    public int getVertexCount() {
        return this.triangleCount * 3;
    }

    public void render(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay,
                       float r, float g, float b, float a) {
        if (this.triangleCount == 0) {
            return;
        }
        Matrix4f mat = pose.pose();
        for (int t = 0; t < this.triangleCount; t++) {
            int base = t * 3;
            emitVertex(pose, mat, consumer, base, light, overlay, r, g, b, a);
            emitVertex(pose, mat, consumer, base + 1, light, overlay, r, g, b, a);
            emitVertex(pose, mat, consumer, base + 2, light, overlay, r, g, b, a);
            // Repeat last vertex to form a degenerate quad for Minecraft's QUADS entity RenderTypes
            emitVertex(pose, mat, consumer, base + 2, light, overlay, r, g, b, a);
        }
    }

    private void emitVertex(PoseStack.Pose pose, Matrix4f mat, VertexConsumer consumer, int idx,
                            int light, int overlay, float r, float g, float b, float a) {
        consumer.addVertex(mat, this.px[idx], this.py[idx], this.pz[idx])
                .setColor(r, g, b, a)
                .setUv(this.tu[idx], this.tv[idx])
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, this.nx[idx], this.ny[idx], this.nz[idx]);
    }

    private static int resolveIndex(int rawIndex, int listSize) {
        if (rawIndex > 0) {
            return rawIndex - 1;
        }
        if (rawIndex < 0) {
            return listSize + rawIndex;
        }
        return -1;
    }

    private static float[] computeFlatNormal(float[] p0, float[] p1, float[] p2) {
        float ux = p1[0] - p0[0];
        float uy = p1[1] - p0[1];
        float uz = p1[2] - p0[2];
        float vx = p2[0] - p0[0];
        float vy = p2[1] - p0[1];
        float vz = p2[2] - p0[2];

        float cx = uy * vz - uz * vy;
        float cy = uz * vx - ux * vz;
        float cz = ux * vy - uy * vx;
        float len = (float) Math.sqrt(cx * cx + cy * cy + cz * cz);
        if (len > 1.0E-6F) {
            return new float[]{cx / len, cy / len, cz / len};
        }
        return new float[]{0.0F, 1.0F, 0.0F};
    }

    private static float parseFloatSafe(String s) {
        try {
            return Float.parseFloat(s);
        } catch (NumberFormatException e) {
            return 0.0F;
        }
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static float[] toFloatArray(List<Float> list) {
        float[] arr = new float[list.size()];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }
}
