import java.util.HashMap;
import java.util.Scanner;
import java.util.ArrayList;

public class ManagingDifficulties {

    public static int countTarget(int n, int[] array) {
        int count = 0;
        HashMap<Integer, Integer> countMap = new HashMap<>();

        for (int i = n - 1; i >= 1; i--) {
            if (i + 1 < n) {
                countMap.put(array[i + 1], countMap.getOrDefault(array[i + 1], 0) + 1);
            }

            for (int index = 0; index < i; index++) {
                int requiredNum = 2 * array[i] - array[index]; 
                if (countMap.containsKey(requiredNum)) {
                    count += countMap.get(requiredNum);
                }
            }
        }
        return count;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int t = scanner.nextInt(); 
        ArrayList<Integer> result = new ArrayList<>();

        while (t > 0) {
            t--;
            int n = scanner.nextInt(); 
            int[] difficulties = new int[n];
            for (int i = 0; i < n; i++) {
                difficulties[i] = scanner.nextInt(); 
            }

            result.add(countTarget(n, difficulties));
        }
        scanner.close();

        for (int i = 0; i < result.size(); i++) {
            System.out.println(result.get(i));
        }
    }
}
