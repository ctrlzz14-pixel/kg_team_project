package com.cgvsu;

import com.cgvsu.ui.Dialogs;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class Simple3DViewer extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(
                        getClass().getResource("fxml/gui.fxml")
                )
        );

        Parent root = loader.load();

        GuiController controller = loader.getController();

        stage.setTitle("Simple3DViewer");
        stage.setScene(new Scene(root, 1280, 760));
        stage.setMinWidth(900);
        stage.setMinHeight(600);

        controller.applyTheme();

        Thread.currentThread().setUncaughtExceptionHandler(
                (thread, error) -> {
                    error.printStackTrace();

                    Dialogs.error(
                            stage,
                            "Что-то пошло не так",
                            String.valueOf(error.getMessage())
                    );
                }
        );

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
