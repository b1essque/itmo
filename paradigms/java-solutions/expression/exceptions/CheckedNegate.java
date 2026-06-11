package expression.exceptions;
import expression.ExpressionInterface;

public class CheckedNegate implements ExpressionInterface {
    private final ExpressionInterface operand;

    public CheckedNegate(ExpressionInterface operand) {
        this.operand = operand;
    }

    public String toString() {
        return "-(" + operand.toString() + ")";
    }

    private static int operate(int x) {
        if (x == Integer.MIN_VALUE) {
            throw new UnaryMinusOverflowException(x);
        }
        return -x;
    }

    public int evaluate(int x) {
        return operate(operand.evaluate(x));
    }

    public int evaluate(int x, int y, int z) {
        return operate(operand.evaluate(x, y, z));
    }
}
