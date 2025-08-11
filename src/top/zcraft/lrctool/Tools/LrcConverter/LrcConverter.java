package top.zcraft.lrctool.Tools.LrcConverter;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.*;

import static top.zcraft.lrctool.MainGUI.playAnimation;
import static top.zcraft.lrctool.MainGUI.stage;

public class LrcConverter {
    public VBox vBox = new VBox();
    Tab tab = new Tab();

    public Tab getNew(){
        try {
            vBox = FXMLLoader.load(LrcConverter.class.getResource("LrcConverter.fxml"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        tab.setText("Lrc转txt");
        tab.setContent(vBox);
        tab.setOnSelectionChanged(event -> {
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    playAnimation(vBox.getChildren().get(0),0,-100,0.2);
                    playAnimation(vBox.getChildren().get(1),0,-100,0.2);
                    playAnimation(vBox.getChildren().get(2), -500, 0, 0.2);
                    playAnimation(vBox.getChildren().get(3), 0, +100, 0.2);
                }
            });

        });
        return tab;
    }

    public static String[] convert(String[] input){
        String[] out = new String[input.length];
        for (int i = 0; i < input.length; i++) {
            out[i] = convertLine(input[i]);
        }
        return out;
    }

    public static String convertLine(String input){
        String tmp = input.substring(input.indexOf(']') + 1);
        return tmp;
    }

    public Button LTT_selectOutputFile;
    public Button LTT_selectInputFile;
    public Button LTT_startButton;
    public TextField LTT_outputPath;
    public TextField LTT_inputPath;
    public HBox LTT_outputFilePane;
    public HBox LTT_inputFilePane;
    public Label LTT_title;
    public Label LTT_info;
    public VBox LTT_content;
    public Separator LTT_separator;
    public Tab LTT_tab;

    File LTT_inputFile;
    File LTT_outputFile;


    public void LTT_selectInputFileButtonClicked() {
        FileChooser inputChooser = new FileChooser();
        inputChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("LRC歌词", "*.lrc"));

        LTT_inputFile = inputChooser.showOpenDialog(stage);

        if (LTT_inputFile == null) {
            return;
        }
        LTT_inputPath.setText(LTT_inputFile.getAbsolutePath());
    }

    public void LTT_selectOutputFileButtonClicked() {
        FileChooser outputChooser = new FileChooser();
        outputChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("文本文档", "*.txt"), new FileChooser.ExtensionFilter("所有文件", "*.*"));
        if (LTT_inputFile != null) {
            outputChooser.setInitialFileName(LTT_inputFile.getName().substring(0, LTT_inputFile.getName().lastIndexOf(".")));
        }
        LTT_outputFile = outputChooser.showSaveDialog(stage);

        if (LTT_outputFile == null) {
            return;
        }
        LTT_outputPath.setText(LTT_outputFile.getAbsolutePath());
    }

    public void LTT_startButtonClicked() {
        if (LTT_outputFile == null || LTT_inputFile == null) {
            new Alert(Alert.AlertType.ERROR, "请选择输入文件和输出目录!").show();
            return;
        }

        LTT_startButton.setDisable(true);
        try {
            BufferedReader br = new BufferedReader(new FileReader(LTT_inputFile));
            BufferedWriter bw = new BufferedWriter(new FileWriter(LTT_outputFile));

            LTT_outputFile.createNewFile();

            String line;
            while ((line = br.readLine()) != null) {
                bw.write(LrcConverter.convertLine(line));
                bw.newLine();
            }

            bw.close();
            br.close();

            new Alert(Alert.AlertType.INFORMATION, "已完成!").show();
            LTT_startButton.setDisable(false);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "找不到文件!").show();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "发生错误!").show();
        } catch (NumberFormatException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "最大长度输入有误!").show();
        }

    }

    public void LTT_selectionChanged() {
        if (LTT_tab.isSelected()) {
            playAnimation(LTT_title, 0, -100, 0.2);
            playAnimation(LTT_info, 0, -100, 0.2);
            playAnimation(LTT_separator, -500, 0, 0.2);
            playAnimation(LTT_content, 0, +100, 0.2);
        }
    }
}


