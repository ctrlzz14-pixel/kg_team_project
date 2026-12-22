package com.cgvsu.editing;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ModelEditor {

    public static void removeVertices(Model model, Collection<Integer> vertexIndices) {
        Set<Integer> removed = validate(vertexIndices, model.vertices.size(), "вершины");

        model.polygons.removeIf(polygon ->
                polygon.getVertexIndices().stream().anyMatch(removed::contains));

        int[] newIndex = new int[model.vertices.size()];
        ArrayList<Vector3f> kept = new ArrayList<>();

        for (int i = 0; i < model.vertices.size(); i++) {
            if (!removed.contains(i)) {
                newIndex[i] = kept.size();
                kept.add(model.vertices.get(i));
            }
        }

        model.vertices = kept;

        for (Polygon polygon : model.polygons) {
            polygon.getVertexIndices().replaceAll(index -> newIndex[index]);
        }
    }

    public static void removePolygons(Model model, Collection<Integer> polygonIndices,
                                      boolean removeFreeVertices) {
        Set<Integer> removed = validate(polygonIndices, model.polygons.size(), "полигона");

        Set<Integer> candidates = new HashSet<>();
        ArrayList<Polygon> kept = new ArrayList<>();

        for (int i = 0; i < model.polygons.size(); i++) {
            if (removed.contains(i)) {
                candidates.addAll(model.polygons.get(i).getVertexIndices());
            } else {
                kept.add(model.polygons.get(i));
            }
        }

        model.polygons = kept;

        if (removeFreeVertices) {
            for (Polygon polygon : kept) {
                polygon.getVertexIndices().forEach(candidates::remove);
            }

            removeVertices(model, candidates);
        }
    }

    public static void removeSelected(Model model, Collection<Integer> vertexIndices,
                                      Collection<Integer> polygonIndices,
                                      boolean removeFreeVertices) {
        Set<Integer> vertices = new HashSet<>(vertexIndices);

        if (removeFreeVertices) {
            Set<Integer> polygons = new HashSet<>(polygonIndices);
            Set<Integer> free = new HashSet<>();
            Set<Integer> used = new HashSet<>();

            for (int i = 0; i < model.polygons.size(); i++) {
                Set<Integer> target = polygons.contains(i) ? free : used;
                target.addAll(model.polygons.get(i).getVertexIndices());
            }

            free.removeAll(used);
            vertices.addAll(free);
        }

        removePolygons(model, polygonIndices, false);
        removeVertices(model, vertices);
    }

    private static Set<Integer> validate(Collection<Integer> indices, int size, String name) {
        Set<Integer> result = new HashSet<>(indices);

        for (int index : result) {
            if (index < 0 || index >= size) {
                throw new IllegalArgumentException(
                        "Нет " + name + " с номером " + (index + 1));
            }
        }

        return result;
    }

    public static List<Integer> parseNumbers(String text, int size) {
        List<Integer> result = new ArrayList<>();

        for (String part : text.split("[,;\\s]+")) {
            if (part.isEmpty()) {
                continue;
            }

            if (!part.matches("\\d{1,9}(-\\d{1,9})?")) {
                throw new IllegalArgumentException("Непонятный номер: " + part);
            }

            String[] bounds = part.split("-");
            int from = Integer.parseInt(bounds[0]);
            int to = Integer.parseInt(bounds[bounds.length - 1]);

            if (from < 1 || to > size || from > to) {
                throw new IllegalArgumentException(
                        "Номера должны быть от 1 до " + size + ": " + part);
            }

            for (int i = from; i <= to; i++) {
                result.add(i - 1);
            }
        }

        return result;
    }
}

