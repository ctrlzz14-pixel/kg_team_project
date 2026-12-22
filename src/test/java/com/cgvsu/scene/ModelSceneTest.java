package com.cgvsu.scene;

import com.cgvsu.model.Model;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ModelSceneTest {

    @Test
    public void УникальноеИмяИАктивация() {
        ModelScene scene = new ModelScene();

        scene.add("cube.obj", new Model());
        SceneObject second = scene.add("cube.obj", new Model());

        assertEquals("cube.obj (2)", second.getName());
        assertEquals(List.of(second), scene.getActive());
    }

    @Test
    public void удаляютсяТолькоАктивныеМодели() {
        ModelScene scene = new ModelScene();

        SceneObject first = scene.add("a", new Model());
        scene.add("b", new Model());

        scene.removeActive();

        assertEquals(List.of(first), scene.getObjects());
    }
}
