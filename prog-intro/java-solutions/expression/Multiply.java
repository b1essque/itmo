package expression;

public class Multiply extends BinaryOperation {
    public Multiply(ExpressionInterface left, ExpressionInterface right) {
        super(left, right);
    }

    @Override
    protected int operate(int a, int b) {
        return a * b;
    }

    @Override
    protected String symbol() {
        return "*";
    }
}

