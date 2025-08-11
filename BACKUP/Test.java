package top.zcraft.lrctool;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;

public class Test {
    static final Point START_MENU = new Point(28,1056);

    public static void main(String[] args) {
        try {
            Robot r = new Robot();
            r.setAutoDelay(1000);
            r.mouseMove(START_MENU.x, START_MENU.y);
            r.mousePress(-1);
            while(true){
                System.out.println(MouseInfo.getPointerInfo().getLocation());
            }
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }
}
