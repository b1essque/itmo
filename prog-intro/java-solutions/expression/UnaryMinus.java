package expression;

public class UnaryMinus implements ExpressionInterface {
    private final ExpressionInterface operand;

    public UnaryMinus(ExpressionInterface operand) {
        this.operand = operand;
    }

    @Override
    public int evaluate(int x) {
        return -operand.evaluate(x);
    }

    @Override
    public int evaluate(int x, int y, int z) {
        return -operand.evaluate(x, y, z);
    }

    @Override
    public String toString() {
        return "-(" + operand.toString() + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        UnaryMinus unaryMinus = (UnaryMinus) obj;
        return operand.equals(unaryMinus.operand);
    }

    @Override
    public int hashCode() {
        return operand.hashCode();
    }
}
