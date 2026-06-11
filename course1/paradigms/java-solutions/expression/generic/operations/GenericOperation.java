package expression.generic.operations;

public interface GenericOperation<T> {
    T add(T a, T b) throws ArithmeticException;
    T subtract(T a, T b) throws ArithmeticException;
    T multiply(T a, T b) throws ArithmeticException;
    T divide(T a, T b) throws ArithmeticException;
    T negate(T a) throws ArithmeticException;
    T parseConstant(String constant);
    T convert(int value);
    T area(T a, T b) throws ArithmeticException;
    T perimeter(T a, T b) throws ArithmeticException;
}