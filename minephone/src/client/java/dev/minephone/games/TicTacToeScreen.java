package dev.minephone.games;

import dev.minephone.screen.PhoneScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TicTacToeScreen extends PhoneScreen {
    private static final int[][] LINES = {{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
    private final char[] board = new char[9];
    private final Random random = new Random();

    public TicTacToeScreen() {
        super("TicTacToe");
        reset();
    }

    private void reset() { java.util.Arrays.fill(board, ' '); }

    private char winner() {
        for (int[] l : LINES) {
            if (board[l[0]] != ' ' && board[l[0]] == board[l[1]] && board[l[1]] == board[l[2]]) return board[l[0]];
        }
        return ' ';
    }

    private boolean full() {
        for (char c : board) if (c == ' ') return false;
        return true;
    }

    private void move(int cell) {
        if (board[cell] != ' ' || winner() != ' ') return;
        board[cell] = 'X';
        if (winner() != ' ' || full()) return;
        board[botMove()] = 'O';
    }

    /** Win if possible, else block, else center, else random. Beatable on purpose. */
    private int botMove() {
        for (char side : new char[]{'O', 'X'}) {
            for (int i = 0; i < 9; i++) {
                if (board[i] != ' ') continue;
                board[i] = side;
                boolean wins = winner() == side;
                board[i] = ' ';
                if (wins) return i;
            }
        }
        if (board[4] == ' ') return 4;
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (board[i] == ' ') free.add(i);
        return free.get(random.nextInt(free.size()));
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        for (int i = 0; i < 9; i++) {
            int x = 14 + i % 3 * 35, y = 40 + i / 3 * 35, cell = i;
            g.fill(x, y, x + 32, y + 32, GREY);
            g.centeredText(font, String.valueOf(board[i]), x + 16, y + 12, 0xFFFFFFFF);
            spot(x, y, 32, 32, () -> move(cell));
        }
        String status = winner() == 'X' ? "You win" : winner() == 'O' ? "Bot wins" : full() ? "Draw" : "Your turn (X)";
        g.centeredText(font, status, W / 2, 154, textColor());
        button(g, 35, 174, 60, "New game", BLUE, this::reset);
    }
}
