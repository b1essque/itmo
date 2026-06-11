package expression;

public class Cbrt implements ExpressionInterface {
    private final ExpressionInterface operand;
    public Cbrt(ExpressionInterface operand) {
        this.operand = operand;
    }

    @Override
    public int evaluate(int x) {
        return (int) Math.cbrt(operand.evaluate(x));
    }

    @Override
    public int evaluate(int x, int y, int z) {
        return (int) Math.cbrt(operand.evaluate(x, y, z));
    }

    @Override
    public String toString() {
        return "∛(" + operand.toString() + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Cbrt cbrt = (Cbrt) obj;
        return operand.equals(cbrt.operand);
    }

    @Override
    public int hashCode() {
        return operand.hashCode();
    }
}
