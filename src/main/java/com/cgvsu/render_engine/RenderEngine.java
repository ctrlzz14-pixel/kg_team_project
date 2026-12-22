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
        final Vector3f worldNormal;

        ScreenVertex(float x, float y, float z, Vector3f worldNormal) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.worldNormal = worldNormal;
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
        Matrix4f modelViewProjectionMatrix = projectionMatrix.multiply(viewMatrix).multiply(modelMatrix);
        Matrix4f rotationMatrix = rotateScaleTranslate(mesh.rotation, new Vector3f(1, 1, 1), new Vector3f(0, 0, 0));
        Vector3f lightDir = camera.getPosition().subtract(camera.getTarget()).normalize();


        PixelWriter pixelWriter = graphicsContext.getPixelWriter();
        Color baseColor = Color.LIGHTGRAY;

        for (Polygon polygon : mesh.polygons) {
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            ArrayList<Integer> nIndices = polygon.getNormalIndices();
            int nVertices = vIndices.size();
            if (nVertices < 3) {
                continue;
            }

            Vector3f faceNormal = computeWorldFaceNormal(mesh, vIndices, rotationMatrix);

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

                Vector3f worldNormal = faceNormal;
                if (!nIndices.isEmpty() && i < nIndices.size() && nIndices.get(i) < mesh.normals.size()) {
                    Vector3f localNormal = mesh.normals.get(nIndices.get(i));
                    float sx = mesh.scale.x != 0 ? mesh.scale.x : 1.0f;
                    float sy = mesh.scale.y != 0 ? mesh.scale.y : 1.0f;
                    float sz = mesh.scale.z != 0 ? mesh.scale.z : 1.0f;

                    Vector4f transformedN = rotationMatrix.multiply(
                            new Vector4f(localNormal.x / sx, localNormal.y / sy, localNormal.z / sz, 0.0f)
                    );
                    Vector3f n3 = new Vector3f(transformedN.x, transformedN.y, transformedN.z);
                    if (n3.length() > 1e-6f) {
                        worldNormal = n3.normalize();
                    }
                }


                screenVertices[i] = new ScreenVertex(screenX, screenY, screenZ, worldNormal);
            }

            if (clipped) {
                continue;
            }

            for (int i = 1; i < nVertices - 1; i++) {
                rasterizeTriangle(screenVertices[0], screenVertices[i], screenVertices[i + 1], width, height, zBuffer, pixelWriter, lightDir, baseColor);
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
            Vector3f lightDir,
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

                        float nx = w0 * v0.worldNormal.x + w1 * v1.worldNormal.x + w2 * v2.worldNormal.x;
                        float ny = w0 * v0.worldNormal.y + w1 * v1.worldNormal.y + w2 * v2.worldNormal.y;
                        float nz = w0 * v0.worldNormal.z + w1 * v1.worldNormal.z + w2 * v2.worldNormal.z;
                        Vector3f normal = new Vector3f(nx, ny, nz).normalize();

                        float diffuse = Math.max(0.0f, normal.dot(lightDir));
                        float ambient = 0.25f;
                        float intensity = Math.min(1.0f, ambient + (1.0f - ambient) * diffuse);

                        Color litColor = Color.color(
                                color.getRed() * intensity,
                                color.getGreen() * intensity,
                                color.getBlue() * intensity,
                                color.getOpacity()
                        );

                        pixelWriter.setColor(x, y, litColor);
                    }
                }
            }
        }
    }


    private static float edgeFunction(float ax, float ay, float bx, float by, float cx, float cy) {
        return (cx - ax) * (by - ay) - (cy - ay) * (bx - ax);
    }

    private static Vector3f computeWorldFaceNormal(Model mesh, ArrayList<Integer> vIndices, Matrix4f rotationMatrix) {
        Vector3f v0 = mesh.vertices.get(vIndices.get(0));
        Vector3f v1 = mesh.vertices.get(vIndices.get(1));
        Vector3f v2 = mesh.vertices.get(vIndices.get(2));

        Vector3f edge1 = new Vector3f(
                (v1.x - v0.x) * mesh.scale.x,
                (v1.y - v0.y) * mesh.scale.y,
                (v1.z - v0.z) * mesh.scale.z
        );
        Vector3f edge2 = new Vector3f(
                (v2.x - v0.x) * mesh.scale.x,
                (v2.y - v0.y) * mesh.scale.y,
                (v2.z - v0.z) * mesh.scale.z
        );
        Vector3f localNormal = edge1.cross(edge2);

        Vector4f transformed = rotationMatrix.multiply(new Vector4f(localNormal.x, localNormal.y, localNormal.z, 0.0f));
        Vector3f worldNormal = new Vector3f(transformed.x, transformed.y, transformed.z);
        return worldNormal.length() > 1e-6f ? worldNormal.normalize() : new Vector3f(0, 1, 0);
    }


}
