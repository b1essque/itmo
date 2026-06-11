package game;

import java.util.Arrays;
import java.util.Map;

public class DiamondBoard implements Board, Position {
    private static final Map<Cell, Character> SYMBOLS = Map.of(
            Cell.X, 'X',
            Cell.O, 'O',
            Cell.E, '.'
    );

    private final Cell[][] cells;
    private final boolean[][] isDiamondCell;
    private final int m;
    private final int n;
    private final int k;
    private Cell turn;

    public DiamondBoard(int m, int n, int k) {
        this.m = m;
        this.n = n;
        this.k = k;
        this.cells = new Cell[m][n];
        this.isDiamondCell = new boolean[m][n];

        for (Cell[] row : cells) {
            Arrays.fill(row, Cell.E);
        }
        makeDiamondBoard();
        turn = Cell.X;
    }

    private void makeDiamondBoard() {
        int center = (m - 1) / 2;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                int distance = Math.abs(center - i) + Math.abs(center - j);
                isDiamondCell[i][j] = distance <= center;
            }
        }
    }

    @Override
    public Position getPosition() {
        return this;
    }

    @Override
    public Cell getCell() {
        return turn;
    }

    @Override
    public Result makeMove(final Move move) {
        if (!isValid(move)) {
            throw new IllegalArgumentException("Move " + move + " is invalid");
        }

        cells[move.getRow()][move.getColumn()] = move.getValue();

        if (checkWin(move.getRow(), move.getColumn())) {
            return Result.WIN;
        }

        boolean isDraw = true;
        int i = 0;
        while (i < m) {
            int j = 0;
            while (j < n) {
                if (cells[i][j] == Cell.E) {
                    isDraw = false;
                    break;
                }
                j++;
            }
            if (!isDraw) {
                break;
            }
            i++;
        }

        if (isDraw) {
            return Result.DRAW;
        }

        turn = (turn == Cell.X) ? Cell.O : Cell.X;
        return Result.UNKNOWN;
    }

    private boolean checkWin(int row, int col) {
        return checkLine(row, col, 1, 0) ||
                checkLine(row, col, 0, 1) ||
                checkLine(row, col, 1, 1) ||
                checkLine(row, col, 1, -1);
    }

    private boolean checkLine(int row, int col, int dRow, int dCol) {
        int count = 1;
        count += countCells(row, col, dRow, dCol);
        count += countCells(row, col, -dRow, -dCol);
        return count >= k;
    }

    private int countCells(int row, int col, int dRow, int dCol) {
        int count = 0;
        int r = row + dRow;
        int c = col + dCol;
        while (r >= 0 && r < m && c >= 0 && c < n && cells[r][c] == turn && isDiamondCell[r][c]) {
            count++;
            r += dRow;
            c += dCol;
        }
        return count;
    }

    @Override
    public boolean isValid(final Move move) {
        return move.getRow() >= 0 && move.getRow() < m
                && move.getColumn() >= 0 && move.getColumn() < n
                && isDiamondCell[move.getRow()][move.getColumn()]
                && cells[move.getRow()][move.getColumn()] == Cell.E
                && turn == move.getValue();
    }

    @Override
    public Cell getCell(final int r, final int c) {
        return cells[r][c];
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder();

        sb.append("  ");
        for (int c = 0; c < n; c++) {
            sb.append(String.format("%2d ", c));
        }
        sb.append("\n");

        for (int r = 0; r < m; r++) {
            sb.append(String.format("%2d ", r));

            for (int c = 0; c < n; c++) {
                if (isDiamondCell[r][c]) {
                    sb.append(String.format("%-3s", SYMBOLS.get(cells[r][c])));
                } else {
                    sb.append("   ");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    @Override
    public int getRows() {
        return m;
    }

    @Override
    public int getColumns() {
        return n;
    }
}
