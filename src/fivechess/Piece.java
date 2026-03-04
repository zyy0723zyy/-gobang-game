package fivechess;

import java.awt.Color;

/**
 * 棋子类
 */
public class Piece {
    private Color color;
    private int x;
    private int y;
    private boolean isBlack;

    public Piece(int x, int y, boolean isBlack) {
        this.x = x;
        this.y = y;
        this.isBlack = isBlack;
        this.color = isBlack ? Color.BLACK : Color.WHITE;
    }

    public Color getColor() { return color; }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isBlack() { return isBlack; }

    @Override
    public String toString() {
        return String.format("Piece(%d,%d,%s)", x, y, isBlack ? "Black" : "White");
    }
}