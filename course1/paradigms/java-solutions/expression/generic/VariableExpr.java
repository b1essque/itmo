package expression.generic;

public class VariableExpr<T> implements GenericExpression<T> {
    private final String name;

    public VariableExpr(String name) {
        if (!name.equals("x") && !name.equals("y") && !name.equals("z")) {
            throw new IllegalArgumentException("Invalid variable name: " + name);
        }
        this.name = name;
    }

    @Override
    public T evaluate(T x, T y, T z) {
        return switch (name) {
            case "x" -> x;
            case "y" -> y;
            case "z" -> z;
            default -> throw new IllegalStateException("Unknown variable: " + name);
        };
    }

    @Override
    public String toString() {
        return name;
    }
}