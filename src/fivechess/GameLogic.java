package fivechess;

import java.util.ArrayList;
import java.util.List;

/**
 * 游戏逻辑控制类
 */
public class GameLogic {
    public static final int BOARD_SIZE = 15;
    private Piece[][] board;
    private boolean isBlackTurn;
    private boolean gameOver;
    private Player blackPlayer;
    private Player whitePlayer;
    private List<Piece> pieceList;
    private List<int[]> winLine;

    // 游戏模式
    public enum GameMode {
        HUMAN_VS_HUMAN,  // 人人对战
        HUMAN_VS_AI      // 人机对战
    }

    private GameMode gameMode;
    private AI ai;
    private boolean aiIsBlack;
    private boolean isNetworkMode;

    public GameLogic() {
        initialize();
    }

    public void initialize() {
        board = new Piece[BOARD_SIZE][BOARD_SIZE];
        isBlackTurn = true;
        gameOver = false;
        pieceList = new ArrayList<>();
        winLine = new ArrayList<>();
        blackPlayer = new Player("玩家1", true);
        whitePlayer = new Player("玩家2", false);
        isNetworkMode = false;

        // 默认模式：人人对战
        gameMode = GameMode.HUMAN_VS_HUMAN;
        ai = null;
        aiIsBlack = false;
    }

    /**
     * 设置游戏模式
     */
    public void setGameMode(GameMode mode, int aiDifficulty) {
        this.gameMode = mode;

        if (mode == GameMode.HUMAN_VS_AI) {
            this.ai = new AI(this, aiDifficulty);
            // AI执白方
            this.aiIsBlack = false;

            blackPlayer.setName("玩家");
            whitePlayer.setName("电脑");
        } else { // HUMAN_VS_HUMAN
            blackPlayer.setName("玩家1");
            whitePlayer.setName("玩家2");
            this.ai = null;
        }
    }

    /**
     * 设置网络游戏模式
     */
    public void setNetworkMode(boolean isNetworkMode) {
        this.isNetworkMode = isNetworkMode;
        if (isNetworkMode) {
            // 网络模式下，设置为双人对战
            gameMode = GameMode.HUMAN_VS_HUMAN;
            blackPlayer.setName("黑方玩家");
            whitePlayer.setName("白方玩家");
            this.ai = null;
        }
    }

    /**
     * AI自动落子
     */
    public boolean aiMove() {
        if (ai == null || gameOver || isNetworkMode) {
            return false;
        }

        // 检查是否轮到AI（AI执白）
        if (!isBlackTurn) { // 当前是白棋回合
            int[] move = ai.getNextMove();
            if (move != null) {
                return placePiece(move[0], move[1]);
            }
        }

        return false;
    }

    public boolean placePiece(int x, int y) {
        if (gameOver) return false;
        if (x < 0 || x >= BOARD_SIZE || y < 0 || y >= BOARD_SIZE) return false;
        if (board[x][y] != null) return false;

        Piece piece = new Piece(x, y, isBlackTurn);
        board[x][y] = piece;
        pieceList.add(piece);

        if (checkWin(x, y)) {
            gameOver = true;
            if (isBlackTurn) {
                blackPlayer.addScore(1);
            } else {
                whitePlayer.addScore(1);
            }
        } else if (isBoardFull()) {
            gameOver = true;
        } else {
            isBlackTurn = !isBlackTurn;
        }

        return true;
    }

    public boolean checkWin(int x, int y) {
        boolean isBlack = board[x][y].isBlack();
        winLine.clear();

        int[][] directions = {{1,0}, {0,1}, {1,1}, {1,-1}};

        for (int[] dir : directions) {
            int count = 1;
            List<int[]> line = new ArrayList<>();
            line.add(new int[]{x, y});

            count += countDirection(x, y, dir[0], dir[1], isBlack, line);
            count += countDirection(x, y, -dir[0], -dir[1], isBlack, line);

            if (count >= 5) {
                winLine.addAll(line);
                return true;
            }
        }

        return false;
    }

    private int countDirection(int x, int y, int dx, int dy, boolean isBlack, List<int[]> line) {
        int count = 0;
        int currentX = x + dx;
        int currentY = y + dy;

        while (currentX >= 0 && currentX < BOARD_SIZE &&
                currentY >= 0 && currentY < BOARD_SIZE) {
            if (board[currentX][currentY] != null &&
                    board[currentX][currentY].isBlack() == isBlack) {
                count++;
                line.add(new int[]{currentX, currentY});
                currentX += dx;
                currentY += dy;
            } else {
                break;
            }
        }

        return count;
    }

    public boolean isBoardFull() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean undo() {
        if (pieceList.isEmpty() || gameOver) return false;

        int steps = Math.min(pieceList.size(), 2);
        for (int i = 0; i < steps; i++) {
            Piece lastPiece = pieceList.remove(pieceList.size() - 1);
            board[lastPiece.getX()][lastPiece.getY()] = null;
        }

        if (steps == 1) {
            isBlackTurn = !isBlackTurn;
        } else if (steps == 2) {
            // 撤销两步，回合不变
        }

        winLine.clear();
        gameOver = false;
        return true;
    }

    public void restart() {
        initialize();
    }

    public void surrender() {
        if (gameOver) return;
        gameOver = true;
        if (isBlackTurn) {
            whitePlayer.addScore(1);
        } else {
            blackPlayer.addScore(1);
        }
    }

    public boolean isGameOver() { return gameOver; }
    public boolean isBlackTurn() { return isBlackTurn; }
    public Player getBlackPlayer() { return blackPlayer; }
    public Player getWhitePlayer() { return whitePlayer; }
    public Player getCurrentPlayer() {
        return isBlackTurn ? blackPlayer : whitePlayer;
    }
    public List<int[]> getWinLine() { return winLine; }
    public Piece[][] getBoard() { return board; }
    public List<Piece> getPieceList() { return pieceList; }
    public GameMode getGameMode() { return gameMode; }
    public boolean isAITurn() {
        return gameMode == GameMode.HUMAN_VS_AI && !isBlackTurn;
    }
    public boolean isNetworkMode() { return isNetworkMode; }

    public Player getWinner() {
        if (!gameOver) return null;
        if (isBoardFull() && winLine.isEmpty()) return null;
        return isBlackTurn ? blackPlayer : whitePlayer;
    }
}