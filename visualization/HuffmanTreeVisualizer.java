/**
 * HuffmanTreeVisualizer.java
 * JavaFX step-by-step visualization of Adaptive Huffman encoding.
 *
 * COMPILE & RUN:
 *   javac --module-path /path/to/javafx-sdk/lib \
 *         --add-modules javafx.controls \
 *         *.java
 *
 *   java  --module-path /path/to/javafx-sdk/lib \
 *         --add-modules javafx.controls \
 *         AdaptiveHuffman --visualize
 */

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HuffmanTreeVisualizer extends Application {

    // ── Layout constants ──────────────────────────────────────────────────────
    private static final double NODE_RADIUS      = 26;
    private static final double VERT_SPACING     = 100;
    private static final double TOP_PADDING      = 55;
    private static final double MIN_LEAF_SPACING = 75;
    private static final double ANIM_MS          = 500;

    // ── Color palette (dark theme) ────────────────────────────────────────────
    private static final Color C_NYT      = Color.web("#F97316"); // orange  - NYT node
    private static final Color C_SYMBOL   = Color.web("#3B82F6"); // blue    - symbol leaf
    private static final Color C_INTERNAL = Color.web("#475569"); // slate   - internal node
    private static final Color C_ROOT     = Color.web("#FBBF24"); // gold    - root node  ← NEW
    private static final Color C_SWAP_A   = Color.web("#EF4444"); // red     - swap source
    private static final Color C_SWAP_B   = Color.web("#A855F7"); // purple  - swap target
    private static final Color C_EDGE     = Color.web("#475569");
    private static final Color C_EDGE_HL  = Color.web("#FBBF24");
    private static final Color C_TEXT     = Color.web("#F8FAFC");
    private static final Color C_DIM      = Color.web("#94A3B8");
    private static final Color C_STREAM   = Color.web("#34D399");
    private static final Color C_ACCENT   = Color.web("#38BDF8");
    private static final Color C_BG       = Color.web("#0F172A");

    // ── Application state ─────────────────────────────────────────────────────
    private static String staticInput = "ABCCCAAAA";

    private String  inputText;
    private int     charIndex = 0;
    private Encoder encoder;
    private boolean animating = false;
    private boolean autoPlay  = false;

    // Swap pair captured before encode() runs (null = no swap this step)
    private Node pendingSwapA = null;
    private Node pendingSwapB = null;

    // NYT split: the old-NYT node (before insert) for split animation
    private boolean pendingNytSplit = false;
    private Node    splitNytNode    = null;   // the node that WAS the NYT before insert

    // Auto-play speed (ms between steps). Controlled by slider.
    private double autoPlayDelayMs = 800;

    // ── UI references ─────────────────────────────────────────────────────────
    private Pane      treePane;
    private Label     streamLabel;
    private Label     charLabel;
    private Label     statusLabel;
    private Label     statsLabel;
    private Button    nextBtn;
    private Button    autoBtn;
    private TextField inputField;
    private Slider    speedSlider;

    // Per-render maps rebuilt on every redrawTree() call
    private final Map<Node, Circle>   circleMap = new HashMap<>();
    private final Map<Node, double[]> posMap    = new HashMap<>();

    // ── Static entry point called from AdaptiveHuffman.java ──────────────────
    public static void launch(String text) {
        staticInput = text;
        Application.launch(HuffmanTreeVisualizer.class);
    }

    // ── JavaFX lifecycle ──────────────────────────────────────────────────────
    @Override
    public void start(Stage stage) {
        inputText = staticInput;
        encoder   = new Encoder();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0F172A;");
        root.setTop(buildTopPanel());
        root.setBottom(buildBottomPanel());

        treePane = new Pane();
        treePane.setStyle("-fx-background-color: #0F172A;");
        treePane.setPrefSize(1100, 520);

        ScrollPane scroll = new ScrollPane(treePane);
        // Fix white background: set BOTH the scroll pane style AND the viewport fill
        scroll.setStyle(
                "-fx-background-color: #0F172A;"
                + "-fx-background: #0F172A;"
                + "-fx-border-color: transparent;"
                + "-fx-control-inner-background: #0F172A;");
        scroll.setPannable(true);
        scroll.setFitToHeight(false);
        scroll.setFitToWidth(false);

        // Force viewport background via scene CSS after scene is built
        scroll.viewportBoundsProperty().addListener((obs, o, n) -> {
            if (scroll.lookup(".viewport") != null)
                scroll.lookup(".viewport").setStyle("-fx-background-color: #0F172A;");
        });

        root.setCenter(scroll);

        Scene scene = new Scene(root, 1160, 740, C_BG);
        // Apply global dark viewport CSS so the ScrollPane viewport is always dark
        scene.getStylesheets().add(
            "data:text/css,.scroll-pane > .viewport { -fx-background-color: #0F172A; }"
                + ".scroll-pane { -fx-background-color: #0F172A; -fx-background: #0F172A; }"
                + ".scroll-bar:horizontal .track,.scroll-bar:vertical .track {"
                + "  -fx-background-color:#1E293B; }"
                + ".scroll-bar:horizontal .thumb,.scroll-bar:vertical .thumb {"
                + "  -fx-background-color:#334155;-fx-background-radius:4; }"
                + ".scroll-bar .increment-button,.scroll-bar .decrement-button {"
                + "  -fx-background-color:#1E293B; }"
        );

        redrawTree(null, null);

        stage.setScene(scene);
        stage.setTitle("Adaptive Huffman — Visualizer");
        stage.show();

        // Force viewport colour once shown
        scroll.applyCss();
        scroll.layout();
        if (scroll.lookup(".viewport") != null)
            scroll.lookup(".viewport").setStyle("-fx-background-color: #0F172A;");
    }

    // ── Panel builders ────────────────────────────────────────────────────────

    private VBox buildTopPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(12, 20, 10, 20));
        panel.setStyle("-fx-background-color: #1E293B;"
                + "-fx-border-color: #334155; -fx-border-width: 0 0 1 0;");

        Label title = mkLabel("Adaptive Huffman — Step Visualizer",
                17, FontWeight.BOLD, C_ACCENT);

        // Input row
        Label inputLbl = mkLabel("Input:", 12, FontWeight.NORMAL, C_DIM);
        inputField = new TextField(inputText);
        inputField.setStyle(
                "-fx-background-color:#0F172A;-fx-text-fill:#F8FAFC;"
                + "-fx-border-color:#334155;-fx-border-radius:4;"
                + "-fx-background-radius:4;-fx-font-family:Monospace;-fx-font-size:13;");
        inputField.setPrefWidth(340);
        Button loadBtn = mkBtn("Load", "#334155", "#F8FAFC");
        loadBtn.setOnAction(e -> loadNewInput());
        HBox inputRow = mkHBox(8, inputLbl, inputField, loadBtn);

        charLabel = mkLabel("Ready — press  ▶ Next to begin",
                12, FontWeight.NORMAL, C_DIM);

        Label streamLbl = mkLabel("Stream: ", 11, FontWeight.NORMAL, C_DIM);
        streamLabel = mkLabel("", 12, FontWeight.NORMAL, C_STREAM);
        streamLabel.setWrapText(true);
        streamLabel.setMaxWidth(950);
        HBox streamRow = mkHBox(6, streamLbl, streamLabel);

        panel.getChildren().addAll(title, inputRow, charLabel, streamRow);
        return panel;
    }

    private VBox buildBottomPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10, 20, 12, 20));
        panel.setStyle("-fx-background-color: #1E293B;"
                + "-fx-border-color: #334155; -fx-border-width: 1 0 0 0;");

        nextBtn = mkBtn("▶  Next Character", "#2563EB", "#FFFFFF");
        nextBtn.setFont(Font.font("Monospace", FontWeight.BOLD, 13));
        nextBtn.setPrefWidth(195);
        nextBtn.setOnAction(e -> stepForward());

        autoBtn = mkBtn("⏩  Auto Play", "#334155", "#F8FAFC");
        autoBtn.setPrefWidth(145);
        autoBtn.setOnAction(e -> toggleAutoPlay());

        Button resetBtn = mkBtn("↺  Reset", "#334155", "#F8FAFC");
        resetBtn.setOnAction(e -> loadNewInput());

        // ── Speed slider ───────────────────────────────────────────────────
        Label speedLbl = mkLabel("Speed:", 11, FontWeight.NORMAL, C_DIM);
        speedSlider = new Slider(100, 2000, autoPlayDelayMs);
        speedSlider.setShowTickMarks(false);
        speedSlider.setShowTickLabels(false);
        speedSlider.setPrefWidth(130);
        speedSlider.setStyle(
                "-fx-control-inner-background:#0F172A;"
                + "-fx-accent:#38BDF8;");
        // Invert: left = fast (low delay), right = slow (high delay)
        // Display label as "Fast" / "Slow"
        Label fasterLbl = mkLabel("Fast", 10, FontWeight.NORMAL, C_DIM);
        Label slowerLbl = mkLabel("Slow", 10, FontWeight.NORMAL, C_DIM);
        speedSlider.valueProperty().addListener((obs, oldV, newV) ->
                autoPlayDelayMs = newV.doubleValue());
        // Invert slider visually: left = fast
        speedSlider.setRotate(180); // flip so left is fast (small delay)

        HBox speedRow = mkHBox(6, speedLbl, fasterLbl, speedSlider, slowerLbl);

        HBox controls = mkHBox(10, nextBtn, autoBtn, resetBtn, speedRow);

        // Legend — add Root entry
        HBox legend = mkHBox(16,
                legendDot(C_NYT,      "NYT"),
                legendDot(C_SYMBOL,   "Symbol leaf"),
                legendDot(C_INTERNAL, "Internal"),
                legendDot(C_ROOT,     "Root"),
                legendDot(C_SWAP_A,   "Swap A"),
                legendDot(C_SWAP_B,   "Swap B"));

        statusLabel = mkLabel("", 12, FontWeight.NORMAL, C_DIM);
        statsLabel  = mkLabel("", 12, FontWeight.NORMAL, C_STREAM);
        HBox info   = mkHBox(28, statusLabel, statsLabel);

        panel.getChildren().addAll(controls, legend, info);
        return panel;
    }

    // ── Core step logic ───────────────────────────────────────────────────────

    private void loadNewInput() {
        String txt = inputField.getText().trim();
        String alphabet = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        for (char c : txt.toCharArray()) {
            if (alphabet.indexOf(c) == -1) {
                statusLabel.setText("Unsupported char '" + c
                        + "'. Allowed: space, a-z, A-Z.");
                return;
            }
        }
        inputText       = txt;
        charIndex       = 0;
        encoder         = new Encoder();
        pendingSwapA    = null;
        pendingSwapB    = null;
        pendingNytSplit = false;
        splitNytNode    = null;
        autoPlay        = false;
        autoBtn.setText("⏩  Auto Play");
        nextBtn.setDisable(false);
        streamLabel.setText("");
        charLabel.setText("Ready — press  ▶ Next to begin");
        statusLabel.setText("");
        statsLabel.setText("");
        redrawTree(null, null);
    }

    private void stepForward() {
        if (charIndex >= inputText.length() || animating) return;

        char ch = inputText.charAt(charIndex++);

        // ── Decide what kind of step this is ─────────────────────────────────
        pendingSwapA    = null;
        pendingSwapB    = null;
        pendingNytSplit = false;
        splitNytNode    = null;

        boolean isNew = !encoder.tree.isExist(ch);

        if (isNew) {
            // New symbol: the NYT will split → animate that
            pendingNytSplit = true;
            splitNytNode    = encoder.tree.getNYT();  // capture BEFORE insert
        } else {
            // Existing symbol: detect swap before encode() mutates the tree
            // checkSwap may return either a symbol node OR an internal node
            Node sym  = encoder.tree.getNodebySymbol(ch);
            Node cand = encoder.tree.checkSwap(sym);
            if (cand != null) {
                pendingSwapA = sym;
                pendingSwapB = cand;
            }
        }

        // Run the actual encoding step
        encoder.encode(ch);

        // ── Update info strip ─────────────────────────────────────────────────
        String stream = encoder.getEncodedString();
        streamLabel.setText(stream);

        int origBits = charIndex * 8;
        int compBits = stream.length();
        statsLabel.setText(String.format(
                "Original: %d bits  |  Compressed: %d bits  |  Ratio: %.1f%%",
                origBits, compBits, (double) compBits / origBits * 100.0));

        charLabel.setText(String.format(
                "Step %d / %d  —  encoded  '%c'",
                charIndex, inputText.length(), ch));

        if (charIndex >= inputText.length()) {
            nextBtn.setDisable(true);
            autoPlay = false;
            autoBtn.setText("⏩  Auto Play");
            statusLabel.setText("✓ Done. All characters encoded.");
        }

        // ── Choose animation ──────────────────────────────────────────────────
        if (pendingSwapA != null) {
            animateSwap(pendingSwapA, pendingSwapB);
        } else if (pendingNytSplit && splitNytNode != null) {
            animateNytSplit(splitNytNode);
        } else {
            redrawTree(null, null);
            scheduleNextAutoStep();
        }
    }

    // ── Swap animation  (works for ANY two nodes: symbol↔symbol, symbol↔internal) ──

    /**
     * Visually slides the two circles from their OLD positions (captured before
     * encode() ran) to each other's position, then commits a clean redraw.
     */
    private void animateSwap(Node a, Node b) {
        double[] pA = posMap.get(a);
        double[] pB = posMap.get(b);

        if (pA == null || pB == null) {
            redrawTree(a, b);
            scheduleNextAutoStep();
            return;
        }

        String typeA = a.isNYT ? "NYT" : (a.isLeaf() ? "symbol '" + a.symbol + "'" : "internal #" + a.nodeNumber);
        String typeB = b.isNYT ? "NYT" : (b.isLeaf() ? "symbol '" + b.symbol + "'" : "internal #" + b.nodeNumber);

        animating = true;
        nextBtn.setDisable(true);
        statusLabel.setText("↔  Swapping " + typeA + " (#" + a.nodeNumber
                + ")  ↔  " + typeB + " (#" + b.nodeNumber + ")");

        Circle cA = circleMap.get(a);
        Circle cB = circleMap.get(b);

        // Highlight colors before motion
        if (cA != null) cA.setFill(C_SWAP_A);
        if (cB != null) cB.setFill(C_SWAP_B);

        PauseTransition pause = new PauseTransition(Duration.millis(280));
        pause.setOnFinished(ev -> {
            List<javafx.animation.Animation> anims = new ArrayList<>();

            if (cA != null) {
                TranslateTransition tA =
                        new TranslateTransition(Duration.millis(ANIM_MS), cA);
                tA.setByX(pB[0] - pA[0]);
                tA.setByY(pB[1] - pA[1]);
                anims.add(tA);
            }
            if (cB != null) {
                TranslateTransition tB =
                        new TranslateTransition(Duration.millis(ANIM_MS), cB);
                tB.setByX(pA[0] - pB[0]);
                tB.setByY(pA[1] - pB[1]);
                anims.add(tB);
            }

            ParallelTransition pt = new ParallelTransition(
                    anims.toArray(new javafx.animation.Animation[0]));

            pt.setOnFinished(done -> {
                redrawTree(a, b);
                PauseTransition hold = new PauseTransition(Duration.millis(500));
                hold.setOnFinished(h -> {
                    redrawTree(null, null);
                    finishAnim();
                });
                hold.play();
            });
            pt.play();
        });
        pause.play();
    }

    // ── NYT-split animation ────────────────────────────────────────────────────

    /**
     * Animates the NYT node "splitting" into new-NYT (left) + new symbol (right).
     * Strategy:
     *   1. Flash the old NYT orange-bright for 250 ms.
     *   2. Redraw the post-insert tree, but with the two newly born children
     *      starting at scale 0 and fading/scaling in over ANIM_MS ms.
     */
    private void animateNytSplit(Node oldNyt) {
        // The old NYT position (before redraw)
        double[] pOld = posMap.get(oldNyt);

        animating = true;
        nextBtn.setDisable(true);
        statusLabel.setText("✦  NYT splits → new NYT  +  new symbol node");

        // Phase 1: flash the current NYT node bright
        Circle cNYT = circleMap.get(oldNyt);
        if (cNYT != null) {
            ScaleTransition pulse = new ScaleTransition(Duration.millis(200), cNYT);
            pulse.setToX(1.4); pulse.setToY(1.4);
            ScaleTransition shrink = new ScaleTransition(Duration.millis(150), cNYT);
            shrink.setToX(1.0); shrink.setToY(1.0);
            SequentialTransition flash = new SequentialTransition(pulse, shrink);
            flash.setOnFinished(ev -> doNytSplitPhase2(oldNyt, pOld));
            flash.play();
        } else {
            doNytSplitPhase2(oldNyt, pOld);
        }
    }

    private void doNytSplitPhase2(Node oldNyt, double[] pOld) {
        // After insert(), oldNyt is now an internal node.
        // Its children are: left = new NYT, right = new symbol node.
        Node newNyt = oldNyt.left;
        Node newSym = oldNyt.right;

        // Redraw the tree in post-insert state
        redrawTree(null, null);

        // Now animate the two new children fading in from the parent's position
        Circle cNewNyt = (newNyt != null) ? circleMap.get(newNyt) : null;
        Circle cNewSym = (newSym != null) ? circleMap.get(newSym) : null;

        if (pOld == null || (cNewNyt == null && cNewSym == null)) {
            finishAnim();
            return;
        }

        double[] pNN  = (newNyt != null) ? posMap.get(newNyt) : null;
        double[] pNSy = (newSym != null) ? posMap.get(newSym) : null;

        List<javafx.animation.Animation> anims = new ArrayList<>();

        // Start both children at scale 0 at the parent position, then grow + translate
        for (int i = 0; i < 2; i++) {
            Circle c = (i == 0) ? cNewNyt : cNewSym;
            double[] pTarget = (i == 0) ? pNN : pNSy;
            if (c == null || pTarget == null) continue;

            // Begin tiny and at the old NYT position
            c.setScaleX(0.1); c.setScaleY(0.1);
            c.setOpacity(0);
            // Translate from pOld → pTarget
            double dx = pOld[0] - pTarget[0];
            double dy = pOld[1] - pTarget[1];
            c.setTranslateX(dx); c.setTranslateY(dy);

            TranslateTransition tt = new TranslateTransition(Duration.millis(ANIM_MS), c);
            tt.setToX(0); tt.setToY(0);

            ScaleTransition st = new ScaleTransition(Duration.millis(ANIM_MS), c);
            st.setToX(1.0); st.setToY(1.0);

            FadeTransition ft = new FadeTransition(Duration.millis(ANIM_MS), c);
            ft.setToValue(1.0);

            anims.add(new ParallelTransition(c, tt, st, ft));
        }

        if (anims.isEmpty()) { finishAnim(); return; }

        ParallelTransition allIn = new ParallelTransition(
                anims.toArray(new javafx.animation.Animation[0]));
        allIn.setOnFinished(done -> {
            redrawTree(null, null); // clean final
            finishAnim();
        });
        allIn.play();
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void finishAnim() {
        animating = false;
        statusLabel.setText("");
        if (charIndex < inputText.length()) nextBtn.setDisable(false);
        scheduleNextAutoStep();
    }

    private void scheduleNextAutoStep() {
        if (!autoPlay || charIndex >= inputText.length()) return;
        PauseTransition delay = new PauseTransition(Duration.millis(autoPlayDelayMs));
        delay.setOnFinished(e -> {
            if (autoPlay && !animating && charIndex < inputText.length())
                stepForward();
        });
        delay.play();
    }

    private void toggleAutoPlay() {
        autoPlay = !autoPlay;
        if (autoPlay) {
            autoBtn.setText("⏸  Pause");
            if (!animating && charIndex < inputText.length())
                scheduleNextAutoStep();
        } else {
            autoBtn.setText("⏩  Auto Play");
        }
    }

    // ── Tree layout & drawing ─────────────────────────────────────────────────

    /** Count leaf nodes in subtree. A leaf has both children null. */
    private int countLeaves(Node n) {
        if (n == null) return 0;
        if (n.left == null && n.right == null) return 1;
        return countLeaves(n.left) + countLeaves(n.right);
    }

    /** Recursively place every node in [lo, hi] horizontal slot. */
    private void assignPositions(Node n, int depth, double lo, double hi) {
        if (n == null) return;
        double mid = (lo + hi) / 2.0;
        posMap.put(n, new double[]{mid, TOP_PADDING + depth * VERT_SPACING});

        int lv = countLeaves(n.left);
        int rv = countLeaves(n.right);
        int tv = lv + rv;
        if (tv == 0) return;

        double lw = (hi - lo) * lv / (double) tv;
        assignPositions(n.left,  depth + 1, lo,      lo + lw);
        assignPositions(n.right, depth + 1, lo + lw, hi);
    }

    /** Clear canvas, recompute layout, draw edges then nodes. */
    private void redrawTree(Node swapA, Node swapB) {
        treePane.getChildren().clear();
        circleMap.clear();
        posMap.clear();

        Node root = encoder.tree.root;
        if (root == null) return;

        int leaves = Math.max(countLeaves(root), 1);
        double pw  = Math.max(1100, leaves * MIN_LEAF_SPACING + 120);
        double ph  = Math.max(520,  TOP_PADDING + treeDepth(root) * VERT_SPACING + 80);
        treePane.setPrefWidth(pw);
        treePane.setPrefHeight(ph);

        assignPositions(root, 0, 50, pw - 50);

        drawEdges(root, swapA, swapB);
        drawNodes(root, swapA, swapB, root);
    }

    private void drawEdges(Node n, Node swapA, Node swapB) {
        if (n == null) return;
        double[] p = posMap.get(n);
        if (p == null) return;

        for (int side = 0; side < 2; side++) {
            Node child = (side == 0) ? n.left : n.right;
            if (child == null) continue;
            double[] cp = posMap.get(child);
            if (cp == null) continue;

            boolean hl = (child == swapA || child == swapB
                    || n == swapA || n == swapB);
            Line edge = new Line(p[0], p[1], cp[0], cp[1]);
            edge.setStroke(hl ? C_EDGE_HL : C_EDGE);
            edge.setStrokeWidth(hl ? 2.2 : 1.3);
            treePane.getChildren().add(edge);

            // Bit label at edge midpoint
            String bit = (side == 0) ? "0" : "1";
            double mx = (p[0] + cp[0]) / 2.0 + (side == 0 ? -9 : 9);
            double my = (p[1] + cp[1]) / 2.0 - 3;
            Text bl = new Text(mx, my, bit);
            bl.setFont(Font.font("Monospace", 10));
            bl.setFill(hl ? C_EDGE_HL : C_DIM);
            treePane.getChildren().add(bl);

            drawEdges(child, swapA, swapB);
        }
    }

    private void drawNodes(Node n, Node swapA, Node swapB, Node rootNode) {
        if (n == null) return;
        double[] p = posMap.get(n);
        if (p == null) return;
        double x = p[0], y = p[1];

        boolean isRoot = (n == rootNode);

        Color fill;
        if      (n == swapA)   fill = C_SWAP_A;
        else if (n == swapB)   fill = C_SWAP_B;
        else if (n.isNYT)      fill = C_NYT;
        else if (isRoot)       fill = C_ROOT;       // root gets gold BEFORE leaf/internal check
        else if (n.isLeaf())   fill = C_SYMBOL;
        else                   fill = C_INTERNAL;

        // Soft glow ring
        Circle glow = new Circle(x, y, NODE_RADIUS + 4,
                fill.deriveColor(0, 1, 0.5, 0.25));
        treePane.getChildren().add(glow);

        // Main circle
        Circle circle = new Circle(x, y, NODE_RADIUS, fill);
        circle.setStroke(fill.brighter().brighter());
        circle.setStrokeWidth(isRoot ? 2.4 : 1.4);
        circleMap.put(n, circle);
        treePane.getChildren().add(circle);

        // Root crown indicator (small ★ above the root)
        if (isRoot) {
            Text crown = new Text("★");
            crown.setFont(Font.font("Monospace", FontWeight.BOLD, 11));
            crown.setFill(C_ROOT);
            crown.setX(x - crown.getLayoutBounds().getWidth() / 2.0);
            crown.setY(y - NODE_RADIUS - 6);
            treePane.getChildren().add(crown);
        }

        // Node-number badge (tiny, above-right)
        Text num = new Text(x + 15, y - 15, "#" + n.nodeNumber);
        num.setFont(Font.font("Monospace", 9));
        num.setFill(C_DIM);
        treePane.getChildren().add(num);

        // Centre line 1: symbol or "NYT" (blank for internal nodes)
        String symStr = n.isNYT ? "NYT"
                : (n.isLeaf() ? String.valueOf(n.symbol) : "");
        Text symTxt = new Text(symStr);
        symTxt.setFont(Font.font("Monospace", FontWeight.BOLD,
                n.isNYT ? 10 : 14));
        symTxt.setFill(C_TEXT);
        symTxt.setX(x - symTxt.getLayoutBounds().getWidth() / 2.0);
        symTxt.setY(y + 3);
        treePane.getChildren().add(symTxt);

        // Centre line 2: count (smaller, dimmer)
        Text cntTxt = new Text(String.valueOf(n.count));
        cntTxt.setFont(Font.font("Monospace", 10));
        cntTxt.setFill(C_TEXT.deriveColor(0, 1, 1, 0.68));
        cntTxt.setX(x - cntTxt.getLayoutBounds().getWidth() / 2.0);
        cntTxt.setY(y + 17);
        treePane.getChildren().add(cntTxt);

        // Hover tooltip: full node details
        Tooltip tip = new Tooltip(String.format(
                "Symbol  : %s%n"
                + "Code    : %s%n"
                + "Count   : %d%n"
                + "Node #  : %d%n"
                + "IsNYT   : %b%n"
                + "IsRoot  : %b",
                n.isNYT ? "NYT"
                        : (n.isLeaf() ? String.valueOf(n.symbol) : "(internal)"),
                n.code.isEmpty() ? "(root)" : n.code,
                n.count, n.nodeNumber, n.isNYT, isRoot));
        tip.setStyle("-fx-font-family: Monospace; -fx-font-size: 12;");
        Tooltip.install(circle, tip);

        drawNodes(n.left,  swapA, swapB, rootNode);
        drawNodes(n.right, swapA, swapB, rootNode);
    }

    private int treeDepth(Node n) {
        if (n == null) return 0;
        return 1 + Math.max(treeDepth(n.left), treeDepth(n.right));
    }

    // ── Small UI helpers ──────────────────────────────────────────────────────

    private Label mkLabel(String txt, int sz, FontWeight w, Color c) {
        Label l = new Label(txt);
        l.setFont(Font.font("Monospace", w, sz));
        l.setTextFill(c);
        return l;
    }

    private Button mkBtn(String txt, String bg, String fg) {
        Button b = new Button(txt);
        String s = "-fx-background-color:" + bg + ";-fx-text-fill:" + fg
                + ";-fx-background-radius:6;-fx-cursor:hand;"
                + "-fx-padding:6 14 6 14;-fx-font-family:Monospace;-fx-font-size:13;";
        b.setStyle(s);
        b.setOnMouseEntered(e -> b.setStyle(s + "-fx-opacity:0.82;"));
        b.setOnMouseExited(e  -> b.setStyle(s));
        return b;
    }

    private HBox mkHBox(double sp, javafx.scene.Node... ch) {
        HBox h = new HBox(sp, ch);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private HBox legendDot(Color color, String label) {
        Circle dot = new Circle(6, color);
        Label  lbl = mkLabel(label, 11, FontWeight.NORMAL, C_DIM);
        HBox   box = new HBox(5, dot, lbl);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }
}
