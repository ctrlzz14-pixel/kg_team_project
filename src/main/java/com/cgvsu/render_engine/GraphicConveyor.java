package com.cgvsu.render_engine;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Vector4f;

public class GraphicConveyor {
    public static Matrix4f scale(Vector3f scale) {
        return new Matrix4f(new float[][]{
                {scale.x, 0, 0, 0},
                {0, scale.y, 0, 0},
                {0, 0, scale.z, 0},
                {0, 0, 0, 1}
        });
    }

    public static Matrix4f rotateX(float angle) {
        double radians = Math.toRadians(angle);
        float c = (float) Math.cos(radians);
        float s = (float) Math.sin(radians);
        return new Matrix4f(new float[][]{
                {1, 0, 0, 0},
                {0, c, -s, 0},
                {0, s, c, 0},
                {0, 0, 0, 1}
        });
    }

    public static Matrix4f rotateY(float angle) {
        double radians = Math.toRadians(angle);
        float c = (float) Math.cos(radians);
        float s = (float) Math.sin(radians);
        return new Matrix4f(new float[][]{
                {c, 0, s, 0},
                {0, 1, 0, 0},
                {-s, 0, c, 0},
                {0, 0, 0, 1}
        });
    }

    public static Matrix4f rotateZ(float angle) {
        double radians = Math.toRadians(angle);
        float c = (float) Math.cos(radians);
        float s = (float) Math.sin(radians);
        return new Matrix4f(new float[][]{
                {c, -s, 0, 0},
                {s, c, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        });
    }

    public static Matrix4f translate(Vector3f translation) {
        return new Matrix4f(new float[][]{
                {1, 0, 0, translation.x},
                {0, 1, 0, translation.y},
                {0, 0, 1, translation.z},
                {0, 0, 0, 1}
        });
    }

    public static Matrix4f rotateScaleTranslate(Vector3f rotation, Vector3f scale, Vector3f translation) {
        return translate(translation)
                .multiply(rotateZ(rotation.z))
                .multiply(rotateY(rotation.y))
                .multiply(rotateX(rotation.x))
                .multiply(scale(scale));
    }

    public static Matrix4f lookAt(Vector3f eye, Vector3f target) {
        return lookAt(eye, target, new Vector3f(0, 1, 0));
    }

    public static Matrix4f lookAt(Vector3f eye, Vector3f target, Vector3f up) {
        Vector3f resultZ = target.subtract(eye).normalize();
        Vector3f resultX = up.cross(resultZ).normalize();
        Vector3f resultY = resultZ.cross(resultX).normalize();
        return new Matrix4f(new float[][]{
                {resultX.x, resultX.y, resultX.z, -resultX.dot(eye)},
                {resultY.x, resultY.y, resultY.z, -resultY.dot(eye)},
                {resultZ.x, resultZ.y, resultZ.z, -resultZ.dot(eye)},
                {0, 0, 0, 1}
        });
    }

    public static Matrix4f perspective(
            final float fov,
            final float aspectRatio,
            final float nearPlane,
            final float farPlane) {
        float f = (float) (1.0 / Math.tan(fov / 2));
        float a = (farPlane + nearPlane) / (farPlane - nearPlane);
        float b = 2 * nearPlane * farPlane / (nearPlane - farPlane);
        return new Matrix4f(new float[][]{
                {f / aspectRatio, 0, 0, 0},
                {0, f, 0, 0},
                {0, 0, a, b},
                {0, 0, 1, 0}
        });
    }

    public static Vector2f vertexToPoint(final Vector4f v, final int width, final int height) {
        return new Vector2f(
                v.x / v.w * width + width / 2.0F,
                -v.y / v.w * height + height / 2.0F
        );
    }
}