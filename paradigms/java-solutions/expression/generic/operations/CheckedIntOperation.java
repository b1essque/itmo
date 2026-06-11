package expression.generic.operations;

public class CheckedIntOperation implements GenericOperation<Integer> {
    @Override
    public Integer add(Integer a, Integer b) {
        if (a > 0 && b > 0 && a > Integer.MAX_VALUE - b) {
            throw new ArithmeticException("Overflow");
        }
        if (a < 0 && b < 0 && a < Integer.MIN_VALUE - b) {
            throw new ArithmeticException("Overflow");
        }
        return a + b;
    }

    @Override
    public Integer subtract(Integer a, Integer b) {
        if (a >= 0 && b < 0 && a > Integer.MAX_VALUE + b) {
            throw new ArithmeticException("Overflow");
        }
        if (a < 0 && b > 0 && a < Integer.MIN_VALUE + b) {
            throw new ArithmeticException("Overflow");
        }
        return a - b;
    }

    @Override
    public Integer multiply(Integer a, Integer b) {
        if (a == 0 || b == 0) {
            return 0;
        }
        if (a > 0 && b > 0 && a > Integer.MAX_VALUE / b ||
                a < 0 && b < 0 && a < Integer.MAX_VALUE / b ||
                a > 0 && b < 0 && b < Integer.MIN_VALUE / a ||
                a < 0 && b > 0 && a < Integer.MIN_VALUE / b) {
            throw new ArithmeticException("Overflow");
        }
        return a * b;
    }

    @Override
    public Integer divide(Integer a, Integer b) {
        if (b == 0) {
            throw new ArithmeticException("Division by zero");
        }
        if (a == Integer.MIN_VALUE && b == -1) {
            throw new ArithmeticException("Overflow");
        }
        return a / b;
    }

    @Override
    public Integer negate(Integer a) {
        if (a == Integer.MIN_VALUE) {
            throw new ArithmeticException("Overflow");
        }
        return -a;
    }

    @Override
    public Integer parseConstant(String constant) {
        return Integer.parseInt(constant);
    }

    @Override
    public Integer convert(int value) {
        return value;
    }

    @Override
    public Integer area(Integer left, Integer right) {
        if (left < 0 || right < 0) {
            throw new ArithmeticException("Negative values are not allowed for area: " + left + ", " + right);
        }
        if (left == 0 || right == 0) {
            return 0;
        }

        try {
            if (left % 2 == 0) {
                int halfLeft = left / 2;
                return multiply(halfLeft, right);
            } else if (right % 2 == 0) {
                int halfRight = right / 2;
                return multiply(left, halfRight);
            } else {
                int aHalf = left / 2;
                int partLeft = multiply(aHalf, right);
                int partRight = right / 2;
                return add(partLeft, partRight);
            }
        } catch (ArithmeticException e) {
            throw new ArithmeticException("Overflow occurred while calculating area: " + left + " * " + right);
        }
    }

    @Override
    public Integer perimeter(Integer a, Integer b) {
        if (a < 0 || b < 0) {
            throw new ArithmeticException("Negative values are not allowed for perimeter: ");
        }
        if (a > Integer.MAX_VALUE - b) {
            throw new ArithmeticException("Overflow occurred while calculating perimeter: ");
        }
        int sum = a + b;
        if (sum > Integer.MAX_VALUE / 2) {
            throw new ArithmeticException("Overflow occurred while calculating perimeter: ");
        }
        return 2 * sum;
    }
}