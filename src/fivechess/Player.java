package fivechess;

import java.awt.Color;

/**
 * 玩家类
 */
public class Player {
    private String name;
    private Color color;
    private boolean isBlack;
    private int score;

    public Player(String name, boolean isBlack) {
        this.name = name;
        this.isBlack = isBlack;
        this.color = isBlack ? Color.BLACK : Color.WHITE;
        this.score = 0;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Color getColor() { return color; }
    public boolean isBlack() { return isBlack; }
    public int getScore() { return score; }

    public void setScore(int score) { this.score = score; }
    public void addScore(int points) { this.score += points; }

    @Override
    public String toString() {
        return String.format("%s (%s)", name, isBlack ? "黑棋" : "白棋");
    }
}