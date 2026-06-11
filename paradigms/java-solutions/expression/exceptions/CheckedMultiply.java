package expression.exceptions;

import expression.ExpressionInterface;
import expression.BinaryOperation;

public class CheckedMultiply extends BinaryOperation {
    public CheckedMultiply(ExpressionInterface a, ExpressionInterface b) {
        super(a, b);
    }

    @Override
    protected String symbol() {
        return "*";
    }

    @Override
    protected int operate(int a, int b) {
        if (a > 0 && b > 0 && a > Integer.MAX_VALUE / b ||
                a < 0 && b < 0 && a < Integer.MAX_VALUE / b ||
                a > 0 && b < 0 && b < Integer.MIN_VALUE / a ||
                a < 0 && b > 0 && a < Integer.MIN_VALUE / b) {
            throw new MultiplyOverflowException(a, b);
        }

        return a * b;
    }
}
