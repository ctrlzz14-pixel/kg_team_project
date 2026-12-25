package com.cgvsu;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objwriter.ObjWriter;
import com.cgvsu.render_engine.Camera;
import com.cgvsu.render_engine.CameraManager;
import com.cgvsu.render_engine.ModelTransform;
import com.cgvsu.render_engine.NormalCalculator;
import com.cgvsu.render_engine.RenderEngine;
import com.cgvsu.render_engine.Triangulator;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GuiController {
    final private float TRANSLATION = 0.5F;

    @FXML
    AnchorPane anchorPane;
    @FXML
    private Canvas canvas;
    @FXML
    private MenuItem transformMenuItem;
    @FXML
    private CheckMenuItem wireframeCheckBox;
    @FXML
    private CheckMenuItem textureCheckBox;
    @FXML
    private CheckMenuItem lightingCheckBox;

    private Image currentTexture = null;
    private Model mesh = null;

    private final CameraManager cameraManager = new CameraManager(
            new Camera(
                    new Vector3f(0, 0, 100),
                    new Vector3f(0, 0, 0),
                    1.0F, 1, 0.01F, 10000)
    );

    private Timeline timeline;
    private double lastMouseX;
    private double lastMouseY;

    @FXML
    private void initialize() {
        anchorPane.prefWidthProperty().addListener((ov, oldValue, newValue) -> canvas.setWidth(newValue.doubleValue()));
        anchorPane.prefHeightProperty().addListener((ov, oldValue, newValue) -> canvas.setHeight(newValue.doubleValue()));
        initializeMouseControl();
        timeline = new Timeline();
        timeline.setCycleCount(Animation.INDEFINITE);
        KeyFrame frame = new KeyFrame(Duration.millis(15), event -> {
            double width = canvas.getWidth();
            double height = canvas.getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            canvas.getGraphicsContext2D().clearRect(0, 0, width, height);
            Camera activeCamera = cameraManager.getActiveCamera();
            activeCamera.setAspectRatio((float) (width / height));
            if (mesh != null) {
                boolean drawWireframe = wireframeCheckBox == null || wireframeCheckBox.isSelected();
                boolean useTexture = textureCheckBox != null && textureCheckBox.isSelected();
                boolean useLighting = lightingCheckBox == null || lightingCheckBox.isSelected();

                RenderEngine.render(
                        canvas.getGraphicsContext2D(),
                        activeCamera,
                        mesh,
                        (int) width,
                        (int) height,
                        drawWireframe,
                        useTexture,
                        useLighting,
                        currentTexture
                );
            }
        });
        timeline.getKeyFrames().add(frame);
        timeline.play();
    }

    private void initializeMouseControl() {
        canvas.setOnMousePressed(event -> {
            lastMouseX = event.getX();
            lastMouseY = event.getY();
        });
        canvas.setOnMouseDragged(event -> {
            double dx = event.getX() - lastMouseX;
            double dy = event.getY() - lastMouseY;
            Camera activeCamera = cameraManager.getActiveCamera();
            if (event.isPrimaryButtonDown()) {
                activeCamera.rotate(dx, dy);
            } else if (event.isSecondaryButtonDown()) {
                activeCamera.pan(dx, dy, canvas.getHeight());
            }
            lastMouseX = event.getX();
            lastMouseY = event.getY();
        });
        canvas.setOnScroll(event -> {
            cameraManager.getActiveCamera().zoom(event.getDeltaY());
            event.consume();
        });
    }

    @FXML
    private void onAddCameraMenuItemClick() {
        cameraManager.addCamera();
        updateWindowTitle();
    }

    @FXML
    private void onRemoveCameraMenuItemClick() {
        if (!cameraManager.removeActiveCamera()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Камеры");
            alert.setHeaderText(null);
            alert.setContentText("Нельзя удалить единственную камеру.");
            alert.showAndWait();
            return;
        }
        updateWindowTitle();
    }

    @FXML
    private void onNextCameraMenuItemClick() {
        cameraManager.nextCamera();
        updateWindowTitle();
    }

    private void updateWindowTitle() {
        if (canvas != null && canvas.getScene() != null && canvas.getScene().getWindow() instanceof Stage stage) {
            stage.setTitle(String.format(
                    "Simple3DViewer — Камера %d из %d",
                    cameraManager.getActiveIndex() + 1,
                    cameraManager.getCameraCount()
            ));
        }
    }

    @FXML
    private void onOpenModelMenuItemClick() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Model (*.obj)", "*.obj"));
        fileChooser.setTitle("Load Model");
        File file = fileChooser.showOpenDialog((Stage) canvas.getScene().getWindow());
        if (file == null) {
            return;
        }
        Path fileName = Path.of(file.getAbsolutePath());
        try {
            String fileContent = Files.readString(fileName);
            mesh = ObjReader.read(fileContent);
            Triangulator.triangulate(mesh);
            NormalCalculator.recalculateNormals(mesh);
            transformMenuItem.setDisable(false);
        } catch (IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Failed to load model");
            alert.showAndWait();
        }
    }

    @FXML
    private void onLoadTextureMenuItemClick() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg")
        );
        fileChooser.setTitle("Load Texture");
        File file = fileChooser.showOpenDialog(canvas.getScene().getWindow());
        if (file == null) {
            return;
        }
        currentTexture = new Image(file.toURI().toString());
        if (textureCheckBox != null) {
            textureCheckBox.setSelected(true);
        }
    }

    @FXML
    private void onClearTextureMenuItemClick() {
        currentTexture = null;
    }

    @FXML
    private void onSaveModelMenuItemClick() {
        if (mesh == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Сохранение модели");
            alert.setHeaderText(null);
            alert.setContentText("Сначала загрузите модель.");
            alert.showAndWait();
            return;
        }
        ButtonType original = new ButtonType("Исходная модель");
        ButtonType transformed = new ButtonType("С преобразованиями");
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        dialog.setTitle("Сохранение модели");
        dialog.setHeaderText("Как сохранить модель?");
        dialog.getButtonTypes().setAll(original, transformed, ButtonType.CANCEL);
        ButtonType result = dialog.showAndWait().orElse(ButtonType.CANCEL);
        if (result == ButtonType.CANCEL) {
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить модель");
        fileChooser.setInitialFileName("model.obj");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("OBJ-файлы (*.obj)", "*.obj"));
        File file = fileChooser.showSaveDialog(canvas.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            Model modelToSave = ModelTransform.prepareForSave(mesh, result == transformed);
            ObjWriter.write(modelToSave, file.toPath());
        } catch (IOException | IllegalArgumentException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка сохранения");
            alert.setHeaderText("Не удалось сохранить модель");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void onTransformModelClick() {
        if (mesh == null) {
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Model transformation");
        dialog.initOwner(canvas.getScene().getWindow());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.add(new Label("X"), 1, 0);
        grid.add(new Label("Y"), 2, 0);
        grid.add(new Label("Z"), 3, 0);
        TextField[] scaleFields = createFields(grid, "Scale", mesh.scale, 1);
        TextField[] rotationFields = createFields(grid, "Rotation (°)", mesh.rotation, 2);
        TextField[] translationFields = createFields(grid, "Translation", mesh.translation, 3);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, event -> {
            try {
                Vector3f scale = readVector(scaleFields);
                Vector3f rotation = readVector(rotationFields);
                Vector3f translation = readVector(translationFields);
                mesh.scale = scale;
                mesh.rotation = rotation;
                mesh.translation = translation;
            } catch (NumberFormatException exception) {
                event.consume();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.initOwner(dialog.getDialogPane().getScene().getWindow());
                alert.setContentText("Enter valid numbers");
                alert.showAndWait();
            }
        });
        dialog.showAndWait();
    }
    private TextField[] createFields(GridPane grid, String name, Vector3f vector, int row) {
        TextField[] fields = new TextField[3];
        float[] values = {vector.x, vector.y, vector.z};
        grid.add(new Label(name), 0, row);
        for (int i = 0; i < 3; i++) {
            fields[i] = new TextField(Float.toString(values[i]));
            fields[i].setPrefWidth(80);
            grid.add(fields[i], i + 1, row);
        }
        return fields;
    }
    private Vector3f readVector(TextField[] fields) {
        return new Vector3f(
                parseValue(fields[0].getText()),
                parseValue(fields[1].getText()),
                parseValue(fields[2].getText())
        );
    }
    private float parseValue(String text) {
        float value = Float.parseFloat(text.trim().replace(',', '.'));
        if (!Float.isFinite(value)) {
            throw new NumberFormatException();
        }
        return value;
    }
    @FXML
    public void handleCameraForward(ActionEvent actionEvent) {
        cameraManager.getActiveCamera().movePosition(new Vector3f(0, 0, -TRANSLATION));
    }
    @FXML
    public void handleCameraBackward(ActionEvent actionEvent) {
        cameraManager.getActiveCamera().movePosition(new Vector3f(0, 0, TRANSLATION));
    }
    @FXML
    public void handleCameraLeft(ActionEvent actionEvent) {
        cameraManager.getActiveCamera().movePosition(new Vector3f(TRANSLATION, 0, 0));
    }
    @FXML
    public void handleCameraRight(ActionEvent actionEvent) {
        cameraManager.getActiveCamera().movePosition(new Vector3f(-TRANSLATION, 0, 0));
    }
    @FXML
    public void handleCameraUp(ActionEvent actionEvent) {
        cameraManager.getActiveCamera().movePosition(new Vector3f(0, TRANSLATION, 0));
    }
    @FXML
    public void handleCameraDown(ActionEvent actionEvent) {
        cameraManager.getActiveCamera().movePosition(new Vector3f(0, -TRANSLATION, 0));
    }
}