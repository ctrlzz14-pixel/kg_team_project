package com.cgvsu.objreader;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.ArrayList;
import java.util.List;

public class ObjReader {

    public static Model read(String fileContent) {
        Model model = new Model();
        List<Integer> faceLines = new ArrayList<>();
        String[] lines = fileContent.replace("\uFEFF", "").split("\\R");

        for (int i = 0; i < lines.length; i++) {
            int lineNumber = i + 1;
            String line = lines[i];

            int commentStart = line.indexOf('#');
            if (commentStart >= 0) {
                line = line.substring(0, commentStart);
            }

            line = line.trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] words = line.split("\\s+");

            switch (words[0]) {
                case "v" -> model.vertices.add(parseVector3(words, lineNumber));
                case "vt" -> model.textureVertices.add(parseVector2(words, lineNumber));
                case "vn" -> model.normals.add(parseVector3(words, lineNumber));
                case "f" -> {
                    model.polygons.add(parseFace(words, model, lineNumber));
                    faceLines.add(lineNumber);
                }
                default -> {
                }
            }
        }

        if (model.vertices.isEmpty()) {
            throw new ObjReaderException("В файле нет ни одной вершины.");
        }

        checkIndices(model, faceLines);
        return model;
    }

    private static Vector3f parseVector3(String[] words, int lineNumber) {
        if (words.length < 4) {
            throw new ObjReaderException("Нужно три координаты.", lineNumber);
        }

        return new Vector3f(
                parseFloat(words[1], lineNumber),
                parseFloat(words[2], lineNumber),
                parseFloat(words[3], lineNumber)
        );
    }

    private static Vector2f parseVector2(String[] words, int lineNumber) {
        if (words.length < 2) {
            throw new ObjReaderException("Нет текстурных координат.", lineNumber);
        }

        float u = parseFloat(words[1], lineNumber);
        float v = words.length > 2 ? parseFloat(words[2], lineNumber) : 0;

        return new Vector2f(u, v);
    }

    private static float parseFloat(String word, int lineNumber) {
        try {
            float value = Float.parseFloat(word);

            if (!Float.isFinite(value)) {
                throw new ObjReaderException("Недопустимое число: " + word, lineNumber);
            }

            return value;
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Не число: " + word, lineNumber);
        }
    }

    private static Polygon parseFace(String[] words, Model model, int lineNumber) {
        if (words.length < 4) {
            throw new ObjReaderException("В полигоне меньше трёх вершин.", lineNumber);
        }

        ArrayList<Integer> vertices = new ArrayList<>();
        ArrayList<Integer> textures = new ArrayList<>();
        ArrayList<Integer> normals = new ArrayList<>();

        for (int i = 1; i < words.length; i++) {
            String[] parts = words[i].split("/", -1);

            if (parts.length > 3) {
                throw new ObjReaderException("Неверный элемент полигона: " + words[i], lineNumber);
            }

            vertices.add(parseIndex(parts[0], model.vertices.size(), lineNumber));

            if (parts.length > 1 && !parts[1].isEmpty()) {
                textures.add(parseIndex(parts[1], model.textureVertices.size(), lineNumber));
            }

            if (parts.length > 2 && !parts[2].isEmpty()) {
                normals.add(parseIndex(parts[2], model.normals.size(), lineNumber));
            }
        }

        if ((!textures.isEmpty() && textures.size() != vertices.size())
                || (!normals.isEmpty() && normals.size() != vertices.size())) {
            throw new ObjReaderException("Вершины полигона записаны в разных форматах.", lineNumber);
        }

        Polygon polygon = new Polygon();
        polygon.getVertexIndices().addAll(vertices);
        polygon.getTextureVertexIndices().addAll(textures);
        polygon.getNormalIndices().addAll(normals);

        return polygon;
    }

    private static int parseIndex(String word, int currentSize, int lineNumber) {
        int index;

        try {
            index = Integer.parseInt(word);
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Не целое число: " + word, lineNumber);
        }

        if (index == 0) {
            throw new ObjReaderException("Индекс не может быть равен 0.", lineNumber);
        }

        int result = index > 0 ? index - 1 : currentSize + index;

        if (result < 0) {
            throw new ObjReaderException("Индекс вне диапазона: " + word, lineNumber);
        }

        return result;
    }

    private static void checkIndices(Model model, List<Integer> faceLines) {
        for (int i = 0; i < model.polygons.size(); i++) {
            Polygon polygon = model.polygons.get(i);
            int line = faceLines.get(i);

            checkRange(polygon.getVertexIndices(), model.vertices.size(), "вершины", line);
            checkRange(polygon.getTextureVertexIndices(), model.textureVertices.size(), "текстуры", line);
            checkRange(polygon.getNormalIndices(), model.normals.size(), "нормали", line);
        }
    }

    private static void checkRange(List<Integer> indices, int size, String name, int line) {
        for (int index : indices) {
            if (index >= size) {
                throw new ObjReaderException("Нет " + name + " с номером " + (index + 1) + ".", line);
            }
        }
    }
}