package com.cgvsu.render_engine;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Vector4f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Arrays;

import static com.cgvsu.render_engine.GraphicConveyor.*;

public class RenderEngine {

    private static class ScreenVertex {
        final float x, y, z;

        ScreenVertex(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public static void render(
            final GraphicsContext graphicsContext,
            final Camera camera,
            final Model mesh,
            final int width,
            final int height) {

        if (width <= 0 || height <= 0 || mesh == null || mesh.polygons.isEmpty()) {
            return;
        }

        float[] zBuffer = new float[width * height];
        Arrays.fill(zBuffer, Float.POSITIVE_INFINITY);

        Matrix4f modelMatrix = rotateScaleTranslate(mesh.rotation, mesh.scale, mesh.translation);
        Matrix4f viewMatrix = camera.getViewMatrix();
        Matrix4f projectionMatrix = camera.getProjectionMatrix();
        Matrix4f modelViewProjectionMatrix = projectionMatrix
                .multiply(viewMatrix)
                .multiply(modelMatrix);

        PixelWriter pixelWriter = graphicsContext.getPixelWriter();
        Color baseColor = Color.LIGHTGRAY;

        for (Polygon polygon : mesh.polygons) {
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            int nVertices = vIndices.size();
            if (nVertices < 3) {
                continue;
            }

            ScreenVertex[] screenVertices = new ScreenVertex[nVertices];
            boolean clipped = false;

            for (int i = 0; i < nVertices; i++) {
                Vector3f localPos = mesh.vertices.get(vIndices.get(i));
                Vector4f clipPos = modelViewProjectionMatrix.multiply(
                        new Vector4f(localPos.x, localPos.y, localPos.z, 1.0f)
                );

                if (clipPos.w <= 1e-5f) {
                    clipped = true;
                    break;
                }

                float invW = 1.0f / clipPos.w;
                float screenX = clipPos.x * invW * width + width / 2.0f;
                float screenY = -clipPos.y * invW * height + height / 2.0f;
                float screenZ = clipPos.z * invW;

                screenVertices[i] = new ScreenVertex(screenX, screenY, screenZ);
            }

            if (clipped) {
                continue;
            }

            for (int i = 1; i < nVertices - 1; i++) {
                rasterizeTriangle(screenVertices[0], screenVertices[i], screenVertices[i + 1], width, height, zBuffer, pixelWriter, baseColor);
            }
        }
    }

    private static void rasterizeTriangle(
            ScreenVertex v0,
            ScreenVertex v1,
            ScreenVertex v2,
            int width,
            int height,
            float[] zBuffer,
            PixelWriter pixelWriter,
            Color color) {

        int minX = Math.max(0, (int) Math.floor(Math.min(v0.x, Math.min(v1.x, v2.x))));
        int maxX = Math.min(width - 1, (int) Math.ceil(Math.max(v0.x, Math.max(v1.x, v2.x))));
        int minY = Math.max(0, (int) Math.floor(Math.min(v0.y, Math.min(v1.y, v2.y))));
        int maxY = Math.min(height - 1, (int) Math.ceil(Math.max(v0.y, Math.max(v1.y, v2.y))));

        float area = edgeFunction(v0.x, v0.y, v1.x, v1.y, v2.x, v2.y);
        if (Math.abs(area) < 1e-5f) {
            return;
        }
        float invArea = 1.0f / area;

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                float px = x + 0.5f;
                float py = y + 0.5f;

                float w0 = edgeFunction(v1.x, v1.y, v2.x, v2.y, px, py) * invArea;
                float w1 = edgeFunction(v2.x, v2.y, v0.x, v0.y, px, py) * invArea;
                float w2 = edgeFunction(v0.x, v0.y, v1.x, v1.y, px, py) * invArea;

                if (w0 >= 0 && w1 >= 0 && w2 >= 0) {
                    float z = w0 * v0.z + w1 * v1.z + w2 * v2.z;
                    if (z < -1.0f || z > 1.0f) {
                        continue;
                    }

                    int idx = y * width + x;
                    if (z < zBuffer[idx]) {
                        zBuffer[idx] = z;
                        pixelWriter.setColor(x, y, color);
                    }
                }
            }
        }
    }

    private static float edgeFunction(float ax, float ay, float bx, float by, float cx, float cy) {
        return (cx - ax) * (by - ay) - (cy - ay) * (bx - ax);
    }
}
