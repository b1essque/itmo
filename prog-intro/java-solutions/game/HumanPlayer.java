package game;

import java.io.PrintStream;
import java.util.InputMismatchException;
import java.util.Scanner;

public class HumanPlayer implements Player {
    private final PrintStream out;
    private final Scanner in;

    public HumanPlayer(final PrintStream out, final Scanner in) {
        this.out = out;
        this.in = in;
    }

    public HumanPlayer() {
        this(System.out, new Scanner(System.in));
    }

    @Override
    public Move move(final Position position, final Cell cell) {
        while (true) {
            try {
                out.println("Position:");
                out.println(position);
                out.println(cell + "'s move. Enter row and column:");

                int row = in.nextInt();
                int column = in.nextInt();
                Move move = new Move(row, column, cell);

                if (position.isValid(move)) {
                    return move;
                } else {
                    out.println("Move " + move + " is invalid. Try again.");
                }
            } catch (InputMismatchException e) {
                in.nextLine();
                out.println("Invalid input. Enter two numbers.");
            }
        }
    }
}
