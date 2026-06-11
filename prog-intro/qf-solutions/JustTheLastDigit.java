import java.util.Scanner;

public class JustTheLastDigit {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        int[][] a = new int[n][n];
        int[][] result = new int[n][n]; 
        scanner.nextLine(); 
        for (int i = 0; i < n; i++) {
            String line = scanner.nextLine();
            for (int j = 0; j < n; j++) {
                a[i][j] = Character.getNumericValue(line.charAt(j));
            }
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (a[i][j] > 0) {
                    result[i][j] = 1;
                    for (int k = j + 1; k < n; k++) {
                        a[i][k] = (a[i][k] - a[j][k] * a[i][j] + 10) % 10;

                    }
                }
            }
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                System.out.print(result[i][j]);
            }
            System.out.println();
        }
        scanner.close();
    }
}
