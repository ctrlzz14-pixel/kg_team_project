package com.cgvsu.render_engine;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.ArrayList;

public class NormalCalculator {

    public static void recalculateNormals(Model model) {
        if (model == null || model.vertices.isEmpty() || model.polygons.isEmpty()) {
            return;
        }

        int vertexCount = model.vertices.size();
        Vector3f[] vertexNormals = new Vector3f[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            vertexNormals[i] = new Vector3f(0, 0, 0);
        }

        for (Polygon polygon : model.polygons) {
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            if (vIndices.size() < 3) {
                continue;
            }

            Vector3f faceNormal = computePolygonNormal(model, vIndices);
            if (faceNormal.length() > 1e-6f) {
                for (int vIdx : vIndices) {
                    if (vIdx >= 0 && vIdx < vertexCount) {
                        vertexNormals[vIdx] = vertexNormals[vIdx].add(faceNormal);
                    }
                }
            }
        }

        model.normals.clear();
        for (int i = 0; i < vertexCount; i++) {
            Vector3f n = vertexNormals[i];
            if (n.length() > 1e-6f) {
                model.normals.add(n.normalize());
            } else {
                model.normals.add(new Vector3f(0, 1, 0));
            }
        }

        for (Polygon polygon : model.polygons) {
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            ArrayList<Integer> nIndices = polygon.getNormalIndices();
            nIndices.clear();
            nIndices.addAll(vIndices);
        }
    }

    private static Vector3f computePolygonNormal(Model model, ArrayList<Integer> vIndices) {
        Vector3f v0 = model.vertices.get(vIndices.get(0));
        Vector3f v1 = model.vertices.get(vIndices.get(1));
        Vector3f v2 = model.vertices.get(vIndices.get(2));

        Vector3f edge1 = v1.subtract(v0);
        Vector3f edge2 = v2.subtract(v0);
        Vector3f normal = edge1.cross(edge2);

        return normal.length() > 1e-6f ? normal.normalize() : new Vector3f(0, 0, 0);
    }
}
