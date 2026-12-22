package com.cgvsu.objwriter;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ObjWriter {

    public static void write(Model model, Path path) throws IOException {
        Files.writeString(path, toObjString(model), StandardCharsets.UTF_8);
    }

    public static String toObjString(Model model) {
        StringBuilder result = new StringBuilder();

        for (Vector3f v : model.vertices) {
            result.append("v ").append(v.x).append(' ').append(v.y).append(' ').append(v.z).append('\n');
        }

        for (Vector2f t : model.textureVertices) {
            result.append("vt ").append(t.x).append(' ').append(t.y).append('\n');
        }

        for (Vector3f n : model.normals) {
            result.append("vn ").append(n.x).append(' ').append(n.y).append(' ').append(n.z).append('\n');
        }

        for (Polygon polygon : model.polygons) {
            appendFace(result, polygon);
        }

        return result.toString();
    }

    private static void appendFace(StringBuilder result, Polygon polygon) {
        boolean hasTexture = !polygon.getTextureVertexIndices().isEmpty();
        boolean hasNormal = !polygon.getNormalIndices().isEmpty();

        result.append('f');

        for (int i = 0; i < polygon.getVertexIndices().size(); i++) {
            result.append(' ').append(polygon.getVertexIndices().get(i) + 1);

            if (hasTexture) {
                result.append('/').append(polygon.getTextureVertexIndices().get(i) + 1);
            }

            if (hasNormal) {
                result.append(hasTexture ? "/" : "//")
                        .append(polygon.getNormalIndices().get(i) + 1);
            }
        }

        result.append('\n');
    }
}

