package com.cgvsu;

import com.cgvsu.editing.ModelEditor;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objreader.ObjReaderException;
import com.cgvsu.objwriter.ObjWriter;
import com.cgvsu.render_engine.Camera;
import com.cgvsu.render_engine.ModelTransform;
import com.cgvsu.render_engine.Picker;
import com.cgvsu.render_engine.RenderEngine;
import com.cgvsu.scene.ModelScene;
import com.cgvsu.scene.SceneObject;
import com.cgvsu.ui.Dialogs;
import com.cgvsu.ui.Theme;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GuiController {

    private static final float TRANSLATION = 0.5F;
    private static final String MODE_OBJECT = "Ничего (только камера)";
    private static final String MODE_VERTEX = "Вершины";
    private static final String MODE_POLYGON = "Полигоны";

    @FXML private BorderPane root;
    @FXML private Pane viewport;
    @FXML private Canvas canvas;
    @FXML private ListView<SceneObject> modelList;
    @FXML private ChoiceBox<String> modeChoice;
    @FXML private CheckBox freeVerticesCheck;
    @FXML private ColorPicker modelColorPicker;
    @FXML private CheckMenuItem darkThemeMenuItem;
    @FXML private Label statusLabel;

    private final ModelScene scene = new ModelScene();

    private final Camera camera = new Camera(
            new Vector3f(0, 0, 100),
            new Vector3f(0, 0, 0),
            1.0F, 1, 0.01F, 100
    );

    private Theme theme = Theme.LIGHT;
    private double lastMouseX;
    private double lastMouseY;
    private boolean updatingList = false;
    private File textureFile;

    @FXML
    private void initialize() {
        canvas.widthProperty().bind(viewport.widthProperty());
        canvas.heightProperty().bind(viewport.heightProperty());

        modeChoice.getItems().addAll(
                MODE_OBJECT,
                MODE_VERTEX,
                MODE_POLYGON
        );
        modeChoice.setValue(MODE_OBJECT);

        modelList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        modelList.getSelectionModel().getSelectedItems().addListener(
                (ListChangeListener<SceneObject>) change -> {
                    if (!updatingList) {
                        scene.setActive(
                                modelList.getSelectionModel().getSelectedItems()
                        );
                        updateColorPicker();
                        updateStatus();
                    }
                }
        );

        initializeMouseControl();
        updateStatus();

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(15), event -> draw())
        );

        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    public void applyTheme() {
        root.getScene().getStylesheets().setAll(theme.stylesheetUrl());
    }

    private void draw() {
        int width = (int) canvas.getWidth();
        int height = (int) canvas.getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        GraphicsContext graphics = canvas.getGraphicsContext2D();

        graphics.setFill(theme.background);
        graphics.fillRect(0, 0, width, height);

        camera.setAspectRatio((float) width / height);

        for (SceneObject object : scene.getObjects()) {
            boolean isActive = scene.getActive().contains(object);

            graphics.setStroke(
                    object.getColor() != null
                            ? object.getColor()
                            : (isActive ? theme.activeWire : theme.inactiveWire)
            );
            graphics.setLineWidth(1);

            RenderEngine.render(
                    graphics,
                    camera,
                    object.getModel(),
                    width,
                    height
            );

            drawSelection(graphics, object, width, height);
        }
    }

    private void drawSelection(
            GraphicsContext graphics,
            SceneObject object,
            int width,
            int height
    ) {
        if (object.getSelectedVertices().isEmpty()
                && object.getSelectedPolygons().isEmpty()) {
            return;
        }

        Vector2f[] points = Picker.project(
                camera,
                object.getModel(),
                width,
                height
        );

        graphics.setStroke(theme.highlight);
        graphics.setFill(theme.highlight);
        graphics.setLineWidth(3);

        for (int index : object.getSelectedPolygons()) {
            List<Integer> vertices =
                    object.getModel().polygons.get(index).getVertexIndices();

            for (int i = 0; i < vertices.size(); i++) {
                Vector2f a = points[vertices.get(i)];
                Vector2f b = points[vertices.get((i + 1) % vertices.size())];

                if (a != null && b != null) {
                    graphics.strokeLine(a.x, a.y, b.x, b.y);
                }
            }
        }

        for (int index : object.getSelectedVertices()) {
            if (points[index] != null) {
                graphics.fillOval(
                        points[index].x - 4,
                        points[index].y - 4,
                        8,
                        8
                );
            }
        }
    }

    private void initializeMouseControl() {
        canvas.setOnMousePressed(event -> {
            lastMouseX = event.getX();
            lastMouseY = event.getY();
            canvas.requestFocus();
        });

        canvas.setOnMouseDragged(event -> {
            double dx = event.getX() - lastMouseX;
            double dy = event.getY() - lastMouseY;

            if (event.isPrimaryButtonDown()) {
                camera.rotate(dx, dy);
            } else if (event.isSecondaryButtonDown()) {
                camera.pan(dx, dy, canvas.getHeight());
            }

            lastMouseX = event.getX();
            lastMouseY = event.getY();
        });

        canvas.setOnMouseClicked(event -> {
            if (event.isStillSincePress()) {
                pick(event.getX(), event.getY());
            }
        });

        canvas.setOnScroll(event -> {
            camera.zoom(event.getDeltaY());
            event.consume();
        });
    }

    private void pick(double x, double y) {
        String mode = modeChoice.getValue();

        if (MODE_OBJECT.equals(mode)) {
            return;
        }

        int width = (int) canvas.getWidth();
        int height = (int) canvas.getHeight();

        for (SceneObject object : scene.getActive()) {
            boolean vertexMode = MODE_VERTEX.equals(mode);

            int index = vertexMode
                    ? Picker.pickVertex(
                    camera, object.getModel(), width, height, x, y
            )
                    : Picker.pickPolygon(
                    camera, object.getModel(), width, height, x, y
            );

            if (index >= 0) {
                Set<Integer> selection = vertexMode
                        ? object.getSelectedVertices()
                        : object.getSelectedPolygons();

                if (!selection.remove(index)) {
                    selection.add(index);
                }

                updateStatus();
                return;
            }
        }
    }

    @FXML
    private void onOpenModelMenuItemClick() {
        FileChooser fileChooser = createObjChooser("Открыть модели");
        List<File> files = fileChooser.showOpenMultipleDialog(window());

        if (files == null) {
            return;
        }

        for (File file : files) {
            openModel(file);
        }

        refreshList();
    }

    private void openModel(File file) {
        String header = "Не удалось открыть " + file.getName();

        try {
            String content = Files.readString(
                    file.toPath(),
                    StandardCharsets.ISO_8859_1
            );

            content = content.replace("\u00EF\u00BB\u00BF", "");

            scene.add(file.getName(), ObjReader.read(content));

        } catch (ObjReaderException e) {
            Dialogs.error(window(), header, e.getMessage());

        } catch (IOException e) {
            Dialogs.error(
                    window(),
                    header,
                    "Файл не читается. Проверьте, что он существует и доступен."
            );
        }
    }

    @FXML
    private void onSaveModelClick() {
        if (scene.getActive().size() != 1) {
            Dialogs.error(
                    window(),
                    "Нечего сохранять",
                    "Выберите в списке ровно одну модель."
            );
            return;
        }

        SceneObject object = scene.getActive().get(0);

        String original = "Исходную модель";
        String transformed = "С учётом трансформаций";

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
                transformed,
                transformed,
                original
        );

        dialog.setTitle("Сохранение модели");
        dialog.setHeaderText("Что сохранить?");
        dialog.initOwner(window());
        Dialogs.style(dialog.getDialogPane(), window());

        String choice = dialog.showAndWait().orElse(null);

        if (choice == null) {
            return;
        }

        FileChooser fileChooser = createObjChooser("Сохранить модель");
        fileChooser.setInitialFileName("model.obj");

        File file = fileChooser.showSaveDialog(window());

        if (file == null) {
            return;
        }

        if (!file.getName().toLowerCase().endsWith(".obj")) {
            file = new File(
                    file.getParentFile(),
                    file.getName() + ".obj"
            );
        }

        try {
            Model result = ModelTransform.prepareForSave(
                    object.getModel(),
                    transformed.equals(choice)
            );

            ObjWriter.write(result, file.toPath());

            statusLabel.setText(
                    "Сохранено: " + file.getAbsolutePath()
            );

        } catch (IllegalArgumentException e) {
            Dialogs.error(
                    window(),
                    "Не удалось сохранить",
                    "Масштаб не должен быть равен нулю."
            );

        } catch (IOException e) {
            Dialogs.error(
                    window(),
                    "Не удалось сохранить",
                    "Нет доступа к выбранной папке или файлу."
            );
        }
    }

    @FXML
    private void onModelColorChanged() {
        if (scene.getActive().isEmpty()) {
            Dialogs.error(
                    window(),
                    "Модель не выбрана",
                    "Сначала выберите одну или несколько моделей в списке."
            );
            modelColorPicker.setValue(Color.LIGHTGRAY);
            return;
        }

        Color selectedColor = modelColorPicker.getValue();

        for (SceneObject object : scene.getActive()) {
            object.setColor(selectedColor);
        }

        updateStatus();
    }

    @FXML
    private void onResetModelColorClick() {
        if (scene.getActive().isEmpty()) {
            Dialogs.error(
                    window(),
                    "Модель не выбрана",
                    "Сначала выберите одну или несколько моделей в списке."
            );
            return;
        }

        for (SceneObject object : scene.getActive()) {
            object.setColor(null);
        }

        modelColorPicker.setValue(Color.LIGHTGRAY);
        updateStatus();
    }

    private void updateColorPicker() {
        if (scene.getActive().size() == 1) {
            Color color = scene.getActive().get(0).getColor();
            modelColorPicker.setValue(
                    color == null ? Color.LIGHTGRAY : color
            );
        } else {
            modelColorPicker.setValue(Color.LIGHTGRAY);
        }
    }

    @FXML
    private void onRemoveModelClick() {
        scene.removeActive();
        refreshList();
    }

    @FXML
    private void onTransformModelClick() {
        if (scene.getActive().isEmpty()) {
            Dialogs.error(
                    window(),
                    "Модель не выбрана",
                    "Откройте модель или выберите её в списке."
            );
            return;
        }

        Model first = scene.getActive().get(0).getModel();

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Трансформации");
        dialog.setHeaderText(
                "Будут применены к выбранным моделям: "
                        + scene.getActive().size()
        );

        dialog.initOwner(window());

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        Dialogs.style(dialog.getDialogPane(), window());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        grid.add(new Label("X"), 1, 0);
        grid.add(new Label("Y"), 2, 0);
        grid.add(new Label("Z"), 3, 0);

        TextField[] scaleFields =
                createFields(grid, "Масштаб", first.scale, 1);

        TextField[] rotationFields =
                createFields(grid, "Поворот (°)", first.rotation, 2);

        TextField[] translationFields =
                createFields(grid, "Перенос", first.translation, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane()
                .lookupButton(ButtonType.OK)
                .addEventFilter(ActionEvent.ACTION, event -> {
                    try {
                        Vector3f scale = readVector(scaleFields);
                        Vector3f rotation = readVector(rotationFields);
                        Vector3f translation = readVector(translationFields);

                        for (SceneObject object : scene.getActive()) {
                            object.getModel().scale = scale;
                            object.getModel().rotation = rotation;
                            object.getModel().translation = translation;
                        }

                    } catch (NumberFormatException exception) {
                        event.consume();

                        Dialogs.error(
                                dialog.getDialogPane().getScene().getWindow(),
                                "Неверное значение",
                                "Во всех полях должны быть числа."
                        );
                    }
                });

        dialog.showAndWait();
    }

    @FXML
    private void onDeleteSelectedClick() {
        boolean deleted = false;

        for (SceneObject object : scene.getActive()) {
            if (object.getSelectedVertices().isEmpty()
                    && object.getSelectedPolygons().isEmpty()) {
                continue;
            }

            ModelEditor.removeSelected(
                    object.getModel(),
                    object.getSelectedVertices(),
                    object.getSelectedPolygons(),
                    freeVerticesCheck.isSelected()
            );

            object.clearSelection();
            deleted = true;
        }

        if (deleted) {
            updateStatus();
        } else {
            Dialogs.error(
                    window(),
                    "Ничего не выделено",
                    "Выберите режим «Вершины» или «Полигоны» и щёлкните по активной модели."
            );
        }
    }

    @FXML
    private void onDeleteByNumberClick() {
        if (scene.getActive().size() != 1) {
            Dialogs.error(
                    window(),
                    "Нужна одна модель",
                    "Выберите в списке ровно одну модель."
            );
            return;
        }

        SceneObject object = scene.getActive().get(0);
        Model model = object.getModel();

        ChoiceDialog<String> typeDialog = new ChoiceDialog<>(
                MODE_VERTEX,
                MODE_VERTEX,
                MODE_POLYGON
        );

        typeDialog.setTitle("Удаление");
        typeDialog.setHeaderText("Что удалить?");
        typeDialog.initOwner(window());
        Dialogs.style(typeDialog.getDialogPane(), window());

        String type = typeDialog.showAndWait().orElse(null);

        if (type == null) {
            return;
        }

        boolean vertices = MODE_VERTEX.equals(type);

        int size = vertices
                ? model.vertices.size()
                : model.polygons.size();

        TextInputDialog numbersDialog = new TextInputDialog();

        numbersDialog.setTitle("Удаление");
        numbersDialog.setHeaderText(
                "Номера от 1 до " + size + ", например: 1, 3, 5-8"
        );

        numbersDialog.initOwner(window());
        Dialogs.style(numbersDialog.getDialogPane(), window());

        String text = numbersDialog.showAndWait().orElse(null);

        if (text == null) {
            return;
        }

        try {
            List<Integer> numbers =
                    ModelEditor.parseNumbers(text, size);

            if (vertices) {
                ModelEditor.removeVertices(model, numbers);
            } else {
                ModelEditor.removePolygons(
                        model,
                        numbers,
                        freeVerticesCheck.isSelected()
                );
            }

            object.clearSelection();
            updateStatus();

        } catch (IllegalArgumentException e) {
            Dialogs.error(
                    window(),
                    "Не удалось удалить",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void onClearSelectionClick() {
        scene.getObjects().forEach(SceneObject::clearSelection);
        updateStatus();
    }

    @FXML
    private void onThemeChanged() {
        theme = darkThemeMenuItem.isSelected()
                ? Theme.DARK
                : Theme.LIGHT;

        applyTheme();
    }

    @FXML
    public void handleCameraForward(ActionEvent actionEvent) {
        camera.movePosition(new Vector3f(0, 0, -TRANSLATION));
    }

    @FXML
    public void handleCameraBackward(ActionEvent actionEvent) {
        camera.movePosition(new Vector3f(0, 0, TRANSLATION));
    }

    @FXML
    public void handleCameraLeft(ActionEvent actionEvent) {
        camera.movePosition(new Vector3f(TRANSLATION, 0, 0));
    }

    @FXML
    public void handleCameraRight(ActionEvent actionEvent) {
        camera.movePosition(new Vector3f(-TRANSLATION, 0, 0));
    }

    @FXML
    public void handleCameraUp(ActionEvent actionEvent) {
        camera.movePosition(new Vector3f(0, TRANSLATION, 0));
    }

    @FXML
    public void handleCameraDown(ActionEvent actionEvent) {
        camera.movePosition(new Vector3f(0, -TRANSLATION, 0));
    }

    private void refreshList() {
        List<SceneObject> active =
                new ArrayList<>(scene.getActive());

        updatingList = true;

        modelList.getItems().setAll(scene.getObjects());
        modelList.getSelectionModel().clearSelection();

        active.forEach(modelList.getSelectionModel()::select);

        updatingList = false;

        updateColorPicker();
        updateStatus();
    }

    private void updateStatus() {
        if (scene.getActive().isEmpty()) {
            statusLabel.setText(
                    scene.getObjects().isEmpty()
                            ? "Откройте модель: Файл → Открыть модели (Ctrl+O)"
                            : "Выберите модель в списке справа"
            );
            return;
        }

        int vertices = 0;
        int polygons = 0;
        int selected = 0;

        for (SceneObject object : scene.getActive()) {
            vertices += object.getModel().vertices.size();
            polygons += object.getModel().polygons.size();

            selected += object.getSelectedVertices().size()
                    + object.getSelectedPolygons().size();
        }

        statusLabel.setText(
                "Активных моделей: " + scene.getActive().size()
                        + ", вершин: " + vertices
                        + ", полигонов: " + polygons
                        + ", выделено: " + selected
        );
    }

    private FileChooser createObjChooser(String title) {
        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle(title);

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Модель (*.obj)",
                        "*.obj"
                )
        );

        return fileChooser;
    }

    private TextField[] createFields(
            GridPane grid,
            String name,
            Vector3f vector,
            int row
    ) {
        TextField[] fields = new TextField[3];

        float[] values = {
                vector.x,
                vector.y,
                vector.z
        };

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
        float value = Float.parseFloat(
                text.trim().replace(',', '.')
        );

        if (!Float.isFinite(value)) {
            throw new NumberFormatException();
        }

        return value;
    }

    private Window window() {
        return root.getScene().getWindow();
    }

    @FXML
    private void onLoadTextureClick() {
        if (scene.getActive().isEmpty()) {
            Dialogs.error(
                    window(),
                    "Модель не выбрана",
                    "Сначала выберите модель в списке справа."
            );
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выбрать текстуру");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Изображения (*.png, *.jpg, *.jpeg)",
                        "*.png",
                        "*.jpg",
                        "*.jpeg"
                )
        );

        File file = fileChooser.showOpenDialog(window());

        if (file == null) {
            return;
        }

        textureFile = file;

        statusLabel.setText(
                "Выбрана текстура: " + textureFile.getName()
        );
    }
}