package com.cgvsu.math;
public class Vector4f {
    public Vector4f(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public boolean equals(Vector4f other) {
        final float eps = 1e-7f;
        return Math.abs(x - other.x) < eps && Math.abs(y - other.y) < eps
                && Math.abs(z - other.z) < eps && Math.abs(w - other.w) < eps;
    }

    public Vector4f add(Vector4f other) {
        return new Vector4f(x + other.x, y + other.y, z + other.z, w + other.w);
    }

    public Vector4f subtract(Vector4f other) {
        return new Vector4f(x - other.x, y - other.y, z - other.z, w - other.w);
    }

    public Vector4f multiply(float scalar) {
        return new Vector4f(x * scalar, y * scalar, z * scalar, w * scalar);
    }

    public Vector4f divide(float scalar) {
        if (scalar == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return new Vector4f(x / scalar, y / scalar, z / scalar, w / scalar);
    }

    public float length() {
        return (float) Math.hypot(Math.hypot(x, y), Math.hypot(z, w));
    }

    public Vector4f normalize() {
        double length = Math.hypot(Math.hypot(x, y), Math.hypot(z, w));
        if (length == 0) {
            throw new ArithmeticException("Cannot normalize a zero vector");
        }
        return new Vector4f((float) (x / length), (float) (y / length),
                (float) (z / length), (float) (w / length));
    }

    public float dot(Vector4f other) {
        return x * other.x + y * other.y + z * other.z + w * other.w;
    }
    public float x, y, z, w;
}