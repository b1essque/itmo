import java.util.Scanner;

public class IdealPyramid {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
        int n = scanner.nextInt();
        
        int xMin = Integer.MAX_VALUE; 
        int xMax = Integer.MIN_VALUE;
        int yMin = Integer.MAX_VALUE;
        int yMax = Integer.MIN_VALUE;
        
        for (int i = 0; i < n; i++) {
            int x = scanner.nextInt();
            int y = scanner.nextInt();
            int h = scanner.nextInt();
            
            xMin = Math.min(xMin, x - h);
            yMin = Math.min(yMin, y - h);
            xMax = Math.max(xMax, x + h);
            yMax = Math.max(yMax, y + h);
        }
        
        int width = Math.max(xMax - xMin, yMax - yMin);
        int hResult = width / 2;
        if (width % 2 != 0) {
            hResult++; 
        }
        
        int xResult = (xMin + xMax) / 2;
        int yResult = (yMin + yMax) / 2;
        
        System.out.println(xResult + " " + yResult + " " + hResult);

        } catch(Exception e) {
            System.out.println("Error " + e.getMessage());
        }
    }
}
