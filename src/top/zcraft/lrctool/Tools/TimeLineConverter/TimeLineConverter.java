package top.zcraft.lrctool.Tools.TimeLineConverter;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import top.zcraft.lrctool.Tools.TagIDEditor.TagIDEditor;

import java.io.File;
import java.io.IOException;

import static top.zcraft.lrctool.MainGUI.playAnimation;
import static top.zcraft.lrctool.MainGUI.stage;

public class TimeLineConverter {
    public VBox vBox = new VBox();
    Tab tab = new Tab();

    public Tab getNew(){
        try {
            vBox = FXMLLoader.load(TimeLineConverter.class.getResource("TimeLineConverter.fxml"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        tab.setText("时间轴转移");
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

    File inputFile;
    File outputFile;
    TableView editor;

    public void output(){

    }

    static class Lyric{
        public SimpleStringProperty time;
        public SimpleStringProperty string;

        public Lyric(String time,String string) {
            this.time = new SimpleStringProperty(time);
            this.string = new SimpleStringProperty(string);
        }

        public String getTime() {
            return time.get();
        }

        public SimpleStringProperty timeProperty() {
            return time;
        }

        public void setTime(String time) {
            this.time.set(time);
        }

        public String getString() {
            return string.get();
        }

        public SimpleStringProperty stringProperty() {
            return string;
        }

        public void setString(String string) {
            this.string.set(string);
        }
    }


    public Tab TLC_tab;
    public Label TLC_title;
    public Label TLC_info;
    public Separator TLC_separator;
    public VBox TLC_content;
    public Button TLC_selectOutputFile;
    public Button TLC_selectInputFile;
    public Button TLC_outputBtn;
    public TextField TLC_outputPath;
    public TextField TLC_inputPath;
    public Button TLC_insertBelow;
    public Button TLC_insertAbove;
    public TableView<String> TLC_editor;
    public Button TLC_deleteCurrent;

    File TLC_inputFile;
    File TLC_outputFile;
    ObservableList data = FXCollections.observableArrayList();
    TimeLineConverter tlc;

    public void TLC_selectionChanged() {
        if(TLC_tab.isSelected()) {
            playAnimation(TLC_title, -100, -100, 0.2);
            playAnimation(TLC_info, -100, -100, 0.2);
            playAnimation(TLC_separator, -100, 0, 0.2);
            playAnimation(TLC_content, -100, 100, 0.2);
        }
    }

    public void TLC_insertBelowOnAction() {

    }

    public void TLC_deleteCurrentOnAction() {
    }

    public void TLC_insertAboveOnAction() {
    }

    public void TLC_selectOutputFileButtonClicked() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Lrc歌词","*.lrc"));
        TLC_outputFile = fc.showSaveDialog(stage);

        if(TLC_inputFile != null && TLC_outputFile != null){
            tlc = new TimeLineConverter();
            tlc.inputFile = inputFile;
            tlc.outputFile = outputFile;
            tlc.editor = editor;
        }
    }

    public void TLC_selectInputFileButtonClicked() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Lrc歌词","*.lrc")
                , new FileChooser.ExtensionFilter("文本文档","*.txt"));
        TLC_inputFile = fc.showOpenDialog(stage);

        if(TLC_inputFile != null && TLC_outputFile != null){
            tlc = new TimeLineConverter();
            tlc.inputFile = inputFile;
            tlc.outputFile = outputFile;
            tlc.editor = editor;
        }
    }

    public void TLC_outputBtnOnAction() {
        tlc.output();
    }
}
