package fivechess;

import javax.swing.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

/**
 * 网络对战类 - 修复版
 */
public class NetworkGame {
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private ChessBoard chessBoard;
    private GameLogic gameLogic;
    private volatile boolean isConnected;
    private ExecutorService executor;
    private String playerName;
    private boolean isServer;
    private String remotePlayerName;

    // 心跳检测
    private ScheduledExecutorService heartbeatExecutor;
    private static final int HEARTBEAT_INTERVAL = 5000; // 5秒

    public NetworkGame(ChessBoard chessBoard, GameLogic gameLogic) {
        this.chessBoard = chessBoard;
        this.gameLogic = gameLogic;
        this.isConnected = false;
        this.executor = Executors.newCachedThreadPool();
        this.playerName = "玩家";
        this.remotePlayerName = "对手";
        this.heartbeatExecutor = Executors.newSingleThreadScheduledExecutor();
    }

    /**
     * 启动服务器
     */
    public boolean startServer(int port, String playerName) {
        try {
            this.playerName = playerName;
            this.isServer = true;

            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("服务器启动，等待客户端连接...端口：" + port);

            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "服务器已启动，等待客户端连接...\n端口：" + port,
                        "服务器启动",
                        JOptionPane.INFORMATION_MESSAGE);
            });

            // 在新线程中等待连接
            new Thread(() -> {
                try {
                    socket = serverSocket.accept();
                    System.out.println("客户端连接成功！");

                    // 设置socket参数
                    socket.setTcpNoDelay(true); // 禁用Nagle算法，减少延迟
                    socket.setSoTimeout(30000); // 设置读取超时

                    setupStreams();
                    isConnected = true;

                    // 设置网络游戏模式
                    gameLogic.setNetworkMode(true);
                    chessBoard.setNetworkGame(true);
                    chessBoard.setMyTurn(true);  // 服务器先手（黑棋）

                    // 设置玩家名称
                    gameLogic.getBlackPlayer().setName(playerName);
                    gameLogic.getWhitePlayer().setName(remotePlayerName);

                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null,
                                "客户端已连接！你执黑先行。",
                                "连接成功",
                                JOptionPane.INFORMATION_MESSAGE);
                        if (chessBoard.getStatusUpdater() != null) {
                            chessBoard.getStatusUpdater().updateStatus();
                        }
                    });

                    // 启动心跳检测
                    startHeartbeat();

                    // 启动消息接收线程
                    receiveMessages();

                    // 发送欢迎消息
                    sendWelcomeMessage(playerName, true);

                } catch (SocketTimeoutException e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null,
                                "等待连接超时",
                                "连接超时",
                                JOptionPane.WARNING_MESSAGE);
                    });
                    disconnect();
                } catch (IOException e) {
                    System.err.println("服务器连接错误: " + e.getMessage());
                    e.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null,
                                "连接失败: " + e.getMessage(),
                                "错误",
                                JOptionPane.ERROR_MESSAGE);
                    });
                    disconnect();
                } finally {
                    try {
                        serverSocket.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }).start();

            return true;

        } catch (IOException e) {
            System.err.println("启动服务器失败: " + e.getMessage());
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "启动服务器失败: " + e.getMessage() + "\n可能端口已被占用",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
            });
            return false;
        }
    }

    /**
     * 连接到服务器
     */
    public boolean connectToServer(String ip, int port, String playerName) {
        try {
            this.playerName = playerName;
            this.isServer = false;

            socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), 10000); // 10秒连接超时
            socket.setTcpNoDelay(true);
            socket.setSoTimeout(30000);

            System.out.println("连接到服务器成功！IP：" + ip + " 端口：" + port);

            setupStreams();
            isConnected = true;

            // 设置网络游戏模式
            gameLogic.setNetworkMode(true);
            chessBoard.setNetworkGame(true);
            chessBoard.setMyTurn(false);  // 客户端后手（白棋）

            // 设置玩家名称
            gameLogic.getWhitePlayer().setName(playerName);
            gameLogic.getBlackPlayer().setName(remotePlayerName);

            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "连接到服务器成功！你执白后手。",
                        "连接成功",
                        JOptionPane.INFORMATION_MESSAGE);
                if (chessBoard.getStatusUpdater() != null) {
                    chessBoard.getStatusUpdater().updateStatus();
                }
            });

            // 启动心跳检测
            startHeartbeat();

            // 启动消息接收线程
            receiveMessages();

            // 发送欢迎消息
            sendWelcomeMessage(playerName, false);

            return true;

        } catch (IOException e) {
            System.err.println("连接失败: " + e.getMessage());
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "连接失败: " + e.getMessage() + "\n请检查：\n1. IP地址是否正确\n2. 服务器是否已启动\n3. 防火墙设置",
                        "连接失败",
                        JOptionPane.ERROR_MESSAGE);
            });
            return false;
        }
    }

    private void setupStreams() throws IOException {
        // 重要：先创建输出流，再创建输入流，避免死锁
        output = new ObjectOutputStream(socket.getOutputStream());
        output.flush();

        // 短暂延迟确保输出流建立
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        input = new ObjectInputStream(socket.getInputStream());
        System.out.println("流设置完成");
    }

    /**
     * 发送欢迎消息
     */
    private void sendWelcomeMessage(String name, boolean isBlack) {
        try {
            WelcomeMessage welcome = new WelcomeMessage(name, isBlack);
            output.writeObject(welcome);
            output.flush();
            System.out.println("发送欢迎消息: " + name + " 执" + (isBlack ? "黑" : "白"));
        } catch (IOException e) {
            System.err.println("发送欢迎消息失败: " + e.getMessage());
        }
    }

    /**
     * 发送落子消息
     */
    public void sendMove(int x, int y) {
        if (!isConnected) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null, "未连接到网络", "错误", JOptionPane.ERROR_MESSAGE);
            });
            return;
        }

        try {
            MoveMessage move = new MoveMessage(x, y);
            synchronized (output) {
                output.writeObject(move);
                output.flush();
                // 重要：重置流避免对象缓存问题
                output.reset();
            }
            System.out.println("发送落子: (" + x + ", " + y + ")");

            // 切换回合
            chessBoard.setMyTurn(false);

        } catch (IOException e) {
            System.err.println("发送落子消息失败: " + e.getMessage());
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "发送消息失败，连接可能已断开",
                        "网络错误",
                        JOptionPane.ERROR_MESSAGE);
            });
            disconnect();
        }
    }

    /**
     * 发送游戏状态消息
     */
    public void sendGameState(String state, Object data) {
        if (!isConnected) return;

        try {
            GameStateMessage message = new GameStateMessage(state, data);
            synchronized (output) {
                output.writeObject(message);
                output.flush();
                output.reset();
            }
            System.out.println("发送游戏状态: " + state);
        } catch (IOException e) {
            System.err.println("发送游戏状态失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 接收消息线程
     */
    private void receiveMessages() {
        executor.submit(() -> {
            System.out.println("开始接收消息...");
            try {
                while (isConnected && socket != null && !socket.isClosed()) {
                    try {
                        Object obj = input.readObject();
                        System.out.println("收到消息类型: " + obj.getClass().getSimpleName());

                        if (obj instanceof HeartbeatMessage) {
                            // 心跳消息，忽略
                            System.out.println("收到心跳");
                            continue;
                        }

                        if (obj instanceof MoveMessage) {
                            MoveMessage move = (MoveMessage) obj;
                            System.out.println("接收落子: (" + move.x + ", " + move.y + ")");
                            handleMoveMessage(move);

                        } else if (obj instanceof GameStateMessage) {
                            GameStateMessage stateMsg = (GameStateMessage) obj;
                            System.out.println("接收游戏状态: " + stateMsg.state);
                            handleGameStateMessage(stateMsg);

                        } else if (obj instanceof WelcomeMessage) {
                            WelcomeMessage welcome = (WelcomeMessage) obj;
                            System.out.println("收到欢迎消息，对方玩家：" + welcome.playerName);
                            remotePlayerName = welcome.playerName;
                            handleWelcomeMessage(welcome);
                        }
                    } catch (SocketTimeoutException e) {
                        // 读取超时，继续等待
                        continue;
                    } catch (ClassNotFoundException e) {
                        System.err.println("无法识别的消息类型: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            } catch (EOFException e) {
                System.out.println("连接正常关闭");
            } catch (SocketException e) {
                System.out.println("网络连接异常: " + e.getMessage());
            } catch (IOException e) {
                System.err.println("接收消息错误: " + e.getMessage());
                e.printStackTrace();
            } finally {
                System.out.println("消息接收线程结束");
                disconnect();
            }
        });
    }

    /**
     * 处理落子消息
     */
    private void handleMoveMessage(MoveMessage move) {
        SwingUtilities.invokeLater(() -> {
            try {
                // 在游戏逻辑中落子
                boolean success = gameLogic.placePiece(move.x, move.y);
                if (success) {
                    chessBoard.repaint();
                    chessBoard.setMyTurn(true);  // 轮到自己
                    // 更新状态
                    if (chessBoard.getStatusUpdater() != null) {
                        chessBoard.getStatusUpdater().updateStatus();
                    }

                    // 检查游戏是否结束
                    if (gameLogic.isGameOver()) {
                        Player winner = gameLogic.getWinner();
                        String message = (winner != null) ?
                                String.format("游戏结束！%s 获胜！", winner.getName()) :
                                "游戏结束，平局！";
                        JOptionPane.showMessageDialog(null, message, "游戏结束",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } catch (Exception e) {
                System.err.println("处理落子消息异常: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * 处理游戏状态消息
     */
    private void handleGameStateMessage(GameStateMessage stateMsg) {
        SwingUtilities.invokeLater(() -> {
            try {
                switch (stateMsg.state) {
                    case "RESTART":
                        gameLogic.restart();
                        chessBoard.repaint();
                        chessBoard.setMyTurn(!isServer); // 服务器先手
                        JOptionPane.showMessageDialog(null, "对方重新开始了游戏", "提示",
                                JOptionPane.INFORMATION_MESSAGE);
                        break;

                    case "UNDO":
                        if (gameLogic.undo()) {
                            chessBoard.repaint();
                            // 悔棋后应该轮到自己
                            chessBoard.setMyTurn(true);
                            JOptionPane.showMessageDialog(null, "对方悔棋了", "提示",
                                    JOptionPane.INFORMATION_MESSAGE);
                        }
                        break;

                    case "SURRENDER":
                        gameLogic.surrender();
                        chessBoard.repaint();
                        JOptionPane.showMessageDialog(null, "对方认输了", "游戏结束",
                                JOptionPane.INFORMATION_MESSAGE);
                        break;

                    case "CHAT":
                        String chatMsg = (String) stateMsg.data;
                        JOptionPane.showMessageDialog(null, remotePlayerName + "说: " + chatMsg, "聊天消息",
                                JOptionPane.INFORMATION_MESSAGE);
                        break;
                }

                if (chessBoard.getStatusUpdater() != null) {
                    chessBoard.getStatusUpdater().updateStatus();
                }
            } catch (Exception e) {
                System.err.println("处理游戏状态消息异常: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * 处理欢迎消息
     */
    private void handleWelcomeMessage(WelcomeMessage welcome) {
        SwingUtilities.invokeLater(() -> {
            try {
                if (welcome.isBlack) {
                    // 对方是黑棋，我方是白棋
                    gameLogic.getBlackPlayer().setName(welcome.playerName);
                } else {
                    // 对方是白棋，我方是黑棋
                    gameLogic.getWhitePlayer().setName(welcome.playerName);
                }

                if (chessBoard.getStatusUpdater() != null) {
                    chessBoard.getStatusUpdater().updateStatus();
                }
            } catch (Exception e) {
                System.err.println("处理欢迎消息异常: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * 启动心跳检测
     */
    private void startHeartbeat() {
        heartbeatExecutor.scheduleAtFixedRate(() -> {
            if (!isConnected) return;

            try {
                synchronized (output) {
                    output.writeObject(new HeartbeatMessage());
                    output.flush();
                    output.reset();
                }
                System.out.println("发送心跳");
            } catch (IOException e) {
                System.err.println("发送心跳失败: " + e.getMessage());
                disconnect();
            }
        }, HEARTBEAT_INTERVAL, HEARTBEAT_INTERVAL, TimeUnit.MILLISECONDS);
    }

    /**
     * 断开连接
     */
    public void disconnect() {
        if (!isConnected) return;

        System.out.println("断开连接...");
        isConnected = false;

        // 关闭心跳
        heartbeatExecutor.shutdownNow();

        // 重置游戏状态
        gameLogic.setNetworkMode(false);
        chessBoard.setNetworkGame(false);
        chessBoard.setMyTurn(true);

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            if (executor != null && !executor.isShutdown()) {
                executor.shutdownNow();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null,
                    "网络连接已断开",
                    "连接断开",
                    JOptionPane.INFORMATION_MESSAGE);
            if (chessBoard.getStatusUpdater() != null) {
                chessBoard.getStatusUpdater().updateStatus();
            }
        });
    }

    public boolean isConnected() {
        return isConnected && socket != null && !socket.isClosed();
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getRemotePlayerName() {
        return remotePlayerName;
    }

    public boolean isServer() {
        return isServer;
    }

    /**
     * 发送悔棋请求
     */
    public void sendUndoRequest() {
        sendGameState("UNDO", null);
    }

    /**
     * 发送重新开始请求
     */
    public void sendRestartRequest() {
        sendGameState("RESTART", null);
    }

    /**
     * 发送认输消息
     */
    public void sendSurrender() {
        sendGameState("SURRENDER", null);
    }

    /**
     * 发送聊天消息
     */
    public void sendChatMessage(String message) {
        sendGameState("CHAT", message);
    }

    // ========== 消息类定义 ==========

    private static abstract class NetworkMessage implements Serializable {
        private static final long serialVersionUID = 1L;
    }

    private static class MoveMessage extends NetworkMessage {
        int x;
        int y;

        MoveMessage(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    private static class GameStateMessage extends NetworkMessage {
        String state;
        Object data;

        GameStateMessage(String state, Object data) {
            this.state = state;
            this.data = data;
        }
    }

    private static class WelcomeMessage extends NetworkMessage {
        String playerName;
        boolean isBlack;

        WelcomeMessage(String playerName, boolean isBlack) {
            this.playerName = playerName;
            this.isBlack = isBlack;
        }
    }

    private static class HeartbeatMessage extends NetworkMessage {
        long timestamp;

        HeartbeatMessage() {
            this.timestamp = System.currentTimeMillis();
        }
    }
}