package expression.exceptions;
import expression.ExpressionInterface;
import expression.BinaryOperation;

public class CheckedAdd extends BinaryOperation {
    public CheckedAdd(ExpressionInterface left, ExpressionInterface right) {
        super(left, right);
    }

    @Override
    protected String symbol() {
        return "+";
    }

    @Override
    protected int operate(int a, int b) {
        if (a > 0 && b > 0 && a > Integer.MAX_VALUE - b) {
            throw new AddOverflowException(a, b);
        }
        if (a < 0 && b < 0 && a < Integer.MIN_VALUE - b) {
            throw new AddOverflowException(a, b);
        }
        return a + b;
    }
}

