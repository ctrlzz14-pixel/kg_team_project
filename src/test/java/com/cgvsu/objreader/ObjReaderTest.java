
package com.cgvsu.objreader;

import com.cgvsu.model.Model;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ObjReaderTest {

    private static final String TRIANGLE =
            "v 0 0 0\nv 1 0 0\nv 0 1 0\n";

    @Test
    public void Полигон() {
        Model model = ObjReader.read(
                TRIANGLE + "vt 0 0\nvn 0 0 1\nf 1/1/1 2/1/1 3/1/1"
        );

        assertEquals(List.of(0, 1, 2), model.polygons.get(0).getVertexIndices());
        assertEquals(List.of(0, 0, 0), model.polygons.get(0).getTextureVertexIndices());
        assertEquals(List.of(0, 0, 0), model.polygons.get(0).getNormalIndices());
    }

    @Test
    public void ОтрицательныеИндексы() {
        Model model = ObjReader.read(
                "# comment\n" + TRIANGLE + "  f -3 -2 -1 # face"
        );

        assertEquals(List.of(0, 1, 2), model.polygons.get(0).getVertexIndices());
    }

    @Test
    public void СтрокаОшибки() {
        ObjReaderException e = assertThrows(
                ObjReaderException.class,
                () -> ObjReader.read("v 0 0 0\n\nv 1 a 0")
        );

        assertTrue(e.getMessage().contains("строка 3"));
    }

    @Test
    public void ОшибкиВФайле() {
        assertThrows(ObjReaderException.class, () -> ObjReader.read(""));
        assertThrows(ObjReaderException.class, () -> ObjReader.read("v 1 2"));
        assertThrows(ObjReaderException.class, () -> ObjReader.read("v NaN 0 0"));
        assertThrows(ObjReaderException.class, () -> ObjReader.read(TRIANGLE + "f 1 2"));
        assertThrows(ObjReaderException.class, () -> ObjReader.read(TRIANGLE + "f 1 2 9"));
        assertThrows(ObjReaderException.class, () -> ObjReader.read(TRIANGLE + "f 0 1 2"));
    }
}
