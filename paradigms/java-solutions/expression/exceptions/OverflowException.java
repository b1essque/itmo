package expression.exceptions;

public abstract class OverflowException extends ExpressionException {
    public OverflowException(String operation, String arg) {
        super("Overflow in " + operation + " with argument " + arg);
    }
}