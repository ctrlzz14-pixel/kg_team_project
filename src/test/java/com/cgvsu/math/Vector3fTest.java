package com.cgvsu.math;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class Vector3fTest {
    private static final float EPS = 1e-6f;
    private void assertVector(float x, float y, float z, Vector3f vector) {
        assertEquals(x, vector.x, EPS);
        assertEquals(y, vector.y, EPS);
        assertEquals(z, vector.z, EPS);
    }

    @Test
    public void testEquals() {
        Vector3f a = new Vector3f(1, 2, 3);
        assertTrue(a.equals(new Vector3f(1, 2, 3)));
        assertFalse(a.equals(new Vector3f(1, 2, 4)));
    }

    @Test
    public void testAdd() {
        Vector3f a = new Vector3f(1, 2, 3);
        assertVector(5, 7, 9, a.add(new Vector3f(4, 5, 6)));
        assertVector(1, 2, 3, a);
    }

    @Test
    public void testSubtract() {
        Vector3f a = new Vector3f(5, 7, 9);
        assertVector(4, 5, 6, a.subtract(new Vector3f(1, 2, 3)));
    }

    @Test
    public void testMultiply() {
        assertVector(-2, -4, -6, new Vector3f(1, 2, 3).multiply(-2));
    }

    @Test
    public void testDivide() {
        assertVector(1, 2, 3, new Vector3f(2, 4, 6).divide(2));
    }

    @Test
    public void testDivideByZero() {
        assertThrows(ArithmeticException.class, () -> new Vector3f(1, 2, 3).divide(0));
    }

    @Test
    public void testLength() {
        assertEquals(3, new Vector3f(1, 2, 2).length(), EPS);
    }

    @Test
    public void testNormalize() {
        Vector3f result = new Vector3f(1, 2, 2).normalize();
        assertVector(1.0f / 3, 2.0f / 3, 2.0f / 3, result);
        assertEquals(1, result.length(), EPS);
    }

    @Test
    public void testNormalizeZeroVector() {
        assertThrows(ArithmeticException.class, () -> new Vector3f(0, 0, 0).normalize());
    }

    @Test
    public void testDot() {
        Vector3f a = new Vector3f(1, 2, 3);
        Vector3f b = new Vector3f(4, 5, 6);
        assertEquals(32, a.dot(b), EPS);
    }

    @Test
    public void testCross() {
        Vector3f a = new Vector3f(1, 2, 3);
        Vector3f b = new Vector3f(4, 5, 6);
        assertVector(-3, 6, -3, a.cross(b));
    }

    @Test
    public void testCrossParallelVectors() {
        Vector3f a = new Vector3f(1, 2, 3);
        Vector3f b = new Vector3f(2, 4, 6);
        assertVector(0, 0, 0, a.cross(b));
    }
}