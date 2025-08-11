package top.zcraft.lrctool.Tools.LyricSplitter;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import top.zcraft.lrctool.MainGUI;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

import static top.zcraft.lrctool.MainGUI.playAnimation;
import static top.zcraft.lrctool.MainGUI.stage;

public class LyricSplitter{
    public static final char SPACE_CHAR = '-';

    public VBox vBox = new VBox();
    Tab tab = new Tab();

    public Tab getNew(){
        try {
            vBox = FXMLLoader.load(LyricSplitter.class.getResource("LyricSplitter.fxml"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        tab.setText("逐词歌词生成");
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

    public static String[] split(String source, int length, String leftChar, String rightChar){
        String[] words = source.split(" ");
        ArrayList<String> output = new ArrayList<>();

        if(words.length == 1 && words[0].trim().equals("")){
            return new String[]{""};
        }

        for (int i = 0; i < words.length; i++) {
            //具体实现在selectWord方法里
            output.add(selectWord(words,i,leftChar,rightChar,length));
        }

        return output.toArray(new String[]{});
    }

    public static String selectWord(String[] words,int index,String left, String right , int maxLength){
        if(index < 0 || index > words.length - 1){
            throw new IllegalArgumentException("Index out of range:" + index + " for " + 0 + "~" + words.length);
        }

        StringBuilder sb = new StringBuilder(" ");

        int centerIndex = 0;

        for (int i = 0; i < words.length; i++) {
            String current = words[i];
            //如果是选中的词，则在左右两边加上包裹的符号
            if(i == index){
                current = left + current + right;
            }
            //根据位置决定是否空格
            if(i == 0){
                sb.append(current);
            }else{
                sb.append(" ").append(current);
            }


            //获取中心的索引，方便下面的操作
            if(i == index) {
                centerIndex = (int) (sb.length() - Math.ceil((double)current.length() / 2));
            }
        }
        sb.append(" ");
        String output = getSubString(sb.toString(), (int) (centerIndex - Math.floor((double)maxLength / 2)), (int) (centerIndex + Math.floor((double)maxLength / 2)));
        //由于可能会超出范围，所以做一次验证
        if(output.length() > maxLength){
            output = output.substring(1);
        }

        return output;
    }
    
    //与String自带的subString()不同，此方法会自动补全空格
    public static String getSubString(String source, int left, int right){
        StringBuilder sb = new StringBuilder(source);
        //如果需求长度超出上限，则补空格
        if(right > sb.length() - 1){
            while (right - sb.length() >= 0) {
                sb.append(SPACE_CHAR);
            }
        }
        //如果需求长度超出下限，则补空格
        if(left < 0){
            int leftTmp = left;
            for (int i = 0; i < -left; i++) {
                sb.insert(0,SPACE_CHAR);
                leftTmp ++;
                right ++;
            }
            left = leftTmp;
        }
        return sb.substring(left,right + 1);
    }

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
}
