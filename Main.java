package algoProject3;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class Main extends Application {

    private final Graph graph = new Graph();

    private TextField fileField;
    private TextField sourceField;
    private TextField destField;

    private RadioButton rbDistance;
    private RadioButton rbTime;
    private RadioButton rbBoth;

    private TextArea outputArea;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Mini GPS — Dijkstra");

        Label title = new Label("Mini GPS");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Multi-criteria shortest path (Distance / Time / Both)");
        subtitle.getStyleClass().add("app-subtitle");

        VBox header = new VBox(4, title, subtitle);
        header.setPadding(new Insets(0, 0, 8, 0));

        Label fileLbl = new Label("Graph File");
        fileLbl.getStyleClass().add("field-label");

        fileField = new TextField();
        fileField.setPromptText("Choose a .txt file");
        fileField.getStyleClass().add("soft-field");

        Button browseBtn = new Button("Browse");
        browseBtn.getStyleClass().add("btn-soft");
        browseBtn.setOnAction(e -> pickFile(stage));

        Button loadBtn = new Button("Load");
        loadBtn.getStyleClass().add("btn-primary");
        loadBtn.setOnAction(e -> loadGraph());

        HBox fileRow = new HBox(10, fileField, browseBtn, loadBtn);
        fileRow.setAlignment(Pos.CENTER_LEFT);

        VBox fileBlock = new VBox(6, fileLbl, fileRow);

        Label srcLbl = new Label("Source");
        srcLbl.getStyleClass().add("field-label");

        sourceField = new TextField();
        sourceField.setPromptText("e.g., 3050");
        sourceField.getStyleClass().add("soft-field");
        sourceField.setPrefWidth(220);

        Label dstLbl = new Label("Destination");
        dstLbl.getStyleClass().add("field-label");

        destField = new TextField();
        destField.setPromptText("e.g., 4030");
        destField.getStyleClass().add("soft-field");
        destField.setPrefWidth(220);

        VBox srcBox = new VBox(6, srcLbl, sourceField);
        VBox dstBox = new VBox(6, dstLbl, destField);

        HBox inputRow = new HBox(14, srcBox, dstBox);
        inputRow.setAlignment(Pos.CENTER_LEFT);

        Label critLbl = new Label("Criteria");
        critLbl.getStyleClass().add("field-label");

        rbDistance = new RadioButton("Shortest Distance");
        rbTime = new RadioButton("Least Time");
        rbBoth = new RadioButton("Both");

        ToggleGroup tg = new ToggleGroup();
        rbDistance.setToggleGroup(tg);
        rbTime.setToggleGroup(tg);
        rbBoth.setToggleGroup(tg);
        rbDistance.setSelected(true);

        HBox critRow = new HBox(16, rbDistance, rbTime, rbBoth);
        critRow.setAlignment(Pos.CENTER_LEFT);

        VBox critBlock = new VBox(6, critLbl, critRow);

        Button computeBtn = new Button("Compute Path");
        computeBtn.getStyleClass().add("btn-primary");
        computeBtn.setOnAction(e -> compute());

        Button clearBtn = new Button("Clear");
        clearBtn.getStyleClass().add("btn-soft");
        clearBtn.setOnAction(e -> {
            outputArea.clear();
            setStatus("Ready.", false);
        });

        HBox actions = new HBox(10, computeBtn, clearBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        Label outLbl = new Label("Result");
        outLbl.getStyleClass().add("field-label");

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.getStyleClass().add("soft-area");

        statusLabel = new Label("Ready.");
        statusLabel.getStyleClass().add("status");

        VBox outputBlock = new VBox(6, outLbl, outputArea, statusLabel);

        VBox card = new VBox(14,
                header,
                fileBlock,
                separator(),
                inputRow,
                critBlock,
                actions,
                separator(),
                outputBlock
        );
        card.getStyleClass().add("card");
        card.setPadding(new Insets(18));

        BorderPane root = new BorderPane(card);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("root");

        Scene scene = new Scene(root, 860, 560);

        // CSS load: try resource, then fallback to file in project root
        java.net.URL cssUrl = getClass().getResource("/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            File cssFile = new File("style.css");
            if (cssFile.exists()) {
                scene.getStylesheets().add(cssFile.toURI().toString());
            } else {
                System.out.println("WARNING: style.css not found (resource or file).");
            }
        }

        stage.setScene(scene);
        stage.show();
    }

    private Separator separator() {
        Separator s = new Separator();
        s.getStyleClass().add("soft-sep");
        return s;
    }

    private void pickFile(Stage stage) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose Graph File");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        File f = fc.showOpenDialog(stage);
        if (f != null) {
            fileField.setText(f.getAbsolutePath());
        }
    }

    private void loadGraph() {
        String path = safeTrim(fileField.getText());
        if (path.isEmpty()) {
            setStatus("Please choose a file first.", true);
            return;
        }

        try {
            graph.loadFromFile(path);

            // Auto-fill from header
            if (!graph.getDefaultSource().isEmpty()) {
                sourceField.setText(graph.getDefaultSource());
            }
            if (!graph.getDefaultDestination().isEmpty()) {
                destField.setText(graph.getDefaultDestination());
            }

            Criteria dc = graph.getDefaultCriteria();
            rbDistance.setSelected(dc == Criteria.DISTANCE);
            rbTime.setSelected(dc == Criteria.TIME);
            rbBoth.setSelected(dc == Criteria.BOTH);

            setStatus("Loaded successfully. Nodes: " + graph.getNodeCount(), false);
        } catch (Exception ex) {
            setStatus("Load failed: " + ex.getMessage(), true);
        }
    }

    private void compute() {
        if (graph.getNodeCount() == 0) {
            setStatus("Graph not loaded yet. Click Load.", true);
            return;
        }

        String src = safeTrim(sourceField.getText());
        String dst = safeTrim(destField.getText());
        if (src.isEmpty() || dst.isEmpty()) {
            setStatus("Fill Source and Destination.", true);
            return;
        }

        outputArea.clear();
        Criteria c = selectedCriteria();

        try {
            if (c == Criteria.BOTH) {
                PathResult byDist = Dijkstra.run(graph, src, dst, Criteria.DISTANCE);
                PathResult byTime = Dijkstra.run(graph, src, dst, Criteria.TIME);

                outputArea.appendText("== Shortest Distance ==\n");
                appendResult(byDist);

                outputArea.appendText("\n== Least Time ==\n");
                appendResult(byTime);
            } else {
                PathResult res = Dijkstra.run(graph, src, dst, c);
                appendResult(res);
            }

            setStatus("Done.", false);
        } catch (Exception ex) {
            setStatus("Compute failed: " + ex.getMessage(), true);
        }
    }

    private void appendResult(PathResult res) {
        outputArea.appendText("Path: " + res.getPathText() + "\n");

        if (Double.isInfinite(res.getTotalCost())) {
            outputArea.appendText("No reachable route.\n");
            return;
        }

        outputArea.appendText("Total Distance: " + format(res.getTotalDistance()) + " km\n");
        outputArea.appendText("Total Time: " + format(res.getTotalTime()) + " min\n");
    }

    private String format(double x) {
        if (Double.isInfinite(x)) return "INF";
        return String.format("%.2f", x);
    }

    private Criteria selectedCriteria() {
        if (rbBoth.isSelected()) return Criteria.BOTH;
        if (rbTime.isSelected()) return Criteria.TIME;
        return Criteria.DISTANCE;
    }

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private void setStatus(String msg, boolean error) {
        statusLabel.setText(msg);
        statusLabel.getStyleClass().removeAll("ok", "err");
        statusLabel.getStyleClass().add(error ? "err" : "ok");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
