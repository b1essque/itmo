import java.util.Scanner;

public class AccurateMovement {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int a = scanner.nextInt();  
        int b = scanner.nextInt(); 
        int n = scanner.nextInt(); 
        scanner.close();

        int roundingUp = (n - b) / (b - a);
        if ((n - b) % (b - a) != 0) {
            roundingUp++;
        }
        int result = 2 * roundingUp + 1;
        System.out.println(result);
    }
}