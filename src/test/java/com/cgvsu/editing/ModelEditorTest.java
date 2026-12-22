package com.cgvsu.editing;

import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ModelEditorTest {

    private Model квадрат() {
        return ObjReader.read(
                "v 0 0 0\n" +
                        "v 1 0 0\n" +
                        "v 1 1 0\n" +
                        "v 0 1 0\n" +
                        "f 1 2 3\n" +
                        "f 1 3 4"
        );
    }

    @Test
    public void удалениеВершиныУдаляетСвязанныеПолигоныИПеренумеровывает() {
        Model model = квадрат();

        ModelEditor.removeVertices(model, List.of(1));

        assertEquals(3, model.vertices.size());
        assertEquals(1, model.polygons.size());
        assertEquals(List.of(0, 1, 2),
                model.polygons.get(0).getVertexIndices());
    }

    @Test
    public void удалениеПолигонаМожетУдалитьСвободныеВершины() {
        Model model = квадрат();

        ModelEditor.removePolygons(model, List.of(0), true);

        assertEquals(3, model.vertices.size());
        assertEquals(List.of(0, 1, 2),
                model.polygons.get(0).getVertexIndices());

        Model other = квадрат();

        ModelEditor.removePolygons(other, List.of(0), false);

        assertEquals(4, other.vertices.size());
    }

    @Test
    public void удаляетОдновременноВыбранныйПолигонИВершину() {
        Model model = квадрат();

        ModelEditor.removeSelected(model, List.of(2), List.of(0), true);

        assertEquals(2, model.vertices.size());
        assertEquals(0, model.polygons.size());
    }

    @Test
    public void разбираетПользовательскийВвод() {
        assertEquals(List.of(0, 2, 3, 4),
                ModelEditor.parseNumbers("1, 3-5", 5));

        assertThrows(IllegalArgumentException.class,
                () -> ModelEditor.parseNumbers("6", 5));

        assertThrows(IllegalArgumentException.class,
                () -> ModelEditor.parseNumbers("abc", 5));
    }
}
