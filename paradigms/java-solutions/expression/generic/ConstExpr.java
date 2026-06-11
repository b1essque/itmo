package expression.generic;

public class ConstExpr<T> implements GenericExpression<T> {
    private final T value;

    public ConstExpr(T value) {
        this.value = value;
    }

    @Override
    public T evaluate(T x, T y, T z) {
        return value;
    }

    @Override
    public String toString() {
        return value.toString();
    }
}