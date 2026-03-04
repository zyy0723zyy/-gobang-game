package fivechess;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 棋盘绘制类
 */
public class ChessBoard extends JPanel {
    private static final int MARGIN = 30;
    private static final int GRID_SIZE = 40;
    private static final int PIECE_SIZE = 36;

    private GameLogic gameLogic;
    private boolean isNetworkGame;
    private boolean isMyTurn;
    private StatusUpdater statusUpdater;
    private AIController aiController;
    private NetworkGame networkGame;

    public interface StatusUpdater {
        void updateStatus();
    }

    public interface AIController {
        void makeAIMove();
    }

    public ChessBoard(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        this.isNetworkGame = false;
        this.isMyTurn = true;

        setPreferredSize(new Dimension(
                MARGIN * 2 + GRID_SIZE * (GameLogic.BOARD_SIZE - 1),
                MARGIN * 2 + GRID_SIZE * (GameLogic.BOARD_SIZE - 1)
        ));
        setBackground(new Color(220, 179, 92));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    public void setNetworkGame(NetworkGame networkGame) {
        this.networkGame = networkGame;
    }

    private void handleMouseClick(int mouseX, int mouseY) {
        // 如果是网络游戏且不是自己的回合，显示提示
        if (isNetworkGame && !isMyTurn) {
            JOptionPane.showMessageDialog(this,
                    "请等待对方落子...",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 如果轮到AI，忽略玩家点击
        if (gameLogic.isAITurn() && !isNetworkGame) {
            return;
        }

        // 如果游戏已结束，不允许落子
        if (gameLogic.isGameOver()) {
            JOptionPane.showMessageDialog(this,
                    "游戏已结束，请重新开始",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Point boardPos = getBoardPosition(mouseX, mouseY);
        if (boardPos == null) {
            // 点击位置无效
            return;
        }

        int x = boardPos.x;
        int y = boardPos.y;

        boolean success = gameLogic.placePiece(x, y);
        if (success) {
            repaint();
            Toolkit.getDefaultToolkit().beep(); // 播放音效

            if (statusUpdater != null) {
                statusUpdater.updateStatus();
            }

            // 如果是网络游戏，发送落子消息
            if (isNetworkGame && networkGame != null && networkGame.isConnected()) {
                networkGame.sendMove(x, y);
            }

            // 检查游戏是否结束
            if (gameLogic.isGameOver()) {
                handleGameOver();
                return;
            }

            // 人机对战：玩家落子后，AI自动落子
            if (gameLogic.getGameMode() == GameLogic.GameMode.HUMAN_VS_AI &&
                    !gameLogic.isGameOver() && !isNetworkGame) {
                SwingUtilities.invokeLater(() -> {
                    if (aiController != null) {
                        aiController.makeAIMove();
                    }
                });
            }
        }
    }

    private void handleGameOver() {
        Player winner = gameLogic.getWinner();
        String message = (winner != null) ?
                String.format("恭喜 %s 获胜！", winner.getName()) :
                "游戏结束，平局！";

        int option = JOptionPane.showConfirmDialog(
                this,
                message + "\n是否重新开始？",
                "游戏结束",
                JOptionPane.YES_NO_OPTION
        );

        if (option == JOptionPane.YES_OPTION) {
            gameLogic.restart();
            repaint();
            if (statusUpdater != null) {
                statusUpdater.updateStatus();
            }

            // 网络游戏中，发送重新开始消息
            if (isNetworkGame && networkGame != null && networkGame.isConnected()) {
                networkGame.sendRestartRequest();
            }
        }
    }

    private Point getBoardPosition(int mouseX, int mouseY) {
        // 计算最近的网格点
        int gridX = Math.round((mouseX - MARGIN) / (float) GRID_SIZE);
        int gridY = Math.round((mouseY - MARGIN) / (float) GRID_SIZE);

        // 检查边界
        if (gridX < 0 || gridX >= GameLogic.BOARD_SIZE ||
                gridY < 0 || gridY >= GameLogic.BOARD_SIZE) {
            return null;
        }

        // 计算精确的网格中心点
        int exactX = MARGIN + gridX * GRID_SIZE;
        int exactY = MARGIN + gridY * GRID_SIZE;

        // 计算点击位置与网格中心的距离
        int distance = (int) Math.sqrt(
                Math.pow(mouseX - exactX, 2) + Math.pow(mouseY - exactY, 2)
        );

        // 如果距离小于阈值，认为点击有效
        return (distance <= GRID_SIZE / 3) ? new Point(gridX, gridY) : null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        drawBoard(g2d);
        drawPieces(g2d);
        drawWinLine(g2d);
        drawCurrentPlayer(g2d);
        drawTurnIndicator(g2d);
    }

    private void drawBoard(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);

        // 绘制横线
        for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
            int y = MARGIN + i * GRID_SIZE;
            g2d.drawLine(MARGIN, y,
                    MARGIN + (GameLogic.BOARD_SIZE - 1) * GRID_SIZE, y);
        }

        // 绘制竖线
        for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
            int x = MARGIN + i * GRID_SIZE;
            g2d.drawLine(x, MARGIN,
                    x, MARGIN + (GameLogic.BOARD_SIZE - 1) * GRID_SIZE);
        }

        // 绘制天元和星位
        int[] points = {3, 7, 11};
        g2d.setColor(Color.BLACK);
        for (int x : points) {
            for (int y : points) {
                if ((x == 7 && y == 7) ||
                        (x == 3 && y == 3) || (x == 3 && y == 11) ||
                        (x == 11 && y == 3) || (x == 11 && y == 11)) {
                    g2d.fillOval(
                            MARGIN + x * GRID_SIZE - 4,
                            MARGIN + y * GRID_SIZE - 4,
                            8, 8
                    );
                }
            }
        }
    }

    private void drawPieces(Graphics2D g2d) {
        Piece[][] board = gameLogic.getBoard();

        for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
            for (int j = 0; j < GameLogic.BOARD_SIZE; j++) {
                if (board[i][j] != null) {
                    drawPiece(g2d, board[i][j]);
                }
            }
        }
    }

    private void drawPiece(Graphics2D g2d, Piece piece) {
        int x = MARGIN + piece.getX() * GRID_SIZE - PIECE_SIZE / 2;
        int y = MARGIN + piece.getY() * GRID_SIZE - PIECE_SIZE / 2;

        // 绘制阴影
        g2d.setColor(new Color(100, 100, 100, 100));
        g2d.fillOval(x + 2, y + 2, PIECE_SIZE, PIECE_SIZE);

        // 绘制棋子渐变
        GradientPaint gradient;
        if (piece.isBlack()) {
            gradient = new GradientPaint(
                    x, y, new Color(50, 50, 50),
                    x + PIECE_SIZE, y + PIECE_SIZE, Color.BLACK
            );
        } else {
            gradient = new GradientPaint(
                    x, y, Color.WHITE,
                    x + PIECE_SIZE, y + PIECE_SIZE, new Color(200, 200, 200)
            );
        }

        g2d.setPaint(gradient);
        g2d.fillOval(x, y, PIECE_SIZE, PIECE_SIZE);

        // 绘制边框
        g2d.setColor(piece.isBlack() ? Color.DARK_GRAY : Color.GRAY);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(x, y, PIECE_SIZE, PIECE_SIZE);

        // 如果是AI的棋子，标记"A"
        if (gameLogic.getGameMode() == GameLogic.GameMode.HUMAN_VS_AI) {
            if ((piece.isBlack() && gameLogic.getBlackPlayer().getName().equals("电脑")) ||
                    (!piece.isBlack() && gameLogic.getWhitePlayer().getName().equals("电脑"))) {
                g2d.setColor(Color.RED);
                g2d.setFont(new Font("Arial", Font.BOLD, 12));
                g2d.drawString("A", x + PIECE_SIZE/2 - 4, y + PIECE_SIZE/2 + 4);
            }
        }

        // 如果是网络游戏，标记棋子
        if (isNetworkGame) {
            g2d.setColor(piece.isBlack() ? Color.CYAN : Color.MAGENTA);
            g2d.setFont(new Font("Arial", Font.BOLD, 10));
            String marker = piece.isBlack() ? "B" : "W";
            g2d.drawString(marker, x + PIECE_SIZE/2 - 3, y + PIECE_SIZE/2 + 3);
        }
    }

    private void drawWinLine(Graphics2D g2d) {
        List<int[]> winLine = gameLogic.getWinLine();
        if (winLine.isEmpty()) return;

        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(3.0f));

        // 绘制获胜棋子的标记
        for (int[] pos : winLine) {
            int centerX = MARGIN + pos[0] * GRID_SIZE;
            int centerY = MARGIN + pos[1] * GRID_SIZE;
            int radius = PIECE_SIZE / 2 + 5;

            g2d.drawOval(centerX - radius, centerY - radius,
                    radius * 2, radius * 2);
        }

        // 绘制获胜连线
        if (winLine.size() >= 2) {
            int[] first = winLine.get(0);
            int[] last = winLine.get(winLine.size() - 1);

            int x1 = MARGIN + first[0] * GRID_SIZE;
            int y1 = MARGIN + first[1] * GRID_SIZE;
            int x2 = MARGIN + last[0] * GRID_SIZE;
            int y2 = MARGIN + last[1] * GRID_SIZE;

            g2d.drawLine(x1, y1, x2, y2);
        }
    }

    private void drawCurrentPlayer(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));

        Player current = gameLogic.getCurrentPlayer();
        String text = String.format("当前回合: %s", current.getName());

        if (gameLogic.isGameOver()) {
            Player winner = gameLogic.getWinner();
            if (winner != null) {
                text = String.format("游戏结束! %s 获胜!", winner.getName());
            } else {
                text = "游戏结束! 平局!";
            }
        } else if (gameLogic.isAITurn()) {
            text += " (AI思考中...)";
        } else if (isNetworkGame && !isMyTurn) {
            text += " (等待对手...)";
        }

        g2d.drawString(text, 10, 20);
    }

    private void drawTurnIndicator(Graphics2D g2d) {
        int indicatorX = getWidth() - 40;
        int indicatorY = 15;

        if (gameLogic.isGameOver()) return;

        // 绘制回合指示棋子
        g2d.setColor(gameLogic.isBlackTurn() ? Color.BLACK : Color.WHITE);
        g2d.fillOval(indicatorX, indicatorY, 20, 20);
        g2d.setColor(Color.GRAY);
        g2d.drawOval(indicatorX, indicatorY, 20, 20);

        // 网络游戏状态提示
        if (isNetworkGame) {
            String playerText = isMyTurn ? "你的回合" : "对方回合";
            g2d.setColor(isMyTurn ? Color.BLUE : Color.RED);
            g2d.setFont(new Font("微软雅黑", Font.PLAIN, 10));
            g2d.drawString(playerText, indicatorX - 10, indicatorY + 40);
        }
    }

    public void setNetworkGame(boolean isNetworkGame) {
        this.isNetworkGame = isNetworkGame;
    }

    public void setMyTurn(boolean myTurn) {
        isMyTurn = myTurn;
        repaint();
    }

    public void setStatusUpdater(StatusUpdater statusUpdater) {
        this.statusUpdater = statusUpdater;
    }

    public void setAIController(AIController aiController) {
        this.aiController = aiController;
    }

    public StatusUpdater getStatusUpdater() {
        return statusUpdater;
    }

    public boolean isMyTurn() {
        return isMyTurn;
    }
}