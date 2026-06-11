package expression.generic.operations;

import java.math.BigInteger;

public class BigIntegerOperation implements GenericOperation<BigInteger> {
    @Override
    public BigInteger add(BigInteger a, BigInteger b) {
        return a.add(b);
    }

    @Override
    public BigInteger subtract(BigInteger a, BigInteger b) {
        return a.subtract(b);
    }

    @Override
    public BigInteger multiply(BigInteger a, BigInteger b) {
        return a.multiply(b);
    }

    @Override
    public BigInteger divide(BigInteger a, BigInteger b) {
        if (b.equals(BigInteger.ZERO)) throw new ArithmeticException("Division by zero");
        return a.divide(b);
    }

    @Override
    public BigInteger negate(BigInteger a) {
        return a.negate();
    }

    @Override
    public BigInteger parseConstant(String constant) {
        return new BigInteger(constant);
    }

    @Override
    public BigInteger convert(int value) {
        return BigInteger.valueOf(value);
    }

    @Override
    public BigInteger area(BigInteger a, BigInteger b) {
        // :NOTE: use BigInteger.TWO instead
        return a.multiply(b).divide(BigInteger.valueOf(2));
    }

    @Override
    public BigInteger perimeter(BigInteger a, BigInteger b) {
        return a.add(b).multiply(BigInteger.valueOf(2));
    }
}