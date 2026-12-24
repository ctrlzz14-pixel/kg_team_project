package com.cgvsu.ui;

import javafx.scene.paint.Color;

public enum Theme {

    LIGHT("light.css", "#f4f6f8", "#8a94a0", "#1f2933", "#d9480f"),
    DARK("dark.css", "#1b1f24", "#5c6773", "#e6edf3", "#ffa94d");

    private final String stylesheet;
    public final Color background;
    public final Color inactiveWire;
    public final Color activeWire;
    public final Color highlight;

    Theme(String stylesheet, String background, String inactiveWire,
          String activeWire, String highlight) {
        this.stylesheet = stylesheet;
        this.background = Color.web(background);
        this.inactiveWire = Color.web(inactiveWire);
        this.activeWire = Color.web(activeWire);
        this.highlight = Color.web(highlight);
    }

    public String stylesheetUrl() {
        var resource = Theme.class.getResource("/com/cgvsu/css/" + stylesheet);

        if (resource == null) {
            throw new IllegalStateException(
                    "Не найден файл темы: /com/cgvsu/css/" + stylesheet
            );
        }

        return resource.toExternalForm();
    }
}
