package com.cgvsu.math;
public class Matrix4f {
    private final float[][] data = new float[4][4];
    public Matrix4f() {
    }

    public Matrix4f(float[][] values) {
        if (values == null || values.length != 4) {
            throw new IllegalArgumentException("Expected a 4x4 matrix");
        }
        for (int i = 0; i < 4; i++) {
            if (values[i] == null || values[i].length != 4) {
                throw new IllegalArgumentException("Expected a 4x4 matrix");
            }
            System.arraycopy(values[i], 0, data[i], 0, 4);
        }
    }

    public float get(int row, int column) {
        return data[row][column];
    }

    public static Matrix4f identity() {
        Matrix4f result = new Matrix4f();
        for (int i = 0; i < 4; i++) {
            result.data[i][i] = 1;
        }
        return result;
    }

    public Matrix4f add(Matrix4f other) {
        Matrix4f result = new Matrix4f();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result.data[i][j] = data[i][j] + other.data[i][j];
            }
        }
        return result;
    }

    public Matrix4f subtract(Matrix4f other) {
        Matrix4f result = new Matrix4f();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result.data[i][j] = data[i][j] - other.data[i][j];
            }
        }
        return result;
    }

    public Matrix4f multiply(Matrix4f other) {
        Matrix4f result = new Matrix4f();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                for (int k = 0; k < 4; k++) {
                    result.data[i][j] += data[i][k] * other.data[k][j];
                }
            }
        }
        return result;
    }

    public Matrix4f transpose() {
        Matrix4f result = new Matrix4f();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result.data[i][j] = data[j][i];
            }
        }
        return result;
    }

    public Vector4f multiply(Vector4f v) {
        return new Vector4f(
                data[0][0] * v.x + data[0][1] * v.y + data[0][2] * v.z + data[0][3] * v.w,
                data[1][0] * v.x + data[1][1] * v.y + data[1][2] * v.z + data[1][3] * v.w,
                data[2][0] * v.x + data[2][1] * v.y + data[2][2] * v.z + data[2][3] * v.w,
                data[3][0] * v.x + data[3][1] * v.y + data[3][2] * v.z + data[3][3] * v.w
        );
    }
}