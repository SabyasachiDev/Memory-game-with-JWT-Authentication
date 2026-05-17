import java.util.Random;
import java.util.Scanner;

public class Sudoku {

    private static final int SIZE = 9;
    private static final int EMPTY = 0;

    private final int[][] board = new int[SIZE][SIZE];
    private final int[][] solution = new int[SIZE][SIZE];

    public static void main(String[] args) {
        Sudoku game = new Sudoku();
        game.run();
    }

    private void run() {
        generateFullSolution();
        copyBoard(solution, board);
        removeCellsForPuzzle(45); // higher number -> harder puzzle

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Welcome to Sudoku!");
            System.out.println("Enter moves as: row col value (1-9), or 0 0 0 to quit.");

            while (true) {
                printBoard(board);

                if (isComplete(board)) {
                    System.out.println("Congratulations! You solved the puzzle!");
                    break;
                }

                System.out.print("Your move (row col value): ");
                int row = readInt(scanner);
                int col = readInt(scanner);
                int value = readInt(scanner);

                if (row == 0 && col == 0 && value == 0) {
                    System.out.println("Goodbye!");
                    break;
                }

                if (!isInRange(row) || !isInRange(col) || !isInRange(value)) {
                    System.out.println("Values must be between 1 and 9. Try again.\n");
                    continue;
                }

                row--;
                col--;

                if (solution[row][col] != 0 && board[row][col] != 0 && board[row][col] != solution[row][col]) {
                    // This situation should not occur with our generator, but keep the guard.
                    System.out.println("This cell is fixed and cannot be changed.\n");
                    continue;
                }

                if (!isValidMove(board, row, col, value)) {
                    System.out.println("Invalid move (conflicts with row, column, or box). Try again.\n");
                    continue;
                }

                board[row][col] = value;
            }
        }
    }

    private int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private boolean isInRange(int v) {
        return v >= 1 && v <= 9;
    }

    private void printBoard(int[][] b) {
        System.out.println("   1 2 3   4 5 6   7 8 9");
        System.out.println(" +-------+-------+-------+");
        for (int r = 0; r < SIZE; r++) {
            System.out.print((r + 1) + "| ");
            for (int c = 0; c < SIZE; c++) {
                int val = b[r][c];
                System.out.print((val == EMPTY ? "." : val) + " ");
                if (c % 3 == 2) {
                    System.out.print("| ");
                }
            }
            System.out.println();
            if (r % 3 == 2) {
                System.out.println(" +-------+-------+-------+");
            }
        }
    }

    private void generateFullSolution() {
        fillBoard(solution, 0, 0);
    }

    private boolean fillBoard(int[][] b, int row, int col) {
        if (row == SIZE) {
            return true;
        }
        int nextRow = col == SIZE - 1 ? row + 1 : row;
        int nextCol = col == SIZE - 1 ? 0 : col + 1;

        int[] numbers = shuffledNumbers();
        for (int n : numbers) {
            if (isValidMove(b, row, col, n)) {
                b[row][col] = n;
                if (fillBoard(b, nextRow, nextCol)) {
                    return true;
                }
            }
        }
        b[row][col] = EMPTY;
        return false;
    }

    private int[] shuffledNumbers() {
        int[] nums = new int[SIZE];
        for (int i = 0; i < SIZE; i++) {
            nums[i] = i + 1;
        }
        Random rand = new Random();
        for (int i = SIZE - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int tmp = nums[i];
            nums[i] = nums[j];
            nums[j] = tmp;
        }
        return nums;
    }

    private boolean isValidMove(int[][] b, int row, int col, int value) {
        if (b[row][col] != EMPTY && b[row][col] == value) {
            return true;
        }

        // row
        for (int c = 0; c < SIZE; c++) {
            if (c != col && b[row][c] == value) {
                return false;
            }
        }
        // column
        for (int r = 0; r < SIZE; r++) {
            if (r != row && b[r][col] == value) {
                return false;
            }
        }
        // box
        int boxRow = (row / 3) * 3;
        int boxCol = (col / 3) * 3;
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {
                if ((r != row || c != col) && b[r][c] == value) {
                    return false;
                }
            }
        }
        return true;
    }

    private void removeCellsForPuzzle(int toRemove) {
        Random rand = new Random();
        int removed = 0;
        while (removed < toRemove) {
            int r = rand.nextInt(SIZE);
            int c = rand.nextInt(SIZE);
            if (board[r][c] != EMPTY) {
                board[r][c] = EMPTY;
                removed++;
            }
        }
    }

    private boolean isComplete(int[][] b) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (b[r][c] == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    private void copyBoard(int[][] from, int[][] to) {
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(from[r], 0, to[r], 0, SIZE);
        }
    }
}
