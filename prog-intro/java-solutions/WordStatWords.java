import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

public class WordStatWords {
    public static void main(String[] args) {

        final int BUFFER_SIZE = 1024;
        String inputFileName = args[0];
        String outputFileName = args[1];

        Map<String, Integer> wordCountMap = new TreeMap<>(Comparator.reverseOrder());

        try (MyScanner scanner = new MyScanner(new InputStreamReader(new FileInputStream(inputFileName), StandardCharsets.UTF_8), BUFFER_SIZE)) {
            StringBuilder word = new StringBuilder();
            char ch;

            while (scanner.hasNextChar()) {
                ch = scanner.nextChar();
                ch = Character.toLowerCase(ch);

                if (Character.isLetter(ch) || ch == '\'' || Character.DASH_PUNCTUATION == Character.getType(ch)) {
                    word.append(ch);
                } else {
                    if (word.length() > 0) {
                        String wordStr = word.toString();
                        wordCountMap.put(wordStr, wordCountMap.getOrDefault(wordStr, 0) + 1);
                        word.setLength(0);
                    }
                }
            }
            scanner.close();

            if (word.length() > 0) {
                String wordStr = word.toString();
                wordCountMap.put(wordStr, wordCountMap.getOrDefault(wordStr, 0) + 1);
            }

            try (FileWriter writer = new FileWriter((outputFileName), StandardCharsets.UTF_8)) {
                for (Map.Entry<String, Integer> entry : wordCountMap.entrySet()) {
                    writer.write(entry.getKey() + " " + entry.getValue() + "\n");
                }
            } catch (IOException e) {
                System.err.println(outputFileName);
                e.printStackTrace();
            }

        } catch (FileNotFoundException e) {
            System.err.println("Can not find file " + inputFileName);
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
    }
}
