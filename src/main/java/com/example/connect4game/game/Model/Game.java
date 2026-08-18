package com.example.connect4game.game.Model;

public class Game {

    int gameId;
    int userId;
    int column;
    int row;

    public Game() {
    }

    public Game(int gameId, int userId, int column, int row) {
        this.gameId = gameId;
        this.userId = userId;
        this.column = column;
        this.row = row;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getColumn() {
        return column;
    }

    public void setColumn(int column) {
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }
}
