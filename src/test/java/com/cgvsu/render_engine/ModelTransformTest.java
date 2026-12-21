package com.cgvsu.render_engine;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ModelTransformTest {
    private static final float EPS = 1e-5f;
    private Model createModel() {
        Model model = new Model();
        model.vertices.add(new Vector3f(1, 2, 3));
        model.vertices.add(new Vector3f(4, 5, 6));
        model.vertices.add(new Vector3f(7, 8, 10));
        model.textureVertices.add(new Vector2f(0, 0));
        model.textureVertices.add(new Vector2f(1, 0));
        model.textureVertices.add(new Vector2f(0, 1));
        model.normals.add(new Vector3f(1, 0, 0));
        Polygon polygon = new Polygon();
        polygon.getVertexIndices().addAll(List.of(0, 1, 2));
        polygon.getTextureVertexIndices().addAll(List.of(0, 1, 2));
        polygon.getNormalIndices().addAll(List.of(0, 0, 0));
        model.polygons.add(polygon);
        return model;
    }

    private void assertVector(float x, float y, float z, Vector3f vector) {
        assertEquals(x, vector.x, EPS);
        assertEquals(y, vector.y, EPS);
        assertEquals(z, vector.z, EPS);
    }

    @Test
    public void testWithoutTransformation() {
        Model model = createModel();
        model.scale = new Vector3f(2, 2, 2);
        model.translation = new Vector3f(5, 0, 0);
        Model result = ModelTransform.prepareForSave(model, false);
        assertVector(1, 2, 3, result.vertices.get(0));
    }

    @Test
    public void testWithTransformation() {
        Model model = createModel();
        model.scale = new Vector3f(2, 2, 2);
        model.translation = new Vector3f(5, 0, 0);
        Model result = ModelTransform.prepareForSave(model, true);
        assertVector(7, 4, 6, result.vertices.get(0));
    }

    @Test
    public void testRotation() {
        Model model = createModel();
        model.rotation = new Vector3f(0, 0, 90);
        Model result = ModelTransform.prepareForSave(model, true);
        assertVector(-2, 1, 3, result.vertices.get(0));
    }

    @Test
    public void testOriginalModel() {
        Model model = createModel();
        model.translation = new Vector3f(10, 20, 30);
        Model result = ModelTransform.prepareForSave(model, true);
        assertNotSame(model, result);
        assertNotSame(model.vertices.get(0), result.vertices.get(0));
        assertVector(1, 2, 3, model.vertices.get(0));
    }

    @Test
    public void testTextureVertices() {
        Model model = createModel();
        Model result = ModelTransform.prepareForSave(model, true);
        assertEquals(3, result.textureVertices.size());
        assertEquals(1, result.textureVertices.get(1).x, EPS);
        assertEquals(0, result.textureVertices.get(1).y, EPS);
    }

    @Test
    public void testNormals() {
        Model model = createModel();
        model.rotation = new Vector3f(0, 0, 90);
        model.translation = new Vector3f(10, 20, 30);
        Model result = ModelTransform.prepareForSave(model, true);
        assertVector(0, 1, 0, result.normals.get(0));
    }

    @Test
    public void testNonUniformScaleNormals() {
        Model model = createModel();
        model.normals.set(0, new Vector3f(1, 1, 0));
        model.scale = new Vector3f(2, 1, 1);
        Model result = ModelTransform.prepareForSave(model, true);
        assertVector(0.4472136f, 0.8944272f, 0, result.normals.get(0));
    }

    @Test
    public void testPolygons() {
        Model model = createModel();
        Model result = ModelTransform.prepareForSave(model, true);
        assertEquals(1, result.polygons.size());
        assertEquals(List.of(0, 1, 2), result.polygons.get(0).getVertexIndices());
        assertNotSame(model.polygons.get(0), result.polygons.get(0));
    }

    @Test
    public void testNegativeScale() {
        Model model = createModel();
        model.scale = new Vector3f(-1, 1, 1);
        Model result = ModelTransform.prepareForSave(model, true);
        assertEquals(List.of(2, 1, 0), result.polygons.get(0).getVertexIndices());
        assertEquals(List.of(0, 1, 2), model.polygons.get(0).getVertexIndices());
    }

    @Test
    public void testZeroScale() {
        Model model = createModel();
        model.scale = new Vector3f(0, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> ModelTransform.prepareForSave(model, true));
    }
}