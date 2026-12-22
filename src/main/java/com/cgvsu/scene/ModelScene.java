package com.cgvsu.scene;

import com.cgvsu.model.Model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class ModelScene {
    private final List<SceneObject> objects = new ArrayList<>();
    private final List<SceneObject> active = new ArrayList<>();

    public SceneObject add(String name, Model model) {
        SceneObject object = new SceneObject(uniqueName(name), model);
        objects.add(object);
        setActive(List.of(object));
        return object;
    }

    public void removeActive() {
        objects.removeAll(active);
        active.clear();
    }

    public void setActive(Collection<SceneObject> selection) {
        List<SceneObject> copy = new ArrayList<>(selection);
        active.clear();

        for (SceneObject object : copy) {
            if (object != null && objects.contains(object)) {
                active.add(object);
            }
        }
    }

    public List<SceneObject> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    public List<SceneObject> getActive() {
        return Collections.unmodifiableList(active);
    }

    private String uniqueName(String name) {
        String result = name;
        int number = 2;

        while (hasName(result)) {
            result = name + " (" + number++ + ")";
        }

        return result;
    }

    private boolean hasName(String name) {
        return objects.stream().anyMatch(object -> object.getName().equals(name));
    }
}
