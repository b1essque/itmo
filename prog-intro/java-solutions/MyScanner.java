import java.io.IOException;
import java.io.Reader;

public class MyScanner implements AutoCloseable {
    private final Reader reader;
    private final char[] buffer;
    private final int bufferSize;
    private int bufferPosition;
    private int bufferAmount;
    private String partialToken = "";
    private final String lineSeparator = System.lineSeparator();

    public MyScanner(Reader reader, int bufferSize) {
        this.reader = reader;
        this.bufferSize = bufferSize;
        this.buffer = new char[bufferSize];
        this.bufferPosition = 0;
        this.bufferAmount = 0;
    }

    private void fillBuffer() throws IOException {
        if (bufferPosition >= bufferAmount) {
            bufferAmount = reader.read(buffer);
            if (bufferAmount == -1) {
                bufferAmount = 0;
            }
            bufferPosition = 0;
        }
    }

    public boolean hasNextChar() throws IOException {
        if (bufferPosition >= bufferAmount) {
            int result = reader.read();
            if (result == -1) {
                return false;
            }
            buffer[0] = (char) result;
            bufferPosition = 0;
            bufferAmount = 1;
        }
        return true;
    }

    public char nextChar() throws IOException {
        if (!hasNextChar()) {
            throw new IOException("End of stream reached.");
        }
        return buffer[bufferPosition++];
    }

    private String nextToken() throws IOException {
        StringBuilder token = new StringBuilder(partialToken);
        partialToken = "";

        while (hasNextChar()) {
            char ch = nextChar();
            if (Character.isLetterOrDigit(ch) || ch == '-') {
                token.append(ch);
            } else {
                bufferPosition--;
                if (!token.isEmpty()) {
                    return token.toString();
                }
                if (isLineSeparator()) {
                    skipLineSeparator();
                }
            }
        }

        if (!token.isEmpty()) {
            return token.toString();
        }

        return null;
    }

    private boolean isLineSeparator() throws IOException {
        int separatorLength = lineSeparator.length();

        if (bufferPosition + separatorLength - 1 >= bufferAmount) {
            fillBuffer();
            if (bufferPosition + separatorLength - 1 >= bufferAmount) {
                return false;
            }
        }

        for (int i = 0; i < separatorLength; i++) {
            if (buffer[bufferPosition + i] != lineSeparator.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private void skipLineSeparator() throws IOException {
        bufferPosition += lineSeparator.length();
    }

    public String next() throws IOException {
        String token;
        if ((token = nextToken()) != null) {
            return token;
        }
        throw new IOException("No more tokens available.");
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}
