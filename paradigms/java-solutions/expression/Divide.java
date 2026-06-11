package expression;

public class Divide extends BinaryOperation {
    public Divide(ExpressionInterface left, ExpressionInterface right) {
        super(left, right);
    }

    @Override
    protected int operate(int a, int b) {
        return a / b;
    }

    @Override
    protected String symbol() {
        return "/";
    }
}
