package com.cgvsu.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.Region;
import javafx.stage.Window;

public class Dialogs {

    public static void error(Window owner, String header, String message) {
        Alert alert = new Alert(
                Alert.AlertType.ERROR,
                message,
                ButtonType.OK
        );

        alert.setTitle("Ошибка");
        alert.setHeaderText(header);

        style(alert.getDialogPane(), owner);
        alert.initOwner(owner);
        alert.showAndWait();
    }

    public static void style(DialogPane pane, Window owner) {
        pane.setMinHeight(Region.USE_PREF_SIZE);

        if (owner != null && owner.getScene() != null) {
            pane.getStylesheets().setAll(
                    owner.getScene().getStylesheets()
            );
        }
    }
}

