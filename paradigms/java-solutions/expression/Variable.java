package expression;

import java.util.Objects;

public class Variable implements ExpressionInterface {
    private final String name;
    private final char curr;

    public Variable(String name) {
        this.name = name;
        this.curr = name.charAt(name.length() - 1);

        if (curr != 'x' && curr != 'y' && curr != 'z') {
            throw new IllegalArgumentException("Unexpected variable: " + curr);
        }
    }

    @Override
    public int evaluate(int x) {
        int i = switch (curr) {
            case 'x' -> x;
            default -> throw new IllegalStateException("Unexpected variable: " + curr);
        };
        return i;
    }

    @Override
    public int evaluate(int x, int y, int z) {
        return switch (curr) {
            case 'x' -> x;
            case 'y' -> y;
            case 'z' -> z;
            default -> throw new IllegalStateException("Unexpected variable: " + curr);
        };
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Variable variable = (Variable) obj;
        return name.equals(variable.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
