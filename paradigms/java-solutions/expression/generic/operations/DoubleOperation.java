package expression.generic.operations;

public class DoubleOperation implements GenericOperation<Double> {
    @Override
    public Double add(Double a, Double b) {
        return a + b;
    }

    @Override
    public Double subtract(Double a, Double b) {
        return a - b;
    }

    @Override
    public Double multiply(Double a, Double b) {
        return a * b;
    }

    @Override
    public Double divide(Double a, Double b) {
        return a / b;
    }

    @Override
    public Double negate(Double a) {
        return -a;
    }

    @Override
    public Double parseConstant(String constant) {
        return Double.parseDouble(constant);
    }

    @Override
    public Double convert(int value) {
        return (double) value;
    }

    @Override
    public Double area(Double a, Double b) {
        return (a * b) / 2.0;
    }

    @Override
    public Double perimeter(Double a, Double b) {
        return 2.0 * (a + b);
    }
}