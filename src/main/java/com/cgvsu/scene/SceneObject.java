package com.cgvsu.scene;

import com.cgvsu.model.Model;

import java.util.Set;
import java.util.TreeSet;

public class SceneObject {
    private final String name;
    private final Model model;
    private final Set<Integer> selectedVertices = new TreeSet<>();
    private final Set<Integer> selectedPolygons = new TreeSet<>();

    public SceneObject(String name, Model model) {
        this.name = name;
        this.model = model;
    }

    public String getName() {
        return name;
    }

    public Model getModel() {
        return model;
    }

    public Set<Integer> getSelectedVertices() {
        return selectedVertices;
    }

    public Set<Integer> getSelectedPolygons() {
        return selectedPolygons;
    }

    public void clearSelection() {
        selectedVertices.clear();
        selectedPolygons.clear();
    }

    @Override
    public String toString() {
        return name;
    }
}

