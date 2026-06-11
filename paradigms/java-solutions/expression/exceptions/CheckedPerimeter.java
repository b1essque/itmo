package expression.exceptions;

import expression.ExpressionInterface;
import expression.BinaryOperation;

public class CheckedPerimeter extends BinaryOperation {
    public CheckedPerimeter(ExpressionInterface left, ExpressionInterface right) {
        super(left, right);
    }

    @Override
    protected String symbol() {
        return "▯";
    }

    @Override
    public String toString() {
        return "(" + leftOperand.toString() + " perimeter " + rightOperand.toString() + ")";
    }

    @Override
    protected int operate(int left, int right) {
        if (left < 0 || right < 0) {
            throw new ExpressionException("Negative values are not allowed for perimeter: " + left + ", " + right);
        }

        if (left > Integer.MAX_VALUE - right) {
            throw new ExpressionException("Overflow occurred while calculating perimeter: " + left + " + " + right);
        }

        int sum = left + right;

        if (sum > Integer.MAX_VALUE / 2) {
            throw new ExpressionException("Overflow occurred while multiplying perimeter: " + sum + " * 2");
        }

        return 2 * sum;
    }
}