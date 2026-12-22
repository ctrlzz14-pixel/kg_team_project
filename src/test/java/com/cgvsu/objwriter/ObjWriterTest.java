package com.cgvsu.objwriter;

import com.cgvsu.objreader.ObjReader;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ObjWriterTest {

    private void проверкаСохранение(String source) {
        assertEquals(source, ObjWriter.toObjString(ObjReader.read(source)));
    }

    @Test
    public void сохраняетВсеФорматыПолигонов() {
        String base = "v 0.0 0.0 0.0\nv 1.0 0.0 0.0\nv 0.0 1.5 0.0\n";

        проверкаСохранение(base + "f 1 2 3\n");
        проверкаСохранение(base + "vt 0.0 1.0\nf 1/1 2/1 3/1\n");
        проверкаСохранение(base + "vn 0.0 0.0 1.0\nf 1//1 2//1 3//1\n");
        проверкаСохранение(base + "vt 0.0 1.0\nvn 0.0 0.0 1.0\nf 1/1/1 2/1/1 3/1/1\n");
    }
}
