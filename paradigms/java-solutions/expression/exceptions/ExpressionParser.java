package expression.exceptions;

import expression.*;

public class ExpressionParser implements TripleParser {
    private String expression;
    private int index;

    @Override
    public TripleExpression parse(String expression) {
        this.expression = expression;
        this.index = 0;

        TripleExpression result = parseExpression();
        skipWhitespace();
        if (index < expression.length()) {
            throw new IllegalArgumentException("Unexpected character at position " + index + ": " + take());
        }
        return result;
    }

    private TripleExpression parseExpression() {
        TripleExpression result = parseTerm();
        while (true) {
            skipWhitespace();
            if (match('+')) {
                result = new CheckedAdd((ExpressionInterface) result, (ExpressionInterface) parseTerm());
            } else if (match('-')) {
                result = new CheckedSubtract((ExpressionInterface) result, (ExpressionInterface) parseTerm());
            } else {
                return result;
            }
        }
    }

    private TripleExpression parseTerm() {
        TripleExpression result = parseFactor();
        while (true) {
            skipWhitespace();
            if (match('*')) {
                result = new CheckedMultiply((ExpressionInterface) result, (ExpressionInterface) parseFactor());
            } else if (match('/')) {
                result = new CheckedDivide((ExpressionInterface) result, (ExpressionInterface) parseFactor());
            } else if (matchWord("area")) {
                result = new CheckedArea((ExpressionInterface) result, (ExpressionInterface) parseFactor());
            } else if (matchWord("perimeter")) {
                result = new CheckedPerimeter((ExpressionInterface) result, (ExpressionInterface) parseFactor());
            } else {
                return result;
            }
        }
    }

    private TripleExpression parseFactor() {
        skipWhitespace();
        if (match('-')) {
            if (isDigit(take())) {
                return parseConst(true);
            }
            return new CheckedNegate((ExpressionInterface) parseFactor());
        } else if (match('∛')) {
            return new Cbrt((ExpressionInterface) parseFactor());
        } else if (isDigit(take())) {
            return parseConst(false);
        } else if (Character.isLetter(take())) {
            return parseVariable();
            // :NOTE: лучше использовать Map
        } else if (match('(') || match('[') || match('{')) {
            char bracket = expression.charAt(index - 1);
            TripleExpression result = parseExpression();
            skipWhitespace();
            if (bracket == '(') {
                expect(')');
            } else if (bracket == '[') {
                expect(']');
            } else if (bracket == '{') {
                expect('}');
            }
            return result;
        } else {
            throw new IllegalArgumentException("Unexpected character at position " + index + ": " + take());
        }
    }

    private TripleExpression parseConst(boolean minus) {
        StringBuilder sb = new StringBuilder();
        if (minus) {
            sb.append('-');
        }
        while (isDigit(take())) {
            sb.append(nextChar());
        }
        try {
            return new Const(Integer.parseInt(sb.toString()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid constant at position " + index + ": " + sb);
        }
    }

    private TripleExpression parseVariable() {
        StringBuilder name = new StringBuilder();
        while (Character.isLetter(take())) {
            name.append(nextChar());
        }
        return new Variable(name.toString());
    }

    private void skipWhitespace() {
        while (index < expression.length() && Character.isWhitespace(expression.charAt(index))) {
            index++;
        }
    }

    private boolean match(char expected) {
        if (take() == expected) {
            index++;
            return true;
        }
        return false;
    }

    private boolean matchWord(String word) {
        skipWhitespace();
        if (index + word.length() > expression.length()) {
            return false;
        }
        for (int i = 0; i < word.length(); i++) {
            if (expression.charAt(index + i) != word.charAt(i)) {
                return false;
            }
        }
        int end = index + word.length();
        if (end < expression.length() && Character.isLetterOrDigit(expression.charAt(end))) {
            return false;
        }
        index = end;
        return true;
    }

    private void expect(char expected) {
        if (!match(expected)) {
            throw new IllegalArgumentException("Expected '" + expected + "'. Found '" + take() + "'");
        }
    }

    private char take() {
        if (index < expression.length()) {
            return expression.charAt(index);
        }
        return '\0';
    }

    private char nextChar() {
        char result = take();
        index++;
        return result;
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }
}