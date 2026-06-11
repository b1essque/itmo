package game;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
            Scanner scanner = new Scanner(System.in);
            while (true) {
                try {
                    System.out.print("Enter number of rows: ");
                    int m = scanner.nextInt();

                    System.out.print("Enter number of columns: ");
                    int n = scanner.nextInt();

                    System.out.print("Enter number of elements in a row: ");
                    int k = scanner.nextInt();

                    System.out.print("Choose board type: 1 for board, 2 for diamond board ");
                    int playerBoard = scanner.nextInt();

                    final Game game = new Game(false, new HumanPlayer(), new HumanPlayer());
                    int result;
                    do {
                        Board board = null;
                        if (playerBoard == 1) {
                            board = new TicTacToeBoard(m, n, k);
                        } else if (playerBoard == 2) {
                            board = new DiamondBoard(m, n, k);
                        }
                        result = game.play(board);
                        System.out.println("Game result: " + result);
                    } while (result != 0);

                    break;

                }  catch (InputMismatchException e) {
                    System.out.println("Input error " + e.getMessage());
                    scanner.nextLine();
                }
            }
        }
}
