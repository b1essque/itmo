import java.util.Scanner;

public class BadTreap {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        int[] keys = new int[n];
        int value = -710 * 25000;
        
        for (int i = 0; i < n; i++) {
            keys[i] = 710 * i + value;
        }
        
        for (int i = 0; i < n; i++) {
            System.out.println(keys[i]);
        }
    }
}
