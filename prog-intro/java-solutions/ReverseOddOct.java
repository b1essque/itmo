import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

public class ReverseOddOct {
    public static void main(String[] args) {
        final int BUFFER_SIZE = 1024;

        try (MyScanner scanner = new MyScanner(new InputStreamReader(System.in), BUFFER_SIZE)) {
            String[] lines = new String[1];
            int count = 0;

            StringBuilder str = new StringBuilder();
            while (scanner.hasNextChar()) {
                char c = scanner.nextChar();
                if (c == '\n') {
                    if (count == lines.length) {
                        lines = Arrays.copyOf(lines, lines.length * 2);
                    }
                    lines[count++] = str.toString();
                    str.setLength(0);
                } else {
                    str.append(c);
                }
            }
            scanner.close();

            if (str.length() > 0) {
                if (count == lines.length) {
                    lines = Arrays.copyOf(lines, lines.length * 2);
                }
                lines[count++] = str.toString();
            }

            for (int i = count - 1; i >= 0; i--) {
                String line = lines[i];
                StringBuilder currentNumber = new StringBuilder();

                for (int j = line.length() - 1; j >= 0; j--) {
                    char c = line.charAt(j);
                    if (c != ' ') {
                        currentNumber.append(c);
                    } else {
                        if (currentNumber.length() > 0) {
                            String numberStr = currentNumber.reverse().toString().trim();
                            if (!numberStr.isEmpty()) {
                                long number = Long.parseLong(numberStr, 8);
                                if (number % 2 != 0) {
                                    System.out.print(Long.toOctalString(number) + " ");
                                }
                            }
                            currentNumber.setLength(0);
                        }
                    }
                }
                if (currentNumber.length() > 0) {
                    String numberStr = currentNumber.reverse().toString().trim();
                    if (!numberStr.isEmpty()) {
                        long number = Long.parseLong(numberStr, 8);
                        if (number % 2 != 0) {
                            System.out.print(Long.toOctalString(number) + " ");
                        }
                    }
                }
                System.out.println();
            }
        } catch (IOException e) {
            System.err.println("An error occurred while reading input: " + e.getMessage());
        }
    }
}
