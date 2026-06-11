package expression.generic;

import expression.generic.operations.*;

public class GenericTabulator implements Tabulator {
    @Override
    public Object[][][] tabulate(
            String mode, String expression,
            int x1, int x2, int y1, int y2, int z1, int z2
    ) throws Exception {
        GenericOperation<?> ops = switch (mode) {
            case "i" -> new CheckedIntOperation();
            case "d" -> new DoubleOperation();
            case "bi" -> new BigIntegerOperation();
            default -> throw new IllegalArgumentException("Unsupported mode: " + mode);
        };
        return evaluate(ops, expression, x1, x2, y1, y2, z1, z2);
    }

    private <T> Object[][][] evaluate(GenericOperation<T> ops, String expression, int x1, int x2, int y1, int y2, int z1, int z2) throws Exception {
        GenericExpressionParser<T> parser = new GenericExpressionParser<>(ops);
        GenericExpression<T> expr = parser.parse(expression);

        Object[][][] result = new Object[x2 - x1 + 1][y2 - y1 + 1][z2 - z1 + 1];

        for (int i = 0; i <= x2 - x1; i++) {
            int x = x1 + i;
            for (int j = 0; j <= y2 - y1; j++) {
                int y = y1 + j;
                for (int k = 0; k <= z2 - z1; k++) {
                    int z = z1 + k;
                    try {
                        T value = expr.evaluate(ops.convert(x), ops.convert(y), ops.convert(z));
                        result[i][j][k] = value;
                    } catch (ArithmeticException e) {
                        result[i][j][k] = null;
                    }
                }
            }
        }
        return result;
    }
}