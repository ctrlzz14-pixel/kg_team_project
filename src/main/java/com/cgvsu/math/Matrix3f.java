package com.cgvsu.math;
public class Matrix3f {
    private final float[][] data = new float[3][3];
    public Matrix3f() {
    }

    public Matrix3f(float[][] values) {
        if (values == null || values.length != 3) {
            throw new IllegalArgumentException("Expected a 3x3 matrix");
        }
        for (int i = 0; i < 3; i++) {
            if (values[i] == null || values[i].length != 3) {
                throw new IllegalArgumentException("Expected a 3x3 matrix");
            }
            data[i] = values[i].clone();
        }
    }

    public float get(int row, int column) {
        return data[row][column];
    }

    public static Matrix3f identity() {
        Matrix3f result = new Matrix3f();
        for (int i = 0; i < 3; i++) {
            result.data[i][i] = 1;
        }
        return result;
    }

    public Matrix3f add(Matrix3f other) {
        Matrix3f result = new Matrix3f();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                result.data[i][j] = data[i][j] + other.data[i][j];
            }
        }
        return result;
    }

    public Matrix3f subtract(Matrix3f other) {
        Matrix3f result = new Matrix3f();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                result.data[i][j] = data[i][j] - other.data[i][j];
            }
        }
        return result;
    }

    public Matrix3f multiply(Matrix3f other) {
        Matrix3f result = new Matrix3f();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 3; k++) {
                    result.data[i][j] += data[i][k] * other.data[k][j];
                }
            }
        }
        return result;
    }

    public Matrix3f transpose() {
        Matrix3f result = new Matrix3f();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                result.data[i][j] = data[j][i];
            }
        }
        return result;
    }

    public Vector3f multiply(Vector3f v) {
        return new Vector3f(
                data[0][0] * v.x + data[0][1] * v.y + data[0][2] * v.z,
                data[1][0] * v.x + data[1][1] * v.y + data[1][2] * v.z,
                data[2][0] * v.x + data[2][1] * v.y + data[2][2] * v.z
        );
    }
}