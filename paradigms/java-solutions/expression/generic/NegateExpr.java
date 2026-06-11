package expression.generic;

import expression.generic.operations.GenericOperation;

public class NegateExpr<T> implements GenericExpression<T> {
    private final GenericExpression<T> operand;
    private final GenericOperation<T> ops;

    public NegateExpr(GenericExpression<T> operand, GenericOperation<T> ops) {
        this.operand = operand;
        this.ops = ops;
    }

    @Override
    public T evaluate(T x, T y, T z) {
        return ops.negate(operand.evaluate(x, y, z));
    }
}