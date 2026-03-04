package fivechess;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 五子棋AI类
 */
public class AI {
    private GameLogic gameLogic;
    private int difficulty;  // 难度级别：1-简单，2-中等，3-困难
    private Random random;

    public AI(GameLogic gameLogic, int difficulty) {
        this.gameLogic = gameLogic;
        this.difficulty = difficulty;
        this.random = new Random();
    }

    /**
     * 获取AI的下一步落子位置
     * @return 落子位置 [x, y]，如果无法落子返回null
     */
    public int[] getNextMove() {
        switch (difficulty) {
            case 1: // 简单：随机落子
                return getRandomMove();
            case 2: // 中等：基于规则
                return getMediumMove();
            case 3: // 困难：智能算法
                return getHardMove();
            default:
                return getRandomMove();
        }
    }

    /**
     * 简单AI：随机落子
     */
    private int[] getRandomMove() {
        Piece[][] board = gameLogic.getBoard();
        List<int[]> emptyPositions = new ArrayList<>();

        // 收集所有空位置
        for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
            for (int j = 0; j < GameLogic.BOARD_SIZE; j++) {
                if (board[i][j] == null) {
                    emptyPositions.add(new int[]{i, j});
                }
            }
        }

        if (emptyPositions.isEmpty()) {
            return null;
        }

        // 随机选择一个空位置
        return emptyPositions.get(random.nextInt(emptyPositions.size()));
    }

    /**
     * 中等AI：基于规则的落子
     */
    private int[] getMediumMove() {
        Piece[][] board = gameLogic.getBoard();

        // 1. 首先检查自己是否能赢（进攻）
        int[] winMove = findWinningMove(board, false);
        if (winMove != null) {
            return winMove;
        }

        // 2. 检查对手是否能赢（防守）
        int[] blockMove = findWinningMove(board, true);
        if (blockMove != null) {
            return blockMove;
        }

        // 3. 优先占据中心或重要位置
        int[] centerMove = findCenterMove(board);
        if (centerMove != null) {
            return centerMove;
        }

        // 4. 如果没有特殊位置，随机落子
        return getRandomMove();
    }

    /**
     * 检查是否有获胜机会或需要防守
     * @param board 棋盘状态
     * @param isOpponent 是否检查对手（true:防守，false:进攻）
     * @return 落子位置或null
     */
    private int[] findWinningMove(Piece[][] board, boolean isOpponent) {
        boolean aiIsBlack = !gameLogic.isBlackTurn(); // AI的颜色与当前回合相反

        for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
            for (int j = 0; j < GameLogic.BOARD_SIZE; j++) {
                if (board[i][j] == null) {
                    // 模拟在这个位置落子
                    boolean targetColor = isOpponent ? !aiIsBlack : aiIsBlack;

                    // 检查四个方向
                    if (checkPotentialLine(board, i, j, targetColor, 1, 0) >= 4 ||  // 水平
                            checkPotentialLine(board, i, j, targetColor, 0, 1) >= 4 ||  // 垂直
                            checkPotentialLine(board, i, j, targetColor, 1, 1) >= 4 ||  // 右下
                            checkPotentialLine(board, i, j, targetColor, 1, -1) >= 4) { // 右上
                        return new int[]{i, j};
                    }
                }
            }
        }
        return null;
    }

    /**
     * 检查在某个位置落子后能形成多长的线
     */
    private int checkPotentialLine(Piece[][] board, int x, int y, boolean targetColor,
                                   int dx, int dy) {
        int count = 1; // 当前位置

        // 正向检查
        count += countDirection(board, x, y, dx, dy, targetColor, true);
        // 反向检查
        count += countDirection(board, x, y, -dx, -dy, targetColor, true);

        return count;
    }

    /**
     * 统计一个方向上的连续棋子数
     */
    private int countDirection(Piece[][] board, int x, int y, int dx, int dy,
                               boolean targetColor, boolean countEmpty) {
        int count = 0;
        int currentX = x + dx;
        int currentY = y + dy;

        while (currentX >= 0 && currentX < GameLogic.BOARD_SIZE &&
                currentY >= 0 && currentY < GameLogic.BOARD_SIZE) {
            if (board[currentX][currentY] == null && countEmpty) {
                break; // 遇到空位置停止
            }
            if (board[currentX][currentY] != null &&
                    board[currentX][currentY].isBlack() == targetColor) {
                count++;
            } else {
                break;
            }
            currentX += dx;
            currentY += dy;
        }

        return count;
    }

    /**
     * 寻找中心或重要位置
     */
    private int[] findCenterMove(Piece[][] board) {
        int center = GameLogic.BOARD_SIZE / 2;

        // 优先选择中心点
        if (board[center][center] == null) {
            return new int[]{center, center};
        }

        // 选择星位
        int[] starPoints = {3, 7, 11};
        for (int x : starPoints) {
            for (int y : starPoints) {
                if (board[x][y] == null) {
                    return new int[]{x, y};
                }
            }
        }

        // 选择中心区域
        int start = center - 2;
        int end = center + 2;
        for (int i = start; i <= end; i++) {
            for (int j = start; j <= end; j++) {
                if (i >= 0 && i < GameLogic.BOARD_SIZE &&
                        j >= 0 && j < GameLogic.BOARD_SIZE &&
                        board[i][j] == null) {
                    return new int[]{i, j};
                }
            }
        }

        return null;
    }

    /**
     * 困难AI：使用Minimax算法
     */
    private int[] getHardMove() {
        Piece[][] board = gameLogic.getBoard();
        boolean aiIsBlack = !gameLogic.isBlackTurn();

        // 如果是第一步，选择中心
        if (isFirstMove(board)) {
            int center = GameLogic.BOARD_SIZE / 2;
            return new int[]{center, center};
        }

        // 使用简化版的Minimax（深度3）
        int depth = 3;
        int[] bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        // 只考虑有棋子的周围位置，减少搜索空间
        List<int[]> candidateMoves = getCandidateMoves(board);

        for (int[] move : candidateMoves) {
            int x = move[0];
            int y = move[1];

            // 模拟落子
            board[x][y] = new Piece(x, y, aiIsBlack);
            int score = minimax(board, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, false, aiIsBlack);
            board[x][y] = null; // 撤销

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove != null ? bestMove : getMediumMove();
    }

    /**
     * Minimax算法（带Alpha-Beta剪枝）
     */
    private int minimax(Piece[][] board, int depth, int alpha, int beta,
                        boolean isMaximizing, boolean aiIsBlack) {
        if (depth == 0) {
            return evaluateBoard(board, aiIsBlack);
        }

        List<int[]> moves = getCandidateMoves(board);

        if (isMaximizing) {
            int maxScore = Integer.MIN_VALUE;
            for (int[] move : moves) {
                board[move[0]][move[1]] = new Piece(move[0], move[1], aiIsBlack);
                int score = minimax(board, depth - 1, alpha, beta, false, aiIsBlack);
                board[move[0]][move[1]] = null;

                maxScore = Math.max(maxScore, score);
                alpha = Math.max(alpha, score);
                if (beta <= alpha) {
                    break; // Beta剪枝
                }
            }
            return maxScore;
        } else {
            int minScore = Integer.MAX_VALUE;
            for (int[] move : moves) {
                board[move[0]][move[1]] = new Piece(move[0], move[1], !aiIsBlack);
                int score = minimax(board, depth - 1, alpha, beta, true, aiIsBlack);
                board[move[0]][move[1]] = null;

                minScore = Math.min(minScore, score);
                beta = Math.min(beta, score);
                if (beta <= alpha) {
                    break; // Alpha剪枝
                }
            }
            return minScore;
        }
    }

    /**
     * 评估棋盘局面
     */
    private int evaluateBoard(Piece[][] board, boolean aiIsBlack) {
        int score = 0;

        // 评估每个位置
        for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
            for (int j = 0; j < GameLogic.BOARD_SIZE; j++) {
                if (board[i][j] != null) {
                    int positionScore = evaluatePosition(i, j);
                    if (board[i][j].isBlack() == aiIsBlack) {
                        score += positionScore; // AI的棋子
                    } else {
                        score -= positionScore; // 对手的棋子
                    }
                }
            }
        }

        return score;
    }

    /**
     * 评估位置价值（中心位置价值更高）
     */
    private int evaluatePosition(int x, int y) {
        int center = GameLogic.BOARD_SIZE / 2;
        int distance = Math.abs(x - center) + Math.abs(y - center);

        // 距离中心越近，价值越高
        return 10 - distance;
    }

    /**
     * 获取候选落子位置（只在有棋子的周围3格内）
     */
    private List<int[]> getCandidateMoves(Piece[][] board) {
        List<int[]> moves = new ArrayList<>();
        boolean[][] visited = new boolean[GameLogic.BOARD_SIZE][GameLogic.BOARD_SIZE];

        for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
            for (int j = 0; j < GameLogic.BOARD_SIZE; j++) {
                if (board[i][j] != null) {
                    // 检查周围3×3区域
                    for (int dx = -3; dx <= 3; dx++) {
                        for (int dy = -3; dy <= 3; dy++) {
                            int newX = i + dx;
                            int newY = j + dy;

                            if (newX >= 0 && newX < GameLogic.BOARD_SIZE &&
                                    newY >= 0 && newY < GameLogic.BOARD_SIZE &&
                                    board[newX][newY] == null && !visited[newX][newY]) {
                                moves.add(new int[]{newX, newY});
                                visited[newX][newY] = true;
                            }
                        }
                    }
                }
            }
        }

        // 如果还没有候选位置，返回随机空位
        if (moves.isEmpty()) {
            for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
                for (int j = 0; j < GameLogic.BOARD_SIZE; j++) {
                    if (board[i][j] == null) {
                        moves.add(new int[]{i, j});
                    }
                }
            }
        }

        return moves;
    }

    /**
     * 判断是否是第一步
     */
    private boolean isFirstMove(Piece[][] board) {
        int count = 0;
        for (int i = 0; i < GameLogic.BOARD_SIZE; i++) {
            for (int j = 0; j < GameLogic.BOARD_SIZE; j++) {
                if (board[i][j] != null) {
                    count++;
                }
            }
        }
        return count == 0;
    }

    // Getter and Setter
    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }
}