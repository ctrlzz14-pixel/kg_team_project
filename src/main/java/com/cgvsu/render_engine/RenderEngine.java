package com.cgvsu.render_engine;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Vector4f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;

import java.util.ArrayList;

import static com.cgvsu.render_engine.GraphicConveyor.*;

public class RenderEngine {

    private static final Color DEFAULT_MODEL_COLOR = Color.rgb(211, 211, 211);

    private static class ScreenVertex {
        final float x, y, z;
        final float invW;
        final Vector3f worldNormal;
        final Vector2f texCoord;

        ScreenVertex(float x, float y, float z, float invW, Vector3f worldNormal, Vector2f texCoord) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.invW = invW;
            this.worldNormal = worldNormal;
            this.texCoord = texCoord;
        }
    }

    public static RenderContext beginFrame(int width, int height) {
        if (width <= 0 || height <= 0) {
            return null;
        }
        return new RenderContext(width, height);
    }

    public static void endFrame(GraphicsContext graphicsContext, RenderContext context) {
        if (context == null || context.width <= 0 || context.height <= 0) {
            return;
        }
        graphicsContext.getPixelWriter().setPixels(
                0, 0, context.width, context.height,
                PixelFormat.getIntArgbInstance(),
                context.colorBuffer, 0, context.width
        );
    }

    public static void render(
            final GraphicsContext graphicsContext,
            final Camera camera,
            final Model mesh,
            final int width,
            final int height) {
        render(graphicsContext, camera, mesh, width, height, true, false, true, null, DEFAULT_MODEL_COLOR);
    }

    public static void render(
            final GraphicsContext graphicsContext,
            final Camera camera,
            final Model mesh,
            final int width,
            final int height,
            final boolean drawWireframe,
            final boolean useTexture,
            final boolean useLighting,
            final Image texture) {
        render(graphicsContext, camera, mesh, width, height, drawWireframe, useTexture, useLighting, texture, DEFAULT_MODEL_COLOR);
    }

    public static void render(
            final GraphicsContext graphicsContext,
            final Camera camera,
            final Model mesh,
            final int width,
            final int height,
            final boolean drawWireframe,
            final boolean useTexture,
            final boolean useLighting,
            final Image texture,
            final Color baseColor) {
        RenderContext context = beginFrame(width, height);
        if (context == null) {
            return;
        }
        renderModel(context, camera, mesh, drawWireframe, useTexture, useLighting, texture, baseColor);
        endFrame(graphicsContext, context);
    }

    public static void renderModel(
            final RenderContext context,
            final Camera camera,
            final Model mesh,
            final boolean drawWireframe,
            final boolean useTexture,
            final boolean useLighting,
            final Image texture,
            final Color baseColor) {

        if (context == null || context.width <= 0 || context.height <= 0 || mesh == null || mesh.polygons.isEmpty()) {
            return;
        }

        int width = context.width;
        int height = context.height;
        float[] zBuffer = context.zBuffer;
        int[] colorBuffer = context.colorBuffer;

        Color effectiveColor = baseColor != null ? baseColor : DEFAULT_MODEL_COLOR;
        int defaultR = (int) Math.round(effectiveColor.getRed() * 255);
        int defaultG = (int) Math.round(effectiveColor.getGreen() * 255);
        int defaultB = (int) Math.round(effectiveColor.getBlue() * 255);

        Matrix4f modelMatrix = rotateScaleTranslate(mesh.rotation, mesh.scale, mesh.translation);
        Matrix4f viewMatrix = camera.getViewMatrix();
        Matrix4f projectionMatrix = camera.getProjectionMatrix();
        Matrix4f modelViewProjectionMatrix = projectionMatrix
                .multiply(viewMatrix)
                .multiply(modelMatrix);

        Matrix4f rotationMatrix = rotateScaleTranslate(mesh.rotation, new Vector3f(1, 1, 1), new Vector3f(0, 0, 0));
        Vector3f lightDir = camera.getPosition().subtract(camera.getTarget()).normalize();

        PixelReader pixelReader = (useTexture && texture != null) ? texture.getPixelReader() : null;
        int texWidth = pixelReader != null ? (int) texture.getWidth() : 0;
        int texHeight = pixelReader != null ? (int) texture.getHeight() : 0;

        boolean fillPolygons = useLighting || (pixelReader != null) || !drawWireframe;

        for (Polygon polygon : mesh.polygons) {
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            ArrayList<Integer> tIndices = polygon.getTextureVertexIndices();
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

                if (clipPos.w <= 0.1f || clipPos.z < -clipPos.w) {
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

                Vector2f texCoord = new Vector2f(0, 0);
                if (!tIndices.isEmpty() && i < tIndices.size() && tIndices.get(i) < mesh.textureVertices.size()) {
                    texCoord = mesh.textureVertices.get(tIndices.get(i));
                }

                screenVertices[i] = new ScreenVertex(screenX, screenY, screenZ, invW, worldNormal, texCoord);
            }

            if (clipped) {
                continue;
            }

            if (fillPolygons) {
                for (int i = 1; i < nVertices - 1; i++) {
                    rasterizeTriangle(
                            screenVertices[0],
                            screenVertices[i],
                            screenVertices[i + 1],
                            width,
                            height,
                            zBuffer,
                            colorBuffer,
                            pixelReader,
                            texWidth,
                            texHeight,
                            lightDir,
                            useLighting,
                            defaultR,
                            defaultG,
                            defaultB
                    );
                }
            }

            if (drawWireframe) {
                for (int i = 0; i < nVertices; i++) {
                    ScreenVertex a = screenVertices[i];
                    ScreenVertex b = screenVertices[(i + 1) % nVertices];
                    drawWireframeLine(a, b, width, height, zBuffer, colorBuffer, fillPolygons);
                }
            }
        }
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

    private static void rasterizeTriangle(
            ScreenVertex v0,
            ScreenVertex v1,
            ScreenVertex v2,
            int width,
            int height,
            float[] zBuffer,
            int[] colorBuffer,
            PixelReader pixelReader,
            int texWidth,
            int texHeight,
            Vector3f lightDir,
            boolean useLighting,
            int defaultR,
            int defaultG,
            int defaultB) {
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
                        int baseR = defaultR;
                        int baseG = defaultG;
                        int baseB = defaultB;
                        if (pixelReader != null) {
                            float invW = w0 * v0.invW + w1 * v1.invW + w2 * v2.invW;
                            float u = (w0 * v0.texCoord.x * v0.invW + w1 * v1.texCoord.x * v1.invW + w2 * v2.texCoord.x * v2.invW) / invW;
                            float v = (w0 * v0.texCoord.y * v0.invW + w1 * v1.texCoord.y * v1.invW + w2 * v2.texCoord.y * v2.invW) / invW;
                            int tx = Math.max(0, Math.min(texWidth - 1, (int) (u * (texWidth - 1))));
                            int ty = Math.max(0, Math.min(texHeight - 1, (int) ((1.0f - v) * (texHeight - 1))));
                            int argb = pixelReader.getArgb(tx, ty);
                            baseR = (argb >> 16) & 0xFF;
                            baseG = (argb >> 8) & 0xFF;
                            baseB = argb & 0xFF;
                        }
                        float intensity = 1.0f;
                        if (useLighting) {
                            float nx = w0 * v0.worldNormal.x + w1 * v1.worldNormal.x + w2 * v2.worldNormal.x;
                            float ny = w0 * v0.worldNormal.y + w1 * v1.worldNormal.y + w2 * v2.worldNormal.y;
                            float nz = w0 * v0.worldNormal.z + w1 * v1.worldNormal.z + w2 * v2.worldNormal.z;
                            float lenSq = nx * nx + ny * ny + nz * nz;
                            if (lenSq > 1e-12f) {
                                float invLen = (float) (1.0 / Math.sqrt(lenSq));
                                nx *= invLen;
                                ny *= invLen;
                                nz *= invLen;
                            }
                            float diffuse = Math.max(0.0f, nx * lightDir.x + ny * lightDir.y + nz * lightDir.z);
                            float ambient = 0.25f;
                            intensity = Math.min(1.0f, ambient + (1.0f - ambient) * diffuse);
                        }
                        int r = (int) (baseR * intensity);
                        int g = (int) (baseG * intensity);
                        int b = (int) (baseB * intensity);
                        colorBuffer[idx] = (255 << 24) | (r << 16) | (g << 8) | b;
                    }
                }
            }
        }
    }
    private static void drawWireframeLine(
            ScreenVertex a,
            ScreenVertex b,
            int width,
            int height,
            float[] zBuffer,
            int[] colorBuffer,
            boolean checkZBuffer) {
        int x0 = Math.round(a.x);
        int y0 = Math.round(a.y);
        int x1 = Math.round(b.x);
        int y1 = Math.round(b.y);
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        float totalSteps = Math.max(dx, dy);
        int step = 0;
        int blackArgb = 0xFF000000;
        while (true) {
            if (x0 >= 0 && x0 < width && y0 >= 0 && y0 < height) {
                int idx = y0 * width + x0;
                if (!checkZBuffer) {
                    colorBuffer[idx] = blackArgb;
                } else {
                    float t = totalSteps > 0 ? step / totalSteps : 0.0f;
                    float z = a.z + t * (b.z - a.z);
                    if (z - 1e-4f <= zBuffer[idx]) {
                        colorBuffer[idx] = blackArgb;
                    }
                }
            }
            if (x0 == x1 && y0 == y1) {
                break;
            }
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
            step++;
        }
    }
    private static float edgeFunction(float ax, float ay, float bx, float by, float cx, float cy) {
        return (cx - ax) * (by - ay) - (cy - ay) * (bx - ax);
    }
}