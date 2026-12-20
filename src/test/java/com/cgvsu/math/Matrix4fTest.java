package com.cgvsu.math;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class Matrix4fTest {
    private static final float EPS = 1e-6f;
    private final Matrix4f a = new Matrix4f(new float[][]{
            {1, 0, 0, 5},
            {0, 1, 0, -2},
            {0, 0, 1, 3},
            {0, 0, 0, 1}
    });
    private final Matrix4f b = new Matrix4f(new float[][]{
            {2, 0, 0, 0},
            {0, 3, 0, 0},
            {0, 0, 4, 0},
            {0, 0, 0, 1}
    });
    private void assertMatrix(float[][] expected, Matrix4f actual) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expected[i][j], actual.get(i, j), EPS);
            }
        }
    }

    @Test
    public void testZeroMatrix() {
        assertMatrix(new float[][]{
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        }, new Matrix4f());
    }

    @Test
    public void testIdentity() {
        assertMatrix(new float[][]{
                {1, 0, 0, 0},
                {0, 1, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        }, Matrix4f.identity());
    }

    @Test
    public void testAdd() {
        assertMatrix(new float[][]{
                {3, 0, 0, 5},
                {0, 4, 0, -2},
                {0, 0, 5, 3},
                {0, 0, 0, 2}
        }, a.add(b));
    }

    @Test
    public void testSubtract() {
        assertMatrix(new float[][]{
                {-1, 0, 0, 5},
                {0, -2, 0, -2},
                {0, 0, -3, 3},
                {0, 0, 0, 0}
        }, a.subtract(b));
    }

    @Test
    public void testMultiplyMatrix() {
        assertMatrix(new float[][]{
                {2, 0, 0, 5},
                {0, 3, 0, -2},
                {0, 0, 4, 3},
                {0, 0, 0, 1}
        }, a.multiply(b));
    }

    @Test
    public void testMultiplyPoint() {
        Vector4f point = new Vector4f(1, 2, 3, 1);
        Vector4f result = a.multiply(point);
        assertEquals(6, result.x, EPS);
        assertEquals(0, result.y, EPS);
        assertEquals(6, result.z, EPS);
        assertEquals(1, result.w, EPS);
    }

    @Test
    public void testMultiplyDirection() {
        Vector4f direction = new Vector4f(1, 2, 3, 0);
        Vector4f result = a.multiply(direction);
        assertEquals(1, result.x, EPS);
        assertEquals(2, result.y, EPS);
        assertEquals(3, result.z, EPS);
        assertEquals(0, result.w, EPS);
    }

    @Test
    public void testTranspose() {
        assertMatrix(new float[][]{
                {1, 0, 0, 0},
                {0, 1, 0, 0},
                {0, 0, 1, 0},
                {5, -2, 3, 1}
        }, a.transpose());
    }

    @Test
    public void testInvalidRows() {
        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(new float[3][4]));
    }

    @Test
    public void testInvalidColumns() {
        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(new float[4][3]));
    }
}