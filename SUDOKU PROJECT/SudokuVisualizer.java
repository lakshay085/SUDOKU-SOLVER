import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class SudokuVisualizer extends JFrame {
    private static final int SIZE = 9;
    private JTextField[][] cells = new JTextField[SIZE][SIZE];
    private SudokuSolver solver;
    private Set<Point> generatedCells = new HashSet<>(); // To track generated cells

    public SudokuVisualizer() {
        setTitle("Sudoku Solver Visualizer");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel gridPanel = new JPanel(new GridLayout(SIZE, SIZE));
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col] = new JTextField();
                cells[row][col].setHorizontalAlignment(JTextField.CENTER);
                cells[row][col].setFont(new Font("Arial", Font.BOLD, 20));
                gridPanel.add(cells[row][col]);
            }
        }

        solver = new SudokuSolver(this);

        JButton solveButton = new JButton("Solve");
        solveButton.addActionListener(e -> {
            int[][] board = getBoardFromCells();
            new Thread(() -> {
                if (solver.solve(board)) {
                    updateCellsFromBoard(board);
                } else {
                    JOptionPane.showMessageDialog(this, "No solution exists!");
                }
            }).start();
        });

        JButton generateButton = new JButton("Generate Puzzle");
        generateButton.addActionListener(e -> generatePuzzle());

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearBoard());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(solveButton);
        buttonPanel.add(generateButton);
        buttonPanel.add(clearButton);

        add(gridPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private int[][] getBoardFromCells() {
        int[][] board = new int[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                String text = cells[row][col].getText();
                if (text.isEmpty()) {
                    board[row][col] = 0;
                } else {
                    board[row][col] = Integer.parseInt(text);
                }
            }
        }
        return board;
    }

    private void updateCellsFromBoard(int[][] board) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (!generatedCells.contains(new Point(row, col))) {
                    cells[row][col].setForeground(Color.GREEN); // Change color for solver-filled cells
                }
                cells[row][col].setText(board[row][col] == 0 ? "" : String.valueOf(board[row][col]));
            }
        }
    }

    public void updateCell(int row, int col, int value) {
        SwingUtilities.invokeLater(() -> {
            if (!generatedCells.contains(new Point(row, col))) {
                cells[row][col].setForeground(Color.GREEN); // Change color for solver-filled cells
            }
            cells[row][col].setText(value == 0 ? "" : String.valueOf(value));
        });
    }

    private void generatePuzzle() {
        Random random = new Random();
        int[][] board = new int[SIZE][SIZE];
        clearBoard();
        generatedCells.clear(); // Clear previous generated cells

        for (int i = 0; i < SIZE * 3; i++) {
            int row = random.nextInt(SIZE);
            int col = random.nextInt(SIZE);
            int num = random.nextInt(SIZE) + 1;

            if (solver.isValid(board, row, col, num)) {
                board[row][col] = num;
                cells[row][col].setText(String.valueOf(num));
                cells[row][col].setForeground(Color.BLACK); // Keep initial cells black
                generatedCells.add(new Point(row, col)); // Track generated cells
            }
        }
    }

    private void clearBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col].setText("");
                cells[row][col].setForeground(Color.BLACK); // Reset color to black
            }
        }
    }

    public static void main(String[] args) {
        new SudokuVisualizer();
    }
}
