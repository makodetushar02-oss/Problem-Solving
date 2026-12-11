import java.util.Scanner;

public class longestCommonPrefix{
    public static void main(String[] args) {
        String s1 = "apple";
        String s2 = "ape";
        String s3 = "aprile";
        String s = "";
        for (int i = 0; i< s3.length(); i++) {
            if(i == s2.length()) break;
            String ch = String.valueOf(s1.charAt(i));
            if(s1.charAt(i) == s2.charAt(i) && s2.charAt(i) == s3.charAt(i)){
                s = s.concat(ch);
            }
        }
        System.out.println(s);
    }
}