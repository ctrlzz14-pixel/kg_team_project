package com.cgvsu.render_engine;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Vector4f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static com.cgvsu.render_engine.GraphicConveyor.*;

public class GraphicConveyorTest {
    private static final float EPS = 1e-5f;
    private final Vector4f point = new Vector4f(1, 2, 3, 1);
    private void assertVector(float x, float y, float z, float w, Vector4f vector) {
        assertEquals(x, vector.x, EPS);
        assertEquals(y, vector.y, EPS);
        assertEquals(z, vector.z, EPS);
        assertEquals(w, vector.w, EPS);
    }

    @Test
    public void testScale() {
        Matrix4f matrix = scale(new Vector3f(2, 3, 4));
        assertVector(2, 6, 12, 1, matrix.multiply(point));
    }

    @Test
    public void testRotateX() {
        Matrix4f matrix = rotateX(90);
        assertVector(1, -3, 2, 1, matrix.multiply(point));
    }

    @Test
    public void testRotateY() {
        Matrix4f matrix = rotateY(90);
        assertVector(3, 2, -1, 1, matrix.multiply(point));
    }

    @Test
    public void testRotateZ() {
        Matrix4f matrix = rotateZ(90);
        assertVector(-2, 1, 3, 1, matrix.multiply(point));
    }

    @Test
    public void testTranslate() {
        Matrix4f matrix = translate(new Vector3f(5, -2, 3));
        assertVector(6, 0, 6, 1, matrix.multiply(point));
    }

    @Test
    public void testTranslateDirection() {
        Matrix4f matrix = translate(new Vector3f(5, -2, 3));
        Vector4f direction = new Vector4f(1, 2, 3, 0);
        assertVector(1, 2, 3, 0, matrix.multiply(direction));
    }

    @Test
    public void testDefaultTransformation() {
        Matrix4f matrix = rotateScaleTranslate(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 1, 1),
                new Vector3f(0, 0, 0)
        );
        assertVector(1, 2, 3, 1, matrix.multiply(point));
    }

    @Test
    public void testRotateScaleTranslate() {
        Matrix4f matrix = rotateScaleTranslate(
                new Vector3f(90, 90, 90),
                new Vector3f(2, 3, 4),
                new Vector3f(5, -2, 3)
        );
        assertVector(17, 4, 1, 1, matrix.multiply(point));
    }
}