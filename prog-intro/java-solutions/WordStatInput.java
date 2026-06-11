import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class WordStatInput {
    public static void main(String[] args) {

        String inputFileName = args[0];
        String outputFileName = args[1];

        Map<String, Integer> wordCountMap = new LinkedHashMap<>();

        try (MyScanner scanner = new MyScanner(new InputStreamReader(new FileInputStream(inputFileName), StandardCharsets.UTF_8), 1024)) {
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

            if (word.length() > 0) {
                String wordStr = word.toString();
                wordCountMap.put(wordStr, wordCountMap.getOrDefault(wordStr, 0) + 1);
            }

            try (FileWriter writer = new FileWriter(outputFileName)) {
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
