/*
 * LeetCode 36 - Valid Sudoku (Medium)
 *
 * Determine if a 9 x 9 Sudoku board is valid. Only the filled cells need to be
 * validated, according to these rules:
 *   - each row contains the digits 1-9 without repetition
 *   - each column contains the digits 1-9 without repetition
 *   - each of the nine 3 x 3 sub-boxes contains the digits 1-9 without repetition
 * Empty cells are marked with '.'. The board is NOT checked for being solvable.
 *
 * Approach: one pass over the board. Keep a "seen" flag for each row, column,
 * and box. Box index for cell (r, c) is (r / 3) * 3 + (c / 3). If a digit is
 * already flagged in its row, column, or box, the board is invalid.
 *
 * Time:  O(1)   the board is always 9 x 9 (81 cells)
 * Space: O(1)   fixed-size flag arrays
 */
public class ValidSudoku {

    public boolean isValidSudoku(char[][] board) {
        boolean[][] rows = new boolean[9][9];
        boolean[][] columns = new boolean[9][9];
        boolean[][] boxes = new boolean[9][9];

        for(int r=0; r<9 ;r++){
            for(int c=0; c<9; c++) {
                
                char ch = board[r][c];
                if(ch == '.') continue;
                int d = ch - '1';
                int box = (r/3)*3 + (c/3);
                
                if(rows[r][d] || columns[c][d] || boxes[box][d]) {
                    return false;
                }
                rows[r][d] = true;
                columns[c][d] = true;
                boxes[box][d] = true;
            }
        }
        return true;
    }

    // ---------- Test runner: Run / Debug this file ----------
    public static void main(String[] args) {
        ValidSudoku sol = new ValidSudoku();

        // Valid board (LeetCode example 1)
        char[][] valid = {
            {'5','3','.','.','7','.','.','.','.'},
            {'6','.','.','1','9','5','.','.','.'},
            {'.','9','8','.','.','.','.','6','.'},
            {'8','.','.','.','6','.','.','.','3'},
            {'4','.','.','8','.','3','.','.','1'},
            {'7','.','.','.','2','.','.','.','6'},
            {'.','6','.','.','.','.','2','8','.'},
            {'.','.','.','4','1','9','.','.','5'},
            {'.','.','.','.','8','.','.','7','9'}
        };

        // Invalid: the top-left box has two 8s (LeetCode example 2)
        char[][] invalid = {
            {'8','3','.','.','7','.','.','.','.'},
            {'6','.','.','1','9','5','.','.','.'},
            {'.','9','8','.','.','.','.','6','.'},
            {'8','.','.','.','6','.','.','.','3'},
            {'4','.','.','8','.','3','.','.','1'},
            {'7','.','.','.','2','.','.','.','6'},
            {'.','6','.','.','.','.','2','8','.'},
            {'.','.','.','4','1','9','.','.','5'},
            {'.','.','.','.','8','.','.','7','9'}
        };

        check(sol, "valid board", valid, true);
        check(sol, "duplicate 8 in top-left box", invalid, false);
    }

    private static void check(ValidSudoku sol, String name, char[][] board, boolean expected) {
        boolean actual = sol.isValidSudoku(board);
        String status = actual == expected ? "PASS" : "FAIL";
        System.out.printf("%s  %s  expected=%b  got=%b%n", status, name, expected, actual);
    }
}
