package com.cgvsu.scene;

import com.cgvsu.model.Model;
import javafx.scene.paint.Color;

import java.util.Set;
import java.util.TreeSet;

public class SceneObject {
    private final String name;
    private final Model model;
    private Color color;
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

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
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