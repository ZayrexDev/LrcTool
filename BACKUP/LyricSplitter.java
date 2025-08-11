package top.zcraft.lrctool;

import java.util.ArrayList;
import java.util.Objects;

public class LyricSplitter {
    public static final char SPACE_CHAR = '-';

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
                System.out.println("centerIndex = " + centerIndex);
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
}
