package com.cgvsu.render_engine;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Vector4f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import java.util.Collections;

public class ModelTransform {
    public static Model prepareForSave(Model model, boolean applyTransform) {
        Model result = new Model();
        Vector3f scale = model.scale;
        Matrix4f matrix = Matrix4f.identity();
        Matrix4f rotation = Matrix4f.identity();
        boolean reverse = false;
        if (applyTransform) {
            if (scale.x == 0 || scale.y == 0 || scale.z == 0) {
                throw new IllegalArgumentException("Scale cannot be zero when exporting");
            }
            matrix = GraphicConveyor.rotateScaleTranslate(model.rotation, scale, model.translation);
            rotation = GraphicConveyor.rotateScaleTranslate(
                    model.rotation, new Vector3f(1, 1, 1), new Vector3f(0, 0, 0));
            reverse = (scale.x < 0) ^ (scale.y < 0) ^ (scale.z < 0);
        }
        for (Vector3f vertex : model.vertices) {
            Vector4f v = matrix.multiply(new Vector4f(vertex.x, vertex.y, vertex.z, 1));
            result.vertices.add(new Vector3f(v.x, v.y, v.z));
        }
        for (Vector2f texture : model.textureVertices) {
            result.textureVertices.add(new Vector2f(texture.x, texture.y));
        }
        for (Vector3f normal : model.normals) {
            if (applyTransform && normal.length() > 0) {
                Vector4f n = rotation.multiply(new Vector4f(
                        normal.x / scale.x, normal.y / scale.y, normal.z / scale.z, 0));
                result.normals.add(new Vector3f(n.x, n.y, n.z).normalize());
            } else {
                result.normals.add(new Vector3f(normal.x, normal.y, normal.z));
            }
        }
        for (Polygon polygon : model.polygons) {
            Polygon copy = new Polygon();
            copy.getVertexIndices().addAll(polygon.getVertexIndices());
            copy.getTextureVertexIndices().addAll(polygon.getTextureVertexIndices());
            copy.getNormalIndices().addAll(polygon.getNormalIndices());
            if (reverse) {
                Collections.reverse(copy.getVertexIndices());
                Collections.reverse(copy.getTextureVertexIndices());
                Collections.reverse(copy.getNormalIndices());
            }
            result.polygons.add(copy);
        }
        return result;
    }
}