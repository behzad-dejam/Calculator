import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.math.BigDecimal;

public class UI {

    private  VBox root;
    private  Label lblExpression = new Label();
    private  Label lblResult = new Label("0");
    private  TextArea historyArea = new TextArea();
    private  Label lblProgress = new Label("0%");

    private  StringBuilder currentExpression = new StringBuilder();
    private  Logic logic = new Logic();
    private  Memory memory = new Memory();
    private  History history = new History();

    public UI() {
        root = new VBox(10);
        root.setPadding(new Insets(10));

        lblExpression.setFont(Font.font(18));
        lblResult.setFont(Font.font(24));
        lblResult.setStyle("-fx-text-fill: darkblue;");
        lblResult.setWrapText(true);

        lblProgress.setFont(Font.font(14));
        lblProgress.setStyle("-fx-text-fill: green;");

        ScrollPane resultScroll = new ScrollPane(lblResult);
        resultScroll.setFitToWidth(true);
        resultScroll.setPrefHeight(100);

        VBox displayBox = new VBox(5, lblExpression, resultScroll, lblProgress);

        GridPane grid = new GridPane();
        grid.setHgap(5);
        grid.setVgap(5);

        String[][] buttons = {
                {"7","8","9","/","MC"},
                {"4","5","6","*","M+"},
                {"1","2","3","-","M-"},
                {"0",".","(",")","MR"},
                {"C","=","+","^","!"},
                {"Back","Clear History"}
        };

        for (int i=0;i<buttons.length;i++){
            for (int j=0;j<buttons[i].length;j++){
                Button btn = new Button(buttons[i][j]);
                btn.setFont(Font.font(20));
                btn.setMinSize(50,50);
                btn.setOnAction(e -> handleButton(btn.getText()));
                grid.add(btn,j,i);
            }
        }

        historyArea.setEditable(false);
        historyArea.setWrapText(true);
        ScrollPane scrollPane = new ScrollPane(historyArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(150);

        root.getChildren().addAll(displayBox, grid, scrollPane);
    }

    public VBox getRoot() {
        return root;
    }

    private void handleButton(String text) {
        switch(text){
            case "=" -> {
                if(currentExpression.length() == 0) return;

                String expr = currentExpression.toString();
                evaluateWithTimeline(expr);
            }
            case "C" -> {
                currentExpression.setLength(0);
                lblExpression.setText("");
                lblResult.setText("0");
            }
            case "MC" -> memory.clear();
            case "MR" -> {
                currentExpression.append(memory.recall());
                lblExpression.setText(currentExpression.toString());
            }
            case "M+" -> memory.add(new BigDecimal(lblResult.getText()));
            case "M-" -> memory.subtract(new BigDecimal(lblResult.getText()));
            case "Clear History" -> {
                history.clear();
                historyArea.clear();
            }
            case "Back" -> {
                if(currentExpression.length()>0){
                    currentExpression.deleteCharAt(currentExpression.length()-1);
                    lblExpression.setText(currentExpression.toString());
                }
            }
            default -> {
                currentExpression.append(text);
                lblExpression.setText(currentExpression.toString());
            }
        }
    }


    private void evaluateWithTimeline(String ex) {
        ex = ex.replaceAll("\\s+", "");

        lblProgress.setText("0%");

        int steps = 100;
        final int[] currentStep = {0};
        BigDecimal[] finalResult = {BigDecimal.ZERO};

        Timeline timeline = new Timeline(); // Timeline جدید هر بار
        timeline.setCycleCount(steps);

        String finalExpr = ex;
        KeyFrame frame = new KeyFrame(Duration.millis(20), e -> {
            currentStep[0]++;
            int percent = (currentStep[0] * 100) / steps;
            lblProgress.setText(percent + "%");

            if(currentStep[0] == steps){
                finalResult[0] = logic.evaluate(finalExpr);
                lblResult.setText(logic.formatResult(finalResult[0]));
                lblProgress.setText("");
                history.addEntry(currentExpression + " = " + logic.formatResult(finalResult[0]));
                historyArea.setText(history.getAll());
            }
        });

        timeline.getKeyFrames().add(frame);
        timeline.play();
    }
    }
