package com.example.connect4game.game.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.example.connect4game.game.Model.Game;

@Service
public class PlayGame {

    public static record Pair<T, U>(T first, U second) {
        public static <T, U> Pair<T, U> of(T first, U second) {
            return new Pair<>(first, second);
        }
    }

    private static final int ROWS = 6;
    private static final int COLUMNS = 7;

    public record MoveResult(
            int gameId,
            int userId,
            int column,
            int row,
            int[][] board,
            boolean win,
            Integer winner,
            boolean draw,
            String message) {
    }

    public record GameState(
            int gameId,
            int[][] board,
            Integer winner,
            boolean draw,
            String message) {
    }

    private final Map<Integer, int[][]> boards = new ConcurrentHashMap<>();
    private final Map<Integer, Integer> winners = new ConcurrentHashMap<>();

    public Map<Integer, Pair<Integer, Integer>> getGameData(int gameId) {
        int[][] board = boards.get(gameId);
        if (board == null) {
            return null;
        }

        Map<Integer, Pair<Integer, Integer>> moves = new HashMap<>();
        int moveNumber = 1;
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                if (board[row][column] != 0) {
                    moves.put(moveNumber++, Pair.of(column, row));
                }
            }
        }
        return moves;
    }

    public GameState startGame(int gameId) {
        int[][] board = new int[ROWS][COLUMNS];
        boards.put(gameId, board);
        winners.remove(gameId);
        return new GameState(gameId, copyBoard(board), null, false, "Game started");
    }

    public GameState getState(int gameId) {
        int[][] board = boards.get(gameId);
        if (board == null) {
            return null;
        }
        Integer winner = winners.get(gameId);
        boolean draw = winner == null && isDraw(board);
        String message = winner == null ? (draw ? "Game ended in a draw" : "Game in progress") : "User " + winner + " wins";
        return new GameState(gameId, copyBoard(board), winner, draw, message);
    }

    public MoveResult play(Game game) {
        int column = game.getColumn();
        int userId = game.getUserId();

        if (userId != 1 && userId != 2) {
            throw new IllegalArgumentException("Invalid user: " + userId);
        }
        if (column < 0 || column >= 7) {
            throw new IllegalArgumentException("Invalid column: " + column);
        }
        if (winners.containsKey(game.getGameId())) {
            throw new IllegalStateException("Game already finished. Start a new game.");
        }

        int[][] board = boards.get(game.getGameId());
        if (board == null) {
            board = startGame(game.getGameId()).board();
            boards.put(game.getGameId(), copyBoard(board));
        }

        int row = dropPiece(board, column, userId);
        boolean win = checkWin(board, row, column, userId);
        if (win) {
            winners.put(game.getGameId(), userId);
        }

        boolean draw = !win && isDraw(board);
        String message = win ? "User " + userId + " wins" : (draw ? "Game ended in a draw" : "Move accepted");
        return new MoveResult(game.getGameId(), userId, column, row, copyBoard(board), win, win ? userId : null, draw,
                message);
    }

    private int dropPiece(int[][] board, int column, int userId) {
        for (int row = 0; row < ROWS; row++) {
            if (board[row][column] == 0) {
                board[row][column] = userId;
                return row;
            }
        }
        throw new IllegalArgumentException("Invalid move: Column " + column + " is already full.");
    }

    public boolean checkWin(int[][] board, int row, int column, int userId) {
        int countHorizontal = countInDirection(board, row, column, 0, 1, userId)
                + countInDirection(board, row, column, 0, -1, userId) + 1;
        int countVertical = countInDirection(board, row, column, 1, 0, userId)
                + countInDirection(board, row, column, -1, 0, userId) + 1;
        int countDiagonal1 = countInDirection(board, row, column, 1, 1, userId)
                + countInDirection(board, row, column, -1, -1, userId) + 1;
        int countDiagonal2 = countInDirection(board, row, column, 1, -1, userId)
                + countInDirection(board, row, column, -1, 1, userId) + 1;

        return countHorizontal >= 4 || countVertical >= 4 || countDiagonal1 >= 4 || countDiagonal2 >= 4;
    }

    private int countInDirection(int[][] board, int row, int column, int dr, int dc, int userId) {
        int count = 0;
        int r = row + dr;
        int c = column + dc;

        while (r >= 0 && r < ROWS && c >= 0 && c < COLUMNS && board[r][c] == userId) {
            count++;
            r += dr;
            c += dc;
        }

        return count;
    }

    private boolean isDraw(int[][] board) {
        for (int column = 0; column < COLUMNS; column++) {
            if (board[ROWS - 1][column] == 0) {
                return false;
            }
        }
        return true;
    }

    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[ROWS][COLUMNS];
        for (int row = 0; row < ROWS; row++) {
            System.arraycopy(board[row], 0, copy[row], 0, COLUMNS);
        }
        return copy;
    }
}
