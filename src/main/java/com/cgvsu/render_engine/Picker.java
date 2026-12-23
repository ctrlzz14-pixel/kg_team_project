package com.cgvsu.render_engine;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Vector4f;
import com.cgvsu.model.Model;

import java.util.List;

public class Picker {

    private static final double VERTEX_RADIUS = 8;

    public static Vector2f[] project(Camera camera, Model model, int width, int height) {
        Matrix4f matrix = matrix(camera, model);
        Vector2f[] points = new Vector2f[model.vertices.size()];

        for (int i = 0; i < points.length; i++) {
            Vector4f v = transform(matrix, model.vertices.get(i));

            if (v.w > 0) {
                points[i] = GraphicConveyor.vertexToPoint(v, width, height);
            }
        }

        return points;
    }

    public static int pickVertex(
            Camera camera,
            Model model,
            int width,
            int height,
            double x,
            double y
    ) {
        Vector2f[] points = project(camera, model, width, height);

        int result = -1;
        double best = VERTEX_RADIUS;

        for (int i = 0; i < points.length; i++) {
            if (points[i] == null) {
                continue;
            }

            double distance = Math.hypot(
                    points[i].x - x,
                    points[i].y - y
            );

            if (distance <= best) {
                best = distance;
                result = i;
            }
        }

        return result;
    }

    public static int pickPolygon(
            Camera camera,
            Model model,
            int width,
            int height,
            double x,
            double y
    ) {
        Vector2f[] points = project(camera, model, width, height);
        Matrix4f matrix = matrix(camera, model);

        int result = -1;
        double bestDepth = Double.MAX_VALUE;

        for (int i = 0; i < model.polygons.size(); i++) {
            List<Integer> indices = model.polygons.get(i).getVertexIndices();

            if (!contains(points, indices, x, y)) {
                continue;
            }

            double depth = 0;

            for (int index : indices) {
                depth += transform(matrix, model.vertices.get(index)).w;
            }

            depth /= indices.size();

            if (depth < bestDepth) {
                bestDepth = depth;
                result = i;
            }
        }

        return result;
    }

    static boolean contains(
            Vector2f[] points,
            List<Integer> indices,
            double x,
            double y
    ) {
        boolean inside = false;

        for (int i = 0, j = indices.size() - 1; i < indices.size(); j = i++) {
            Vector2f a = points[indices.get(i)];
            Vector2f b = points[indices.get(j)];

            if (a == null || b == null) {
                return false;
            }

            if ((a.y > y) != (b.y > y)
                    && x < (b.x - a.x) * (y - a.y) / (b.y - a.y) + a.x) {
                inside = !inside;
            }
        }

        return inside;
    }

    private static Matrix4f matrix(Camera camera, Model model) {
        return camera.getProjectionMatrix()
                .multiply(camera.getViewMatrix())
                .multiply(GraphicConveyor.rotateScaleTranslate(
                        model.rotation,
                        model.scale,
                        model.translation
                ));
    }

    private static Vector4f transform(Matrix4f matrix, Vector3f v) {
        return matrix.multiply(new Vector4f(v.x, v.y, v.z, 1));
    }
}
