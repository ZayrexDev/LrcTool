import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;

public class MainGUI extends Application {

    public TextField WBW_leftCharTextField;
    public TextField WBW_rightCharTextField;
    public TextField WBW_maxLengthTextField;
    public Button WBW_selectInputFile;
    public TextField WBW_inputPath;
    public Button WBW_selectOutputFile;
    public TextField WBW_outputPath;
    public Button WBW_generateButton;
    public TextArea WBW_previewInput;
    public TextArea WBW_previewOutput;
    public HBox WBW_outputFilePane;
    public HBox WBW_inputFilePane;

    public Button LTT_selectOutputFile;
    public Button LTT_selectInputFile;
    public Button LTT_startButton;
    public TextField LTT_outputPath;
    public TextField LTT_inputPath;
    public HBox LTT_outputFilePane;
    public HBox LTT_inputFilePane;

    public Label About_version;
    public TextArea About_updateLog;

    static int maxLength = 20;
    static String leftChar = ">";
    static String rightChar = "<";

    public static void main(String[] args) {
        launch(args);
    }

    Stage stage = new Stage();

    @Override
    public void start(Stage ignored) {
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(getClass().getResource("top/zcraft/lrctool/MainGUI.fxml"));
        try {
            stage.setScene(new Scene(fxmlLoader.load()));
        } catch (IOException e) {
            e.printStackTrace();
        }

        stage.setTitle("LRC工具箱");

        stage.show();
    }

    File LTT_inputFile;
    File LTT_outputFile;

    public void LTT_selectInputFileButtonClicked(ActionEvent actionEvent) {
        FileChooser inputChooser = new FileChooser();
        inputChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("LRC歌词","*.lrc")
        );

        LTT_inputFile = inputChooser.showOpenDialog(stage);

        if(LTT_inputFile == null){
            return;
        }
        LTT_inputPath.setText(LTT_inputFile.getAbsolutePath());
    }

    public void LTT_selectOutputFileButtonClicked(ActionEvent actionEvent) {
        FileChooser outputChooser = new FileChooser();
        outputChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("文本文档","*.txt"),
                new FileChooser.ExtensionFilter("所有文件","*.*")
        );
        if(LTT_inputFile != null){
            outputChooser.setInitialFileName(LTT_inputFile.getName().substring(0,LTT_inputFile.getName().lastIndexOf(".")));
        }
        LTT_outputFile = outputChooser.showSaveDialog(stage);

        if(LTT_outputFile == null){
            return;
        }
        LTT_outputPath.setText(LTT_outputFile.getAbsolutePath());
    }

    public void LTT_startButtonClicked(ActionEvent actionEvent) {
        if(LTT_outputFile == null || LTT_inputFile == null){
            new Alert(Alert.AlertType.ERROR,"请选择输入文件和输出目录!").show();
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
            WBW_generateButton.setDisable(false);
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

    static String WBW_previewText = "";

    public void WBW_updatePreviewButtonClicked(ActionEvent actionEvent) {
        try {
            maxLength = Integer.parseInt(WBW_maxLengthTextField.getText());
        } catch (NumberFormatException e) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setContentText("最大长度输入有误!");
            a.setHeaderText("错误");
            a.show();
            return;
        }
        leftChar = WBW_leftCharTextField.getText();
        rightChar = WBW_rightCharTextField.getText();
        updatePreview();
        WBW_previewOutput.setText(WBW_previewText);
    }

    static String[] WBW_input = new String[]{"A dream wanders within a dream"};
    public static void updatePreview(){
        ArrayList<String> s = new ArrayList<>();
        for (int i = 0; i < WBW_input.length; i++) {
            String[] tmp = LyricSplitter.split(WBW_input[i], maxLength, leftChar, rightChar);
            s.addAll(Arrays.asList(tmp));
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.size(); i++) {
            sb.append(s.get(i)).append("\n");
        }

        WBW_previewText = sb.toString();
    }

    File WBW_inputFile;
    File WBW_outputFile;

    public void WBW_selectInputFileButtonClicked(ActionEvent actionEvent) {
        FileChooser inputChooser = new FileChooser();
        WBW_inputFile = inputChooser.showOpenDialog(stage);

        if(WBW_inputFile == null){
            return;
        }
        WBW_inputPath.setText(WBW_inputFile.getAbsolutePath());
    }

    public void WBW_selectOutputFileButtonClicked(ActionEvent actionEvent) {
        FileChooser outputChooser = new FileChooser();
        outputChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("文本文档","*.txt"),
                new FileChooser.ExtensionFilter("所有文件","*.*")
        );
        WBW_outputFile = outputChooser.showSaveDialog(stage);

        if(WBW_outputFile == null){
            return;
        }
        WBW_outputPath.setText(WBW_outputFile.getAbsolutePath());
    }

    public void WBW_generateButtonClicked(ActionEvent actionEvent) {
        if(WBW_outputFile == null || WBW_inputFile == null){
            new Alert(Alert.AlertType.ERROR,"请选择输入文件和输出目录!").show();
            return;
        }
        updatePreview();
        WBW_generateButton.setDisable(true);
        try {
            BufferedReader br = new BufferedReader(new FileReader(WBW_inputFile));
            BufferedWriter bw = new BufferedWriter(new FileWriter(WBW_outputFile));

            WBW_outputFile.createNewFile();

            String line;
            while ((line = br.readLine()) != null) {
                String[] current = LyricSplitter.split(
                        line,
                        Integer.parseInt(WBW_maxLengthTextField.getText()),
                        WBW_leftCharTextField.getText(),
                        WBW_rightCharTextField.getText());
                for (int i = 0; i < current.length; i++) {
                    bw.write(current[i]);
                    bw.newLine();
                }
            }

            bw.close();
            br.close();

            new Alert(Alert.AlertType.INFORMATION, "已完成!").show();
            WBW_generateButton.setDisable(false);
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

    Properties properties = new Properties();

    public void selectionChanged(Event event) {
        try {
            properties.load(this.getClass().getResourceAsStream("top/zcraft/lrctool/ProgramInfo.properties"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        About_version.setText(String.valueOf(properties.get("version")));
    }
}
