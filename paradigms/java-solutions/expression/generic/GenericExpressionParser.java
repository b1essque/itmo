package expression.generic;

import expression.generic.operations.GenericOperation;

public class GenericExpressionParser<T> {
    private final GenericOperation<T> ops;
    private String expression;
    private int index;

    public GenericExpressionParser(GenericOperation<T> ops) {
        this.ops = ops;
    }

    public GenericExpression<T> parse(String expression) {
        this.expression = expression;
        this.index = 0;
        GenericExpression<T> result = parseExpression();
        skipWhitespace();
        if (index < expression.length()) {
            throw error("Unexpected character: " + peek());
        }
        return result;
    }

    private GenericExpression<T> parseExpression() {
        GenericExpression<T> result = parseTerm();
        while (true) {
            skipWhitespace();
            if (match('+')) {
                result = new AddExpr<>(result, parseTerm(), ops);
            } else if (match('-')) {
                result = new SubtractExpr<>(result, parseTerm(), ops);
            } else {
                return result;
            }
        }
    }

    private GenericExpression<T> parseTerm() {
        GenericExpression<T> result = parseFactor();
        while (true) {
            skipWhitespace();
            if (match('*')) {
                result = new MultiplyExpr<>(result, parseFactor(), ops);
            } else if (match('/')) {
                result = new DivideExpr<>(result, parseFactor(), ops);
            } else if (matchWord("area")) {
                result = new AreaExpr<>(result, parseFactor(), ops);
            } else if (matchWord("perimeter")) {
                result = new PerimeterExpr<>(result, parseFactor(), ops);
            } else {
                return result;
            }
        }
    }

    private boolean matchWord(String word) {
        skipWhitespace();
        if (expression.startsWith(word, index)) {
            index += word.length();
            return true;
        }
        return false;
    }

    private GenericExpression<T> parseFactor() {
        skipWhitespace();
        if (match('-')) {
            if (isDigit(peek())) {
                return parseConst(true);
            }
            return new NegateExpr<>(parseFactor(), ops);
        } else if (isDigit(peek())) {
            return parseConst(false);
        } else if (Character.isLetter(peek())) {
            return parseVariable();
        } else if (match('(') || match('[') || match('{')) {
            char bracket = expression.charAt(index - 1);
            GenericExpression<T> result = parseExpression();
            skipWhitespace();
            switch (bracket) {
                case '(' -> expect(')');
                case '[' -> expect(']');
                case '{' -> expect('}');
                default -> throw error("Mismatched brackets");
            }
            return result;
        } else {
            throw error("Unexpected character: " + peek());
        }
    }

    private GenericExpression<T> parseConst(boolean negative) {
        StringBuilder sb = new StringBuilder();
        if (negative) sb.append('-');
        while (isDigit(peek())) {
            sb.append(nextChar());
        }
        try {
            T value = ops.parseConstant(sb.toString());
            return new ConstExpr<>(value);
        } catch (NumberFormatException e) {
            throw error("Invalid constant: " + sb);
        }
    }

    private GenericExpression<T> parseVariable() {
        char name = nextChar();
        if (name != 'x' && name != 'y' && name != 'z') {
            throw error("Invalid variable: " + name);
        }
        return new VariableExpr<>(String.valueOf(name));
    }

    private void skipWhitespace() {
        while (index < expression.length() && Character.isWhitespace(expression.charAt(index))) {
            index++;
        }
    }

    private boolean match(char expected) {
        if (index < expression.length() && expression.charAt(index) == expected) {
            index++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        if (!match(expected)) {
            throw error("Expected '" + expected + "'");
        }
    }

    private char peek() {
        return index < expression.length() ? expression.charAt(index) : '\0';
    }

    private char nextChar() {
        return index < expression.length() ? expression.charAt(index++) : '\0';
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private IllegalArgumentException error(String message) {
        // :NOTE: надо бросать свои исключения, не стандартные
        return new IllegalArgumentException(message + " at position " + index);
    }
}