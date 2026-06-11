package expression.exceptions;
import expression.ExpressionInterface;
import expression.BinaryOperation;

public class CheckedDivide extends BinaryOperation {
    public CheckedDivide(ExpressionInterface a, ExpressionInterface b) {
        super(a, b);
    }

    @Override
    protected String symbol() {
        return "/";
    }

    @Override
    protected int operate(int a, int b) {
        if (b == 0) {
            throw new DivideByZeroException(Integer.toString(b));
        }
        if (a == Integer.MIN_VALUE && b == -1) {
            throw new DivideOverflowException(a, b);
        }
        return a / b;
    }
}
