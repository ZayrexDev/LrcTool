package top.zcraft.lrctool;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.util.*;

public class MainGUI extends Application {
    public TabPane mainPane;
    Stage stage = new Stage();

    Properties properties = new Properties();
    HashMap<Node, Boolean> isAnimationPlaying = new HashMap<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage ignored) {
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(getClass().getResource("MainGUI.fxml"));
        try {
            stage.setScene(new Scene(fxmlLoader.load()));
        } catch (IOException e) {
            e.printStackTrace();
        }

        stage.setTitle("LRC工具箱");

        stage.show();
    }

    /*
        以下为工具方法
     */

    public void playAnimation(Node node, double X_offset, double Y_offset, double speed) {
        if (isAnimationPlaying.get(node) == null || !isAnimationPlaying.get(node)) {
            isAnimationPlaying.put(node, true);
            new Thread(() -> {
                final double X_TARGET = node.getTranslateX();
                final double Y_TARGET = node.getTranslateY();

                node.setTranslateX(node.getTranslateX() + X_offset);
                node.setTranslateY(node.getTranslateY() + Y_offset);

                node.setOpacity(0.0);
                for (int i = 0; i < 100; i++) {
                    Platform.runLater(() -> {
                        node.setTranslateY(node.getTranslateY() + ((Y_TARGET - node.getTranslateY()) * speed));
                        node.setTranslateX(node.getTranslateX() + ((X_TARGET - node.getTranslateX()) * speed));
                        node.setOpacity(node.getOpacity() + Math.min(((1 - node.getOpacity())) * speed, 1.0));
                    });

                    if (Math.abs(node.getTranslateX() - X_TARGET) < 1 && Math.abs(node.getTranslateY() - Y_TARGET) < 1) {
                        node.setTranslateY(Y_TARGET);
                        node.setTranslateX(X_TARGET);
                        node.setOpacity(1.0);
                        break;
                    }
                    try {
                        Thread.sleep(20);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                isAnimationPlaying.put(node, false);
            }).start();
        }
    }


    /*
        以下为 Word-By-Word Lyric Generator (WBW)
     */

    public VBox WBW_content;
    public Label WBW_title;
    public Label WBW_info;
    public Separator WBW_separator;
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

    File WBW_inputFile;
    File WBW_outputFile;
    static int WBW_maxLength = 20;
    static String WBW_leftChar = ">";
    static String WBW_rightChar = "<";
    static String WBW_previewText = "";
    static String[] WBW_input = new String[]{"A dream wanders within a dream"};

    public static void WBW_updatePreview() {
        ArrayList<String> s = new ArrayList<>();
        for (String value : WBW_input) {
            String[] tmp = LyricSplitter.split(value, WBW_maxLength, WBW_leftChar, WBW_rightChar);
            s.addAll(Arrays.asList(tmp));
        }

        StringBuilder sb = new StringBuilder();
        for (String value : s) {
            sb.append(value).append("\n");
        }

        WBW_previewText = sb.toString();
    }

    public void WBW_updatePreviewButtonClicked() {
        try {
            WBW_maxLength = Integer.parseInt(WBW_maxLengthTextField.getText());
        } catch (NumberFormatException e) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setContentText("最大长度输入有误!");
            a.setHeaderText("错误");
            a.show();
            return;
        }
        WBW_leftChar = WBW_leftCharTextField.getText();
        WBW_rightChar = WBW_rightCharTextField.getText();
        WBW_updatePreview();
        WBW_previewOutput.setText(WBW_previewText);
    }

    public void WBW_selectInputFileButtonClicked() {
        FileChooser inputChooser = new FileChooser();
        WBW_inputFile = inputChooser.showOpenDialog(stage);

        if (WBW_inputFile == null) {
            return;
        }
        WBW_inputPath.setText(WBW_inputFile.getAbsolutePath());
    }

    public void WBW_selectOutputFileButtonClicked() {
        FileChooser outputChooser = new FileChooser();
        outputChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("文本文档", "*.txt"), new FileChooser.ExtensionFilter("所有文件", "*.*"));
        WBW_outputFile = outputChooser.showSaveDialog(stage);

        if (WBW_outputFile == null) {
            return;
        }
        WBW_outputPath.setText(WBW_outputFile.getAbsolutePath());
    }

    public void WBW_generateButtonClicked() {
        if (WBW_outputFile == null || WBW_inputFile == null) {
            new Alert(Alert.AlertType.ERROR, "请选择输入文件和输出目录!").show();
            return;
        }
        WBW_updatePreview();
        WBW_generateButton.setDisable(true);
        try {
            BufferedReader br = new BufferedReader(new FileReader(WBW_inputFile));
            BufferedWriter bw = new BufferedWriter(new FileWriter(WBW_outputFile));

            WBW_outputFile.createNewFile();

            String line;
            while ((line = br.readLine()) != null) {
                String[] current = LyricSplitter.split(line, Integer.parseInt(WBW_maxLengthTextField.getText()), WBW_leftCharTextField.getText(), WBW_rightCharTextField.getText());
                for (String s : current) {
                    bw.write(s);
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

    public void WBW_selectionChanged() {
        playAnimation(WBW_title,0,-100,0.2);
        playAnimation(WBW_info,0,-100,0.2);
        playAnimation(WBW_separator, -500, 0, 0.2);
        playAnimation(WBW_content, 0, +100, 0.2);
    }

    /*
        以下为 LyricToTxt (LTT)
     */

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


    public void LTT_selectionChanged() {
        if (LTT_tab.isSelected()) {
            playAnimation(LTT_title, 0, -100, 0.2);
            playAnimation(LTT_info, 0, -100, 0.2);
            playAnimation(LTT_separator, -500, 0, 0.2);
            playAnimation(LTT_content, 0, +100, 0.2);
        }
    }

    /*
        以下为 About
     */

    public Label About_title;
    public Label About_info;
    public Separator About_separator;
    public VBox About_content;
    public Label About_version;
    public TextArea About_updateLog;

    public void About_selectionChanged() {
        try {
            properties.load(this.getClass().getResourceAsStream("ProgramInfo.properties"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        playAnimation(About_title,0,-100,0.2);
        playAnimation(About_info,0,-100,0.2);
        playAnimation(About_separator, -500, 0, 0.2);
        playAnimation(About_content, 0, +100, 0.2);
    }

    /*
        以下为 Menu
     */

    public Label Menu_title;
    public Label Menu_info;
    public Label Menu_content;
    public Separator Menu_separator;

    public void Menu_selectionChanged() {
        playAnimation(Menu_title,-100,0,0.2);
        playAnimation(Menu_info,-100,0,0.2);
        playAnimation(Menu_separator,-100,0,0.2);
        playAnimation(Menu_content,-100,0,0.2);
    }

    /*
        以下为 ID-Tag Editor (IDTE)
     */

    public Tab IDTE_tab;
    public Label IDTE_title;
    public Label IDTE_info;
    public Separator IDTE_separator;
    public VBox IDTE_content;
    public TextField IDTE_pathTF;
    public Button IDTE_browseBtn;
    public VBox IDTE_detailPane;
    public TextField IDTE_ar;
    public TextField IDTE_ti;
    public TextField IDTE_al;
    public TextField IDTE_by;
    public TextField IDTE_offset;
    public Button IDTE_okBtn;

    File IDTE_inputFile;

    public void IDTE_selectionChanged(){
        playAnimation(IDTE_title,0,-100,0.2);
        playAnimation(IDTE_info,0,-100,0.2);
        playAnimation(IDTE_separator, -500, 0, 0.2);
        playAnimation(IDTE_content, 0, +100, 0.2);
    }

    public void IDTE_browseBtnOnAction() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Lrc歌词","*.lrc"));
        File file = fc.showOpenDialog(stage);
        if(file != null){
            IDTE_inputFile = file;
            IDTE_pathTF.setText(file.getAbsolutePath());
            IDTE_detailPane.setDisable(false);
            IDTE_okBtn.setDisable(false);
        }
    }

    public void IDTE_okBtnOnAction() {
        if(IDTE_inputFile == null){
            new Alert(Alert.AlertType.ERROR,"请选择文件!").show();
            return;
        }
        ArrayList<String> out = new ArrayList<>();
        if(!Objects.equals(IDTE_ti.getText(), "")){
            out.add("[ti:" + IDTE_ti.getText() + "]");
        }
        if(!Objects.equals(IDTE_al.getText(), "")){
            out.add("[al:" + IDTE_al.getText() + "]");
        }
        if(!Objects.equals(IDTE_ar.getText(), "")){
            out.add("[ar:" + IDTE_ar.getText() + "]");
        }
        if(!Objects.equals(IDTE_by.getText(), "")){
            out.add("[by:" + IDTE_by.getText() + "]");
        }
        if(!Objects.equals(IDTE_offset.getText(), "")){
            out.add("[offset:" + IDTE_offset.getText() + "]");
        }
        TagIDEditor.write(out,IDTE_inputFile);
    }

    /*
        以下为 TimeLine Converter (TLC)
     */

    public Tab TLC_tab;
    public Label TLC_title;
    public Label TLC_info;
    public Separator TLC_separator;
    public VBox TLC_content;

    public void TLC_selectionChanged() {
        if(TLC_tab.isSelected()) {
            playAnimation(TLC_title, -100, -100, 0.2);
            playAnimation(TLC_info, -100, -100, 0.2);
            playAnimation(TLC_separator, -100, 0, 0.2);
            playAnimation(TLC_content, -100, 100, 0.2);
        }
    }
}
