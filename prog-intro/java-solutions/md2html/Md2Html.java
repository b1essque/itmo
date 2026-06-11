package md2html;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Md2Html {
    public static void main(String[] args) {
        String inputFileName = args[0];
        String outputFileName = args[1];
        List<String> linesList = new ArrayList<>();
        String lineSeparator = System.lineSeparator();

        try (BufferedReader br = new BufferedReader(new FileReader(inputFileName))) {
            String line;
            StringBuilder currentParagraph = new StringBuilder();

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    if (!currentParagraph.isEmpty()) {
                        linesList.add(currentParagraph.toString());
                        currentParagraph.setLength(0);
                    }
                } else {
                    if (!currentParagraph.isEmpty()) {
                        currentParagraph.append(lineSeparator);
                    }
                    currentParagraph.append(line);
                }
            }

            if (!currentParagraph.isEmpty()) {
                linesList.add(currentParagraph.toString());
            }

        } catch (IOException e) {
            System.out.println("Error while reading the file " + inputFileName);
        }

        List<String> convertedLines = new ArrayList<>();
        for (String line : linesList) {
            String spacesBeforeHeader = "";
            int level = parseHeader(line, spacesBeforeHeader);

            if (level > 0) {
                String text = line.substring(level).trim();
                text = escapeChars(text);
                text = findHashtag(text);
                text = findStrongElements(text);
                text = findEmMarkElements(text);
                text = findStrikethroughElements(text);
                convertedLines.add(spacesBeforeHeader + "<h" + level + ">" + text + "</h" + level + ">");
            } else {
                line = escapeChars(line);
                line = findStrongElements(line);
                line = findEmMarkElements(line);
                line = findStrikethroughElements(line);
                line = findHashtag(line);

                convertedLines.add("<p>" + line + "</p>");
            }
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputFileName))) {
            for (String convertedLine : convertedLines) {
                bw.write(convertedLine);
                bw.write(System.lineSeparator());
            }
        } catch (IOException e) {
            System.out.println("Error while writing to the file " + outputFileName);
        }
    }

    public static String escapeChars(String line) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char currentChar = line.charAt(i);

            if (currentChar == '<') {
                result.append("&lt;");
            } else if (currentChar == '>') {
                result.append("&gt;");
            } else if (currentChar == '&') {
                result.append("&amp;");
            } else {
                result.append(currentChar);
            }
        }
        return result.toString();
    }

    public static int parseHeader(String line, String spaces) {
        int level = 0;
        int i = 0;

        StringBuilder space = new StringBuilder(spaces);
        while (i < line.length() && line.charAt(i) == ' ') {
            space.append(" ");
            i++;
            if (i < line.length() && line.charAt(i) == '#') {
                return -1;
            }
        }

        while (i < line.length() && line.charAt(i) == '#' && level < 7) {
            level++;
            i++;
            if (i < line.length() && line.charAt(i) == '\t') {
                return -1;
            }
        }

        if (i < line.length() && line.charAt(i) == ' ' && level > 0) {
            return level;
        }
        return -1;
    }

    public static String findHashtag(String line) {
        StringBuilder processedLine = new StringBuilder();
        boolean inCode = false;
        for (int i = 0; i < line.length(); i++) {
            char currentChar = line.charAt(i);

            if (currentChar == '`') {
                if (inCode) {
                    processedLine.append("</code>");
                } else {
                    processedLine.append("<code>");
                }
                inCode = !inCode;
            } else {
                processedLine.append(currentChar);
            }
        }

        if (inCode) {
            processedLine.append("</code>");
        }

        return processedLine.toString();
    }

    public static String findStrongElements(String line) {
        StringBuilder str = new StringBuilder();
        boolean inStrong = false;

        for (int i = 0; i < line.length(); i++) {
            if (i + 1 < line.length() && (line.charAt(i) == '*' && line.charAt(i + 1) == '*' || line.charAt(i) == '_' && line.charAt(i + 1) == '_')) {
                if (inStrong) {
                    str.append("</strong>");
                } else {
                    str.append("<strong>");
                }
                inStrong = !inStrong;
                i++;
            } else {
                str.append(line.charAt(i));
            }
        }

        if (inStrong) {
            str.append("</strong>");
        }

        return str.toString();
    }

    public static String findEmMarkElements(String line) {
        StringBuilder str = new StringBuilder();
        boolean inEmphasis = false;
        boolean inTag = false;
        int count = 0;

        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '~') {
                count++;
            }
        }

        if (count == 1) {
            return line;
        }

        for (int i = 0; i < line.length(); i++) {
            char currentChar = line.charAt(i);

            if (currentChar == '\\') {
                i++;
                if (i < line.length()) {
                    str.append(line.charAt(i));
                }
            } else {
                if (currentChar == '<') {
                    inTag = true;
                } else if (currentChar == '>') {
                    inTag = false;
                }
                boolean isBySpaces = (i == 0 || Character.isWhitespace(line.charAt(i - 1))) && (i == line.length() - 1 || Character.isWhitespace(line.charAt(i + 1)));

                if (currentChar == '*' || currentChar == '_') {
                    if (!isBySpaces && !inTag) {
                        if (inEmphasis) {
                            str.append("</em>");
                        } else {
                            str.append("<em>");
                        }
                        inEmphasis = !inEmphasis;
                    } else {
                        str.append(currentChar);
                    }
                } else if (currentChar == '~') {
                    boolean pair = false;
                    if (!inTag) {
                        for (int j = i + 1; j < line.length(); j++) {
                            if (line.charAt(j) == '~' && (j == 0 || line.charAt(j - 1) != '\\')) {
                                pair = true;
                                str.append("<mark>");
                                String markText = line.substring(i + 1, j);
                                StringBuilder content = new StringBuilder();
                                boolean insideEmphasis = false;

                                for (int k = 0; k < markText.length(); k++) {
                                    char markChar = markText.charAt(k);
                                    if (markChar == '_') {
                                        if (insideEmphasis) {
                                            content.append("</em>");
                                            insideEmphasis = false;
                                        } else {
                                            content.append("<em>");
                                            insideEmphasis = true;
                                        }
                                    } else if (markChar == '*') {
                                        if (insideEmphasis) {
                                            content.append("</em>");
                                            insideEmphasis = false;
                                        } else {
                                            content.append("<em>");
                                            insideEmphasis = true;
                                        }
                                    } else {
                                        content.append(markChar);
                                    }
                                }
                                if (insideEmphasis) {
                                    content.append("</em>");
                                }
                                str.append(content);
                                str.append("</mark>");
                                i = j;
                                break;
                            }
                        }
                    }

                    if (!pair) {
                        str.append(currentChar);
                    }
                } else {
                    str.append(currentChar);
                }
            }
        }
        if (inEmphasis) {
            str.append("</em>");
        }

        return str.toString();
    }

    public static String findStrikethroughElements(String line) {
        StringBuilder str = new StringBuilder();
        boolean inCross = false;

        for (int i = 0; i < line.length(); i++) {
            if (i + 1 < line.length() && line.charAt(i) == '-' && line.charAt(i + 1) == '-') {
                if (inCross) {
                    str.append("</s>");
                } else {
                    str.append("<s>");
                }
                inCross = !inCross;
                i++;
            } else {
                str.append(line.charAt(i));
            }
        }
        if (inCross) {
            str.append("</s>");
        }
        return str.toString();
    }
}
