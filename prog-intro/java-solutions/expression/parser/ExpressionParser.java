package expression.parser;

import expression.*;

public class ExpressionParser implements TripleParser {
    private String expression;
    private int index;

    @Override
    public TripleExpression parse(String expression) {
        this.expression = expression;
        this.index = 0;
        return parseExpression();
    }

    private TripleExpression parseExpression() {
        TripleExpression result = parseTerm();
        while (true) {
            skipWhitespace();
            if (match('+')) {
                result = new Add((ExpressionInterface) result, (ExpressionInterface) parseTerm());
            } else if (match('-')) {
                result = new Subtract((ExpressionInterface) result, (ExpressionInterface) parseTerm());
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
                result = new Multiply((ExpressionInterface) result, (ExpressionInterface) parseFactor());
            } else if (match('/')) {
                result = new Divide((ExpressionInterface) result, (ExpressionInterface) parseFactor());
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
            return new UnaryMinus((ExpressionInterface) parseFactor());
        } else if (match('∛')) {
            return new Cbrt((ExpressionInterface) parseFactor());
        } else if (isDigit(take())) {
            return parseConst(false);
        } else if (Character.isLetter(take())) {
            return parseVariable();
        } else if (match('(')) {
            TripleExpression result = parseExpression();
            expect(')');
            return result;
        } else {
            throw new IllegalArgumentException("Unexpected character: " + take());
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
        return new Const(Integer.parseInt(sb.toString()));
    }

    private TripleExpression parseVariable() {
        StringBuilder name = new StringBuilder();
        while (Character.isLetter(take())) {
            name.append(nextChar());
        }
        return new Variable(name.toString());
    }

    private void skipWhitespace() {
        while ((index < expression.length()) && Character.isWhitespace(expression.charAt(index))) {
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
