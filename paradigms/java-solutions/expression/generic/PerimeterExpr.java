package expression.generic;

import expression.generic.operations.GenericOperation;

public class PerimeterExpr<T> implements GenericExpression<T> {
    private final GenericExpression<T> left, right;
    private final GenericOperation<T> ops;

    public PerimeterExpr(GenericExpression<T> left, GenericExpression<T> right, GenericOperation<T> ops) {
        this.left = left;
        this.right = right;
        this.ops = ops;
    }

    @Override
    public T evaluate(T x, T y, T z) {
        return ops.perimeter(left.evaluate(x, y, z), right.evaluate(x, y, z));
    }
}