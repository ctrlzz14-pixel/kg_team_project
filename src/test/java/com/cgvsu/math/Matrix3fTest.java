package com.cgvsu.math;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class Matrix3fTest {
    private static final float EPS = 1e-6f;
    private final Matrix3f a = new Matrix3f(new float[][]{
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
    });
    private final Matrix3f b = new Matrix3f(new float[][]{
            {2, 0, 0},
            {0, 3, 0},
            {0, 0, 4}
    });
    private void assertMatrix(float[][] expected, Matrix3f actual) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals(expected[i][j], actual.get(i, j), EPS);
            }
        }
    }

    @Test
    public void testZeroMatrix() {
        assertMatrix(new float[][]{
                {0, 0, 0},
                {0, 0, 0},
                {0, 0, 0}
        }, new Matrix3f());
    }

    @Test
    public void testIdentity() {
        assertMatrix(new float[][]{
                {1, 0, 0},
                {0, 1, 0},
                {0, 0, 1}
        }, Matrix3f.identity());
    }

    @Test
    public void testAdd() {
        assertMatrix(new float[][]{
                {3, 2, 3},
                {4, 8, 6},
                {7, 8, 13}
        }, a.add(b));
    }

    @Test
    public void testSubtract() {
        assertMatrix(new float[][]{
                {-1, 2, 3},
                {4, 2, 6},
                {7, 8, 5}
        }, a.subtract(b));
    }

    @Test
    public void testMultiplyMatrix() {
        assertMatrix(new float[][]{
                {2, 6, 12},
                {8, 15, 24},
                {14, 24, 36}
        }, a.multiply(b));
    }

    @Test
    public void testMultiplyVector() {
        Vector3f vector = new Vector3f(1, 2, 3);
        Vector3f result = a.multiply(vector);
        assertEquals(14, result.x, EPS);
        assertEquals(32, result.y, EPS);
        assertEquals(50, result.z, EPS);
    }

    @Test
    public void testTranspose() {
        assertMatrix(new float[][]{
                {1, 4, 7},
                {2, 5, 8},
                {3, 6, 9}
        }, a.transpose());
    }

    @Test
    public void testMultiplyIdentity() {
        assertMatrix(new float[][]{
                {1, 2, 3},
                {4, 5, 6},
                {7, 8, 9}
        }, a.multiply(Matrix3f.identity()));
    }

    @Test
    public void testInvalidRows() {
        assertThrows(IllegalArgumentException.class, () -> new Matrix3f(new float[2][3]));
    }

    @Test
    public void testInvalidColumns() {
        assertThrows(IllegalArgumentException.class, () -> new Matrix3f(new float[3][2]));
    }
}