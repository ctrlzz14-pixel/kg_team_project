package com.cgvsu.math;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class Vector2fTest {
    private static final float EPS = 1e-6f;
    private void assertVector(float x, float y, Vector2f vector) {
        assertEquals(x, vector.x, EPS);
        assertEquals(y, vector.y, EPS);
    }

    @Test
    public void testAdd() {
        Vector2f a = new Vector2f(3, 4);
        assertVector(4, 2, a.add(new Vector2f(1, -2)));
        assertVector(3, 4, a);
    }

    @Test
    public void testSubtract() {
        assertVector(2, 6, new Vector2f(3, 4).subtract(new Vector2f(1, -2)));
    }

    @Test
    public void testMultiply() {
        assertVector(-6, -8, new Vector2f(3, 4).multiply(-2));
    }

    @Test
    public void testDivide() {
        assertVector(1.5f, 2, new Vector2f(3, 4).divide(2));
    }

    @Test
    public void testDivideByZero() {
        assertThrows(ArithmeticException.class, () -> new Vector2f(3, 4).divide(0));
    }

    @Test
    public void testLength() {
        assertEquals(5, new Vector2f(3, 4).length(), EPS);
    }

    @Test
    public void testNormalize() {
        Vector2f result = new Vector2f(3, 4).normalize();
        assertVector(0.6f, 0.8f, result);
        assertEquals(1, result.length(), EPS);
    }

    @Test
    public void testNormalizeZeroVector() {
        assertThrows(ArithmeticException.class, () -> new Vector2f(0, 0).normalize());
    }

    @Test
    public void testDot() {
        assertEquals(-5, new Vector2f(3, 4).dot(new Vector2f(1, -2)), EPS);
    }
}