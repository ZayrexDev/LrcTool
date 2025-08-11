package top.zcraft.lrctool;

import java.util.ArrayList;

public class LrcConverter {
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
}
