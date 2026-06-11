package game;

import java.util.Random;

public class RandomPlayer implements Player {
    private final Random random;

    public RandomPlayer(final Random random) {
        this.random = random;
    }

    public RandomPlayer() {
        this(new Random());
    }

    @Override
    public Move move(final Position position, final Cell cell) {
        while (true) {
            int m = position.getRows();
            int n = position.getColumns();

            for (int r = 0; r < 100; r++) {
                int randomRow = random.nextInt(m);
                int randomCol = random.nextInt(n);
                Move move = new Move(randomRow, randomCol, cell);
                if (position.isValid(move)) {
                    return move;
                }
            }
        }
    }
}
