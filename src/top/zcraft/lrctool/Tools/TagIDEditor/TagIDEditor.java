package top.zcraft.lrctool.Tools.TagIDEditor;

import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import top.zcraft.lrctool.Tools.LyricSplitter.LyricSplitter;

import java.io.*;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;

import static top.zcraft.lrctool.MainGUI.playAnimation;
import static top.zcraft.lrctool.MainGUI.stage;

public class TagIDEditor {
    public VBox vBox = new VBox();
    Tab tab = new Tab();

    public Tab getNew(){
        try {
            vBox = FXMLLoader.load(TagIDEditor.class.getResource("TagIDEditor.fxml"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        tab.setText("标识标签编辑器");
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

    public static void write(ArrayList<String> strings, File file){
        StringBuilder contentText = new StringBuilder("即将在文件\n  " + file.getAbsolutePath() + "输出以下内容，请确认：");
        for (int i = 0; i < strings.size(); i++) {
            contentText.append("\n" + strings.get(i));
        }

        Alert a = new Alert(Alert.AlertType.INFORMATION,contentText.toString(), ButtonType.APPLY,ButtonType.CANCEL);
        a.show();
        a.setOnHiding(new EventHandler<DialogEvent>() {
            @Override
            public void handle(DialogEvent event) {
                if(!a.getResult().getButtonData().isCancelButton()){
                    try {
                        File tmp = File.createTempFile(String.valueOf(new Random().nextInt()),".tmp");

                        BufferedWriter tmpBW = new BufferedWriter(new FileWriter(tmp));
                        BufferedReader tmpBR = new BufferedReader(new FileReader(file));

                        String TMPInputLine;
                        while((TMPInputLine = tmpBR.readLine()) != null){
                            tmpBW.write(TMPInputLine);
                            tmpBW.newLine();
                        }

                        System.out.println(tmp.getAbsolutePath());

                        tmpBR.close();
                        tmpBW.close();

                        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
                        BufferedReader br = new BufferedReader(new FileReader(tmp));
                        for (int i = 0; i < strings.size(); i++) {
                            bw.write(strings.get(i));
                            bw.newLine();
                        }
                        String inputLine;
                        while((inputLine = br.readLine()) != null){
                            if(inputLine.startsWith("[ti:") || inputLine.startsWith("[al:") || inputLine.startsWith("[ar:")
                                    || inputLine.startsWith("by") || inputLine.startsWith("[offset:") || inputLine.startsWith("[:]")){
                                continue;
                            }else{
                                bw.write(inputLine);
                                bw.newLine();
                            }
                        }

                        br.close();
                        bw.close();
                        tmp.delete();

                        new Alert(Alert.AlertType.INFORMATION,"成功").show();
                    } catch (IOException e) {
                        new Alert(Alert.AlertType.ERROR,"出现错误！\n" + e).show();
                        e.printStackTrace();
                    }
                }
            }
        });
    }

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

}
