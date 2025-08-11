package top.zcraft.lrctool;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import top.zcraft.lrctool.Tools.LrcConverter.LrcConverter;
import top.zcraft.lrctool.Tools.LyricSplitter.LyricSplitter;
import top.zcraft.lrctool.Tools.TagIDEditor.TagIDEditor;
import top.zcraft.lrctool.Tools.TimeLineConverter.TimeLineConverter;

import java.io.*;
import java.sql.Time;
import java.util.*;

import static top.zcraft.lrctool.MainGUI.playAnimation;

public class MainGUI extends Application {
    public TabPane mainPane;
    public static Stage stage = new Stage();

    Properties properties = new Properties();
    static HashMap<Node, Boolean> isAnimationPlaying = new HashMap<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage ignored) {
//        new Thread(new Runnable() {
//            @Override
//            public void run() {
//                while(true) {
//                    Platform.runLater(new Runnable() {
//                        @Override
//                        public void run() {
//                            System.out.println(Menu_title);
//                        }
//                    });
//                }
//            }
//        }).start();
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(getClass().getResource("MainGUI.fxml"));
        try {
            stage.setScene(new Scene(fxmlLoader.load()));
        } catch (IOException e) {
            e.printStackTrace();
        }

        stage.setTitle("LRC工具箱");

//        stage.setOnShowing(new EventHandler<WindowEvent>() {
//            @Override
//            public void handle(WindowEvent event) {
//                Platform.runLater(new Runnable() {
//                    @Override
//                    public void run() {
//                        playAnimation(Menu_title,-100,0,0.2);
//                        playAnimation(Menu_info,-100,0,0.2);
//                        playAnimation(Menu_separator,-100,0,0.2);
//                        playAnimation(Menu_content,-100,0,0.2);
//                    }
//                });
//            }
//        });

        stage.show();
    }

    /*
        以下为工具方法
     */

    public static void playAnimation(Node node, double X_offset, double Y_offset, double speed) {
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

    boolean isFirstStartup = true;
    public void Menu_selectionChanged() {
        if(isFirstStartup){
            isFirstStartup = false;
            mainPane.getTabs().add(1,new LyricSplitter().getNew());
            mainPane.getTabs().add(2,new LrcConverter().getNew());
            mainPane.getTabs().add(3,new TagIDEditor().getNew());
            mainPane.getTabs().add(4,new TimeLineConverter().getNew());
        }

        playAnimation(Menu_title,-100,0,0.2);
        playAnimation(Menu_info,-100,0,0.2);
        playAnimation(Menu_separator,-100,0,0.2);
        playAnimation(Menu_content,-100,0,0.2);
    }
}
