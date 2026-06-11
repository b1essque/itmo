package ru.itmo.wp.web.page;

import ru.itmo.wp.web.exception.RedirectException;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@SuppressWarnings({"unused", "RedundantSuppression"})
public class TicTacToePage {
    private static final String SESSION_ATTRIBUTE = "tic_tac_toe";
    private static final String CROSS_SYMBOL = "X";
    private static final String NOUGHT_SYMBOL = "O";
    private static final int BOARD_SIZE = 3;

    public enum Phase {
        RUNNING, WON_X, WON_O, DRAW
    }

    public static class State {
        private final int size = BOARD_SIZE;
        private final String[][] cells = new String[size][size];
        private boolean crossesMove = true;
        private Phase phase = Phase.RUNNING;

        public int getSize() {
            return size;
        }

        public String[][] getCells() {
            return cells;
        }

        public boolean isCrossesMove() {
            return crossesMove;
        }

        public Phase getPhase() {
            return phase;
        }

        public void setCrossesMove(boolean crossesMove) {
            this.crossesMove = crossesMove;
        }

        public void setPhase(Phase phase) {
            this.phase = phase;
        }

        public String getCell(int row, int col) {
            return cells[row][col];
        }

        public void setCell(int row, int col, String value) {
            cells[row][col] = value;
        }

        public boolean isCellEmpty(int row, int col) {
            return cells[row][col] == null;
        }

        public boolean isValidMove(int row, int col) {
            return row >= 0 && row < size && col >= 0 && col < size && isCellEmpty(row, col);
        }
    }

    private static class MoveCoordinates {
        final int row;
        final int col;

        MoveCoordinates(int row, int col) {
            this.row = row;
            this.col = col;
        }
    }

    private void saveStateAndPutInView(State state, HttpServletRequest request, Map<String, Object> view) {
        request.getSession().setAttribute(SESSION_ATTRIBUTE, state);
        view.put("state", state);
    }

    private void action(HttpServletRequest request, Map<String, Object> view) {
        State state = getStateFromSession(request);
        if (state == null) {
            state = new State();
        }
        saveStateAndPutInView(state, request, view);
    }

    private void onMove(HttpServletRequest request, Map<String, Object> view) {
        State state = getOrCreateValidState(request);

        if (processMove(request, state)) {
            checkGameState(state);
        }

        saveStateAndPutInView(state, request, view);
        throw new RedirectException("/ticTacToe");
    }

    private void newGame(HttpServletRequest request, Map<String, Object> view) {
        State state = new State();
        saveStateAndPutInView(state, request, view);
    }

    private State getOrCreateValidState(HttpServletRequest request) {
        State state = getStateFromSession(request);
        if (state == null || state.getPhase() != Phase.RUNNING) {
            state = new State();
        }
        return state;
    }

    private boolean processMove(HttpServletRequest request, State state) {
        for (String paramName : request.getParameterMap().keySet()) {
            if (paramName.startsWith("cell_")) {
                MoveCoordinates coords = parseMoveCoordinates(paramName);
                if (coords != null) {
                    if (!state.isValidMove(coords.row, coords.col)) {
                        return false;
                    }
                    makeMove(state, coords.row, coords.col);
                    return true;
                }
            }
        }
        return false;
    }


    private MoveCoordinates parseMoveCoordinates(String paramName) {
        String coordinates = paramName.substring(5);
        if (coordinates.length() == 2) {
            int row = coordinates.charAt(0) - '0';
            int col = coordinates.charAt(1) - '0';
            return new MoveCoordinates(row, col);
        }
        return null;
    }

    private void makeMove(State state, int row, int col) {
        String symbol = state.isCrossesMove() ? CROSS_SYMBOL : NOUGHT_SYMBOL;
        state.setCell(row, col, symbol);
        state.setCrossesMove(!state.isCrossesMove());
    }

    private State getStateFromSession(HttpServletRequest request) {
        return (State) request.getSession().getAttribute(SESSION_ATTRIBUTE);
    }

    private void checkGameState(State state) {
        Phase winnerPhase = checkWinner(state);
        if (winnerPhase != null) {
            state.setPhase(winnerPhase);
            return;
        }

        if (isBoardFull(state)) {
            state.setPhase(Phase.DRAW);
        }
    }

    private Phase checkWinner(State state) {
        for (int i = 0; i < state.getSize(); i++) {
            Phase rowWinner = checkLine(state, i, 0, 0, 1);
            if (rowWinner != null) return rowWinner;

            Phase colWinner = checkLine(state, 0, i, 1, 0);
            if (colWinner != null) return colWinner;
        }

        Phase mainDiagonal = checkLine(state, 0, 0, 1, 1);
        if (mainDiagonal != null) return mainDiagonal;

        return checkLine(state, 0, state.getSize() - 1, 1, -1);
    }

    private Phase checkLine(State state, int startRow, int startCol, int deltaRow, int deltaCol) {
        String firstCell = state.getCell(startRow, startCol);
        if (firstCell == null) {
            return null;
        }
        for (int i = 1; i < state.getSize(); i++) {
            int row = startRow + i * deltaRow;
            int col = startCol + i * deltaCol;
            if (!firstCell.equals(state.getCell(row, col))) {
                return null;
            }
        }

        return firstCell.equals(CROSS_SYMBOL) ? Phase.WON_X : Phase.WON_O;
    }

    private boolean isBoardFull(State state) {
        for (int row = 0; row < state.getSize(); row++) {
            for (int col = 0; col < state.getSize(); col++) {
                if (state.isCellEmpty(row, col)) {
                    return false;
                }
            }
        }
        return true;
    }
}