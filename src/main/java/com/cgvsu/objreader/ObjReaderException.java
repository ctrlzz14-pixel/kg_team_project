package com.cgvsu.objreader;

public class ObjReaderException extends RuntimeException {
    public ObjReaderException(String errorMessage, int lineNumber) {
        super("Ошибка в OBJ-файле, строка " + lineNumber + ". " + errorMessage);
    }

    public ObjReaderException(String errorMessage) {
        super("Ошибка в OBJ-файле. " + errorMessage);
    }
}