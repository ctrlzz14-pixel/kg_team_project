package com.cgvsu.math;

// Это заготовка для собственной библиотеки для работы с линейной алгеброй
public class Vector2f {
    public Vector2f(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public Vector2f add(Vector2f other) {
        return new Vector2f(x + other.x, y + other.y);
    }

    public Vector2f subtract(Vector2f other) {
        return new Vector2f(x - other.x, y - other.y);
    }

    public Vector2f multiply(float scalar) {
        return new Vector2f(x * scalar, y * scalar);
    }

    public Vector2f divide(float scalar) {
        if (scalar == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return new Vector2f(x / scalar, y / scalar);
    }

    public float length() {
        return (float) Math.hypot(x, y);
    }

    public Vector2f normalize() {
        double length = Math.hypot(x, y);
        if (length == 0) {
            throw new ArithmeticException("Cannot normalize a zero vector");
        }
        return new Vector2f((float) (x / length), (float) (y / length));
    }

    public float dot(Vector2f other) {
        return x * other.x + y * other.y;
    }
    public float x, y;
}