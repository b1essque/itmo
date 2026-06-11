import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class Wspp {

    public static void main(String[] args) {
        final int BUFFER_SIZE = 1024;
        String inputFileName = args[0];
        String outputFileName = args[1];

        Map<String, IntList> wordStats = new LinkedHashMap<>();
        int wordIndex = 0;

        try (MyScanner scanner = new MyScanner(new InputStreamReader(new FileInputStream(inputFileName), StandardCharsets.UTF_8), BUFFER_SIZE)) {
            StringBuilder word = new StringBuilder();
            char ch;

            while (scanner.hasNextChar()) {
                ch = scanner.nextChar();
                ch = Character.toLowerCase(ch);

                if (Character.isLetter(ch) || ch == '\'' || Character.DASH_PUNCTUATION == Character.getType(ch)) {
                    word.append(ch);
                } else {
                    if (!word.isEmpty()) {
                        String wordStr = word.toString();
                        IntList indices = wordStats.getOrDefault(wordStr, new IntList());
                        indices.add(++wordIndex);
                        wordStats.put(wordStr, indices);
                        word.setLength(0);
                    }
                }
            }

            if (!word.isEmpty()) {
                String wordStr = word.toString();
                IntList indices = wordStats.getOrDefault(wordStr, new IntList());
                indices.add(++wordIndex);
                wordStats.put(wordStr, indices);
            }

            try (FileWriter writer = new FileWriter(outputFileName)) {
                for (Map.Entry<String, IntList> entry : wordStats.entrySet()) {
                    StringBuilder outputLine = new StringBuilder();
                    outputLine.append(entry.getKey()).append(" ").append(entry.getValue().size());
                    for (int index : entry.getValue().getIndices()) {
                        outputLine.append(" ").append(index);
                    }
                    writer.write(outputLine + "\n");
                }
            } catch (IOException e) {
                System.err.println("Error writing to the file " + outputFileName);
            }
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
        }
    }
}