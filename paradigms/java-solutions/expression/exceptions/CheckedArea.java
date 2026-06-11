package expression.exceptions;

import expression.ExpressionInterface;
import expression.BinaryOperation;

public class CheckedArea extends BinaryOperation {
    public CheckedArea(ExpressionInterface left, ExpressionInterface right) {
        super(left, right);
    }

    @Override
    protected String symbol() {
        return "◣";
    }

    @Override
    public String toString() {
        return "(" + leftOperand.toString() + " area " + rightOperand.toString() + ")";
    }

    protected int operate(int left, int right) {
        if (left < 0 || right < 0) {
            throw new ExpressionException("Negative values are not allowed for area: " + left + ", " + right);
        }

        if (left == 0 || right == 0) {
            return 0;
        }

        long operation = (long) left * right;
        long result = operation / 2;

        if (result > Integer.MAX_VALUE) {
            throw new ExpressionException("Overflow occurred while calculating area: " + left + " * " + right);
        }

        return (int) result;
    }
}