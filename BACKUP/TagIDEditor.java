package top.zcraft.lrctool;

import javafx.event.EventHandler;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogEvent;

import java.io.*;
import java.util.ArrayList;
import java.util.Random;

public class TagIDEditor {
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
}
