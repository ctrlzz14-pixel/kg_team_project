package com.cgvsu.math;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class Vector4fTest {
    private static final float EPS = 1e-6f;
    private void assertVector(float x, float y, float z, float w, Vector4f vector) {
        assertEquals(x, vector.x, EPS);
        assertEquals(y, vector.y, EPS);
        assertEquals(z, vector.z, EPS);
        assertEquals(w, vector.w, EPS);
    }

    @Test
    public void testEquals() {
        Vector4f a = new Vector4f(1, 2, 3, 4);
        assertTrue(a.equals(new Vector4f(1, 2, 3, 4)));
        assertFalse(a.equals(new Vector4f(1, 2, 3, 5)));
    }

    @Test
    public void testAdd() {
        Vector4f a = new Vector4f(1, 2, 3, 4);
        assertVector(6, 8, 10, 12, a.add(new Vector4f(5, 6, 7, 8)));
        assertVector(1, 2, 3, 4, a);
    }

    @Test
    public void testSubtract() {
        Vector4f a = new Vector4f(5, 6, 7, 8);
        assertVector(4, 4, 4, 4, a.subtract(new Vector4f(1, 2, 3, 4)));
    }

    @Test
    public void testMultiply() {
        assertVector(-2, -4, -6, -8, new Vector4f(1, 2, 3, 4).multiply(-2));
    }

    @Test
    public void testDivide() {
        assertVector(1, 2, 3, 4, new Vector4f(2, 4, 6, 8).divide(2));
    }

    @Test
    public void testDivideByZero() {
        assertThrows(ArithmeticException.class, () -> new Vector4f(1, 2, 3, 4).divide(0));
    }

    @Test
    public void testLength() {
        assertEquals(2, new Vector4f(1, 1, 1, 1).length(), EPS);
    }

    @Test
    public void testNormalize() {
        Vector4f result = new Vector4f(1, 1, 1, 1).normalize();
        assertVector(0.5f, 0.5f, 0.5f, 0.5f, result);
        assertEquals(1, result.length(), EPS);
    }

    @Test
    public void testNormalizeZeroVector() {
        assertThrows(ArithmeticException.class, () -> new Vector4f(0, 0, 0, 0).normalize());
    }

    @Test
    public void testDot() {
        Vector4f a = new Vector4f(1, 2, 3, 4);
        Vector4f b = new Vector4f(5, 6, 7, 8);
        assertEquals(70, a.dot(b), EPS);
    }
}