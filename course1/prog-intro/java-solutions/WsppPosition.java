import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class WsppPosition {

    public static void main(String[] args) {
        final int BUFFER_SIZE = 1024;
        String inputFileName = args[0];
        String outputFileName = args[1];

        Map<String, IntList> wordStats = new LinkedHashMap<>();
        int lineIndex = 1;
        int wordPositionInLine = 1;

        try (MyScanner scanner = new MyScanner(new InputStreamReader(new FileInputStream(inputFileName), StandardCharsets.UTF_8), BUFFER_SIZE)) {
            StringBuilder word = new StringBuilder();

            while (scanner.hasNextChar()) {
                char ch = scanner.nextChar();
                ch = Character.toLowerCase(ch);

                if (ch == '\n' || ch == '\r') {
                    if (!word.isEmpty()) {
                        processWord(word.toString(), lineIndex, wordPositionInLine, wordStats);
                        word.setLength(0);
                        wordPositionInLine++;
                    }
                    if (ch == '\n') {
                        lineIndex++;
                        wordPositionInLine = 1;
                    }
                    continue;
                }

                if (Character.isLetter(ch) || ch == '\'' || Character.DASH_PUNCTUATION == Character.getType(ch)) {
                    word.append(ch);
                } else {
                    if (!word.isEmpty()) {
                        processWord(word.toString(), lineIndex, wordPositionInLine, wordStats);
                        word.setLength(0);
                        wordPositionInLine++;
                    }
                }
            }

            if (!word.isEmpty()) {
                processWord(word.toString(), lineIndex, wordPositionInLine, wordStats);
            }

            writeOutput(wordStats, outputFileName);

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void processWord(String word, int lineIndex, int wordPositionInLine, Map<String, IntList> wordStats) {
        IntList stats = wordStats.getOrDefault(word, new IntList());
        stats.add(stats.size() + 1);
        stats.add(new Position(lineIndex, wordPositionInLine));
        wordStats.put(word, stats);
    }

    private static void writeOutput(Map<String, IntList> wordStats, String outputFileName) {
        try (FileWriter writer = new FileWriter(outputFileName)) {
            for (Map.Entry<String, IntList> entry : wordStats.entrySet()) {
                StringBuilder outputLine = new StringBuilder();
                outputLine.append(entry.getKey()).append(" ").append(entry.getValue().size());
                for (Position position : entry.getValue().getPositions()) {
                    outputLine.append(" ").append(position.line()).append(":").append(position.index());
                }
                writer.write(outputLine + "\n");
            }
        } catch (IOException e) {
            System.err.println("Error writing to the file: " + outputFileName);
        }
    }
}
