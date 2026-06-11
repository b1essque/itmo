package expression.exceptions;
import expression.ExpressionInterface;
import expression.BinaryOperation;

public class CheckedSubtract extends BinaryOperation {
    public CheckedSubtract(ExpressionInterface a, ExpressionInterface b) {
        super(a, b);
    }

    protected String symbol() {
        return "-";
    }

    protected int operate(int a, int b) {
        if (a >= 0 && b < 0 && a > Integer.MAX_VALUE + b) {
            throw new SubtractOverflowException(a, b);
        }
        if (a < 0 && b > 0 && a < Integer.MIN_VALUE + b) {
            throw new SubtractOverflowException(a, b);
        }
        return a - b;
    }
}
