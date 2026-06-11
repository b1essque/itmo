package expression;

import java.util.Objects;

public abstract class BinaryOperation implements ExpressionInterface {
    protected final ExpressionInterface leftOperand;
    protected final ExpressionInterface rightOperand;
    protected abstract int operate(int leftParameter, int rightParameter);
    protected abstract String symbol();

    public BinaryOperation(ExpressionInterface left, ExpressionInterface right) {
        this.leftOperand = left;
        this.rightOperand = right;
    }

    @Override
    public int evaluate(int x) {
        return operate(leftOperand.evaluate(x), rightOperand.evaluate(x));
    }

    @Override
    public int evaluate(int x, int y, int z) {
        return operate(leftOperand.evaluate(x, y, z), rightOperand.evaluate(x, y, z));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        BinaryOperation that = (BinaryOperation) obj;
        return Objects.equals(leftOperand, that.leftOperand) && Objects.equals(rightOperand, that.rightOperand);
    }

    @Override
    public int hashCode() {
        return Objects.hash(leftOperand, rightOperand, symbol());
    }

    @Override
    public String toString() {
        return "(" + leftOperand.toString() + " " + symbol() + " " + rightOperand.toString() + ")";
    }
}
