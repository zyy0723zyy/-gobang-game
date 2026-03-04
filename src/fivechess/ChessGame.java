package fivechess;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 五子棋游戏主程序
 */
public class ChessGame extends JFrame {
    private GameLogic gameLogic;
    private ChessBoard chessBoard;
    private NetworkGame networkGame;

    // 底部控制面板组件
    private JButton newGameButton;
    private JButton undoButton;
    private JButton restartButton;
    private JButton surrenderButton;
    private JButton networkButton;
    private JButton aiButton;      // 人机对战按钮
    private JButton disconnectButton;
    private JButton settingsButton;
    private JLabel statusLabel;
    private JLabel blackPlayerLabel;
    private JLabel whitePlayerLabel;
    private JLabel modeLabel;      // 模式显示标签

    private JButton chatButton;    // 新增：聊天按钮

    public ChessGame() {
        initializeGame();
        createMenuBar();
        setupUI();
    }

    private void initializeGame() {
        gameLogic = new GameLogic();
        chessBoard = new ChessBoard(gameLogic);
        networkGame = new NetworkGame(chessBoard, gameLogic);

        // 将网络游戏实例传递给棋盘
        chessBoard.setNetworkGame(networkGame);

        chessBoard.setStatusUpdater(this::updateStatus);
        chessBoard.setAIController(this::makeAIMove);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("游戏");
        JMenuItem newGameItem = new JMenuItem("新游戏");
        newGameItem.addActionListener(e -> newGame());
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(newGameItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu modeMenu = new JMenu("模式");
        JMenuItem humanVsHumanItem = new JMenuItem("人人对战");
        humanVsHumanItem.addActionListener(e -> setGameMode(GameLogic.GameMode.HUMAN_VS_HUMAN, 0));
        JMenuItem humanVsAIItem = new JMenuItem("人机对战");
        humanVsAIItem.addActionListener(e -> showAIDifficultyDialog());
        modeMenu.add(humanVsHumanItem);
        modeMenu.add(humanVsAIItem);

        JMenu helpMenu = new JMenu("帮助");
        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.addActionListener(e -> showAboutDialog());
        JMenuItem rulesItem = new JMenuItem("游戏规则");
        rulesItem.addActionListener(e -> showRulesDialog());
        helpMenu.add(rulesItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(modeMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void setupUI() {
        setTitle("五子棋游戏 - 支持人机对战和网络对战");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. 顶部标题和模式显示
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(70, 130, 180));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(new Color(70, 130, 180));
        JLabel titleLabel = new JLabel("♟️ 五子棋对战平台 ♟️");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);

        modeLabel = new JLabel("模式：人人对战");
        modeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        modeLabel.setForeground(Color.YELLOW);
        modeLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        topPanel.add(titlePanel, BorderLayout.CENTER);
        topPanel.add(modeLabel, BorderLayout.EAST);
        topPanel.setPreferredSize(new Dimension(800, 50));
        add(topPanel, BorderLayout.NORTH);

        // 2. 棋盘区域
        add(chessBoard, BorderLayout.CENTER);

        // 3. 底部控制面板 - 恢复原样
        JPanel controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.SOUTH);

        // 4. 窗口设置
        pack();
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(850, 750));
        setVisible(true);

        // 5. 初始状态
        updateStatus();
    }

    private JPanel createControlPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 0));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));

        // 左侧按钮区域 - 恢复原布局
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(new Color(245, 245, 245));

        // 创建所有按钮 - 恢复原来的按钮顺序和样式
        newGameButton = createStyledButton("🆕 新游戏", new Color(70, 130, 180));
        undoButton = createStyledButton("↩️ 悔棋", new Color(255, 165, 0));
        restartButton = createStyledButton("🔄 重新开始", new Color(60, 179, 113));
        surrenderButton = createStyledButton("🏳️ 认输", new Color(220, 20, 60));
        aiButton = createStyledButton("🤖 人机对战", new Color(138, 43, 226));
        networkButton = createStyledButton("🌐 联机对战", new Color(100, 200, 100));
        disconnectButton = createStyledButton("🔌 断开连接", new Color(255, 100, 100));
        settingsButton = createStyledButton("⚙️ 设置", new Color(128, 128, 128));
        chatButton = createStyledButton("💬 聊天", new Color(65, 105, 225));

        // 设置按钮监听器
        newGameButton.addActionListener(e -> newGame());
        undoButton.addActionListener(e -> undoMove());
        restartButton.addActionListener(e -> restartGame());
        surrenderButton.addActionListener(e -> surrender());
        aiButton.addActionListener(e -> showAIDifficultyDialog());
        networkButton.addActionListener(e -> toggleNetwork());
        disconnectButton.addActionListener(e -> disconnectNetwork());
        settingsButton.addActionListener(e -> showSettings());
        chatButton.addActionListener(e -> sendChatMessage());

        // 初始禁用断开按钮和聊天按钮
        disconnectButton.setEnabled(false);
        chatButton.setEnabled(false);

        // 添加按钮到面板 - 恢复原来的顺序和间距
        buttonPanel.add(newGameButton);
        buttonPanel.add(undoButton);
        buttonPanel.add(restartButton);
        buttonPanel.add(surrenderButton);
        buttonPanel.add(Box.createHorizontalStrut(20)); // 分隔符
        buttonPanel.add(aiButton);
        buttonPanel.add(networkButton);
        buttonPanel.add(disconnectButton);
        buttonPanel.add(chatButton);
        buttonPanel.add(Box.createHorizontalStrut(20)); // 分隔符
        buttonPanel.add(settingsButton);

        // 右侧状态区域 - 恢复原布局
        JPanel statusPanel = new JPanel(new BorderLayout(10, 0));
        statusPanel.setBackground(new Color(245, 245, 245));

        // 玩家信息面板
        JPanel playerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        playerPanel.setBackground(new Color(245, 245, 245));
        blackPlayerLabel = new JLabel("黑方：玩家1");
        whitePlayerLabel = new JLabel("白方：玩家2");
        blackPlayerLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        whitePlayerLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        blackPlayerLabel.setForeground(Color.BLACK);
        whitePlayerLabel.setForeground(new Color(80, 80, 80));
        playerPanel.add(blackPlayerLabel);
        playerPanel.add(whitePlayerLabel);

        // 状态标签
        statusLabel = new JLabel("游戏准备中...");
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        statusLabel.setForeground(Color.BLUE);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        statusPanel.add(playerPanel, BorderLayout.WEST);
        statusPanel.add(statusLabel, BorderLayout.CENTER);

        // 组合左右面板
        mainPanel.add(buttonPanel, BorderLayout.WEST);
        mainPanel.add(statusPanel, BorderLayout.CENTER);

        // 添加底部边框 - 恢复原来的样式
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(70, 130, 180)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        return mainPanel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 鼠标悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    /**
     * 设置游戏模式
     */
    private void setGameMode(GameLogic.GameMode mode, int difficulty) {
        gameLogic.setGameMode(mode, difficulty);

        // 更新模式显示
        switch (mode) {
            case HUMAN_VS_HUMAN:
                modeLabel.setText("模式：人人对战");
                break;
            case HUMAN_VS_AI:
                modeLabel.setText("模式：人机对战 (难度：" + getDifficultyName(difficulty) + ")");
                break;
        }

        updateStatus();
        chessBoard.repaint();
    }

    /**
     * 显示AI难度选择对话框
     */
    private void showAIDifficultyDialog() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("选择AI难度：");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));

        ButtonGroup group = new ButtonGroup();
        JRadioButton easyButton = new JRadioButton("简单 - 随机落子 (适合新手)");
        JRadioButton mediumButton = new JRadioButton("中等 - 规则策略 (适合进阶)");
        JRadioButton hardButton = new JRadioButton("困难 - 智能算法 (适合高手)");
        mediumButton.setSelected(true);

        group.add(easyButton);
        group.add(mediumButton);
        group.add(hardButton);

        panel.add(titleLabel);
        panel.add(easyButton);
        panel.add(mediumButton);
        panel.add(hardButton);

        int result = JOptionPane.showConfirmDialog(this, panel, "选择AI难度",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int difficulty = 2; // 默认中等
            if (easyButton.isSelected()) difficulty = 1;
            else if (mediumButton.isSelected()) difficulty = 2;
            else if (hardButton.isSelected()) difficulty = 3;

            setGameMode(GameLogic.GameMode.HUMAN_VS_AI, difficulty);
        }
    }

    /**
     * 获取难度名称
     */
    private String getDifficultyName(int difficulty) {
        switch (difficulty) {
            case 1: return "简单";
            case 2: return "中等";
            case 3: return "困难";
            default: return "中等";
        }
    }

    /**
     * AI落子
     */
    public void makeAIMove() {
        if (gameLogic.getGameMode() == GameLogic.GameMode.HUMAN_VS_AI) {

            if (!gameLogic.isGameOver() && gameLogic.isAITurn()) {
                // 添加思考延迟，让AI看起来在思考
                Timer timer = new Timer(500, e -> {
                    boolean success = gameLogic.aiMove();
                    if (success) {
                        chessBoard.repaint();
                        updateStatus();

                        // 检查游戏是否结束
                        if (gameLogic.isGameOver()) {
                            Player winner = gameLogic.getWinner();
                            String message = (winner != null) ?
                                    String.format("%s 获胜！", winner.getName()) :
                                    "游戏结束，平局！";

                            JOptionPane.showMessageDialog(this, message, "游戏结束",
                                    JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        }
    }

    public void updateStatus() {
        // 更新玩家标签
        blackPlayerLabel.setText("黑方：" + gameLogic.getBlackPlayer().getName());
        whitePlayerLabel.setText("白方：" + gameLogic.getWhitePlayer().getName());

        // 更新状态文本
        String status;
        if (gameLogic.isGameOver()) {
            Player winner = gameLogic.getWinner();
            if (winner != null) {
                status = String.format("🎉 游戏结束！%s 获胜！", winner.getName());
            } else {
                status = "🤝 游戏结束！平局！";
            }

            undoButton.setEnabled(false);
            surrenderButton.setEnabled(false);
        } else {
            Player current = gameLogic.getCurrentPlayer();
            String turnIndicator = gameLogic.isAITurn() ? "🤖 " : "";
            status = String.format("⏳ 当前回合：%s%s（%s）",
                    turnIndicator, current.getName(),
                    current.isBlack() ? "黑棋 ●" : "白棋 ○");

            undoButton.setEnabled(!gameLogic.getPieceList().isEmpty());
            surrenderButton.setEnabled(true);
        }

        // 更新网络状态
        if (networkGame.isConnected()) {
            status += " | 🌐 已连接";
            networkButton.setText("断开连接");
            networkButton.setBackground(new Color(255, 100, 100));
            disconnectButton.setEnabled(true);
            chatButton.setEnabled(true); // 启用聊天按钮
        } else {
            status += " | 💻 " + getModeDisplayName();
            networkButton.setText("联机对战");
            networkButton.setBackground(new Color(100, 200, 100));
            disconnectButton.setEnabled(false);
            chatButton.setEnabled(false); // 禁用聊天按钮
        }

        statusLabel.setText(status);

        // 根据当前玩家高亮对应的玩家标签
        if (gameLogic.isBlackTurn()) {
            blackPlayerLabel.setForeground(Color.RED);
            whitePlayerLabel.setForeground(Color.BLACK);
        } else {
            blackPlayerLabel.setForeground(Color.BLACK);
            whitePlayerLabel.setForeground(Color.RED);
        }
    }

    /**
     * 获取模式显示名称
     */
    private String getModeDisplayName() {
        switch (gameLogic.getGameMode()) {
            case HUMAN_VS_HUMAN: return "人人对战";
            case HUMAN_VS_AI: return "人机对战";
            default: return "单机模式";
        }
    }

    // ========== 按钮功能实现 ==========

    private void newGame() {
        int option = JOptionPane.showConfirmDialog(this,
                "开始新游戏将清空当前棋盘，是否继续？",
                "新游戏",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            gameLogic.restart();
            chessBoard.repaint();
            updateStatus();

            // 如果是网络游戏，发送重新开始消息
            if (networkGame.isConnected()) {
                networkGame.sendRestartRequest();
            }
        }
    }

    private void undoMove() {
        if (gameLogic.getPieceList().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "没有可以悔棋的步骤！",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int option = JOptionPane.showConfirmDialog(this,
                "确定要悔棋吗？这将撤销最后两步。",
                "悔棋确认",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            if (gameLogic.undo()) {
                chessBoard.repaint();
                updateStatus();

                // 如果是网络游戏，发送悔棋消息
                if (networkGame.isConnected()) {
                    networkGame.sendUndoRequest();
                }
            }
        }
    }

    private void restartGame() {
        int option = JOptionPane.showConfirmDialog(this,
                "确定要重新开始当前游戏吗？",
                "重新开始",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            gameLogic.restart();
            chessBoard.repaint();
            updateStatus();

            // 如果是网络游戏，发送重新开始消息
            if (networkGame.isConnected()) {
                networkGame.sendRestartRequest();
            }
        }
    }

    private void surrender() {
        if (gameLogic.isGameOver()) {
            JOptionPane.showMessageDialog(this,
                    "游戏已经结束！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Player current = gameLogic.getCurrentPlayer();
        Player opponent = gameLogic.isBlackTurn() ?
                gameLogic.getWhitePlayer() : gameLogic.getBlackPlayer();

        int option = JOptionPane.showConfirmDialog(this,
                String.format("%s，确定要认输吗？\n%s将获得胜利。",
                        current.getName(), opponent.getName()),
                "认输确认",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            gameLogic.surrender();
            chessBoard.repaint();
            updateStatus();

            // 如果是网络游戏，发送认输消息
            if (networkGame.isConnected()) {
                networkGame.sendSurrender();
            }
        }
    }

    private void toggleNetwork() {
        if (networkGame.isConnected()) {
            disconnectNetwork();
        } else {
            showNetworkDialog();
        }
    }

    private void showNetworkDialog() {
        String[] options = {"创建房间", "加入房间", "取消"};
        int choice = JOptionPane.showOptionDialog(this,
                "请选择网络对战模式：",
                "网络对战",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            createServer();
        } else if (choice == 1) {
            joinServer();
        }
    }

    private void createServer() {
        JTextField portField = new JTextField("8888");
        JTextField nameField = new JTextField(gameLogic.getBlackPlayer().getName());

        Object[] message = {
                "你的昵称:", nameField,
                "端口号:", portField
        };

        int option = JOptionPane.showConfirmDialog(this,
                message, "创建房间", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String portStr = portField.getText().trim();

            if (name.isEmpty()) name = "玩家1";

            try {
                int port = Integer.parseInt(portStr);
                if (port < 1 || port > 65535) {
                    JOptionPane.showMessageDialog(this,
                            "端口号必须在1-65535之间！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (networkGame.startServer(port, name)) {
                    gameLogic.getBlackPlayer().setName(name);
                    updateStatus();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "端口号必须是数字！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void joinServer() {
        JTextField ipField = new JTextField("127.0.0.1");
        JTextField portField = new JTextField("8888");
        JTextField nameField = new JTextField(gameLogic.getWhitePlayer().getName());

        Object[] message = {
                "你的昵称:", nameField,
                "服务器IP:", ipField,
                "端口号:", portField
        };

        int option = JOptionPane.showConfirmDialog(this,
                message, "加入房间", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String ip = ipField.getText().trim();
            String portStr = portField.getText().trim();

            if (name.isEmpty()) name = "玩家2";

            try {
                int port = Integer.parseInt(portStr);
                if (port < 1 || port > 65535) {
                    JOptionPane.showMessageDialog(this,
                            "端口号必须在1-65535之间！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (networkGame.connectToServer(ip, port, name)) {
                    gameLogic.getWhitePlayer().setName(name);
                    updateStatus();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "端口号必须是数字！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void disconnectNetwork() {
        if (!networkGame.isConnected()) {
            JOptionPane.showMessageDialog(this,
                    "当前没有网络连接！",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int option = JOptionPane.showConfirmDialog(this,
                "确定要断开网络连接吗？",
                "断开连接",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            networkGame.disconnect();
            updateStatus();
        }
    }

    /**
     * 发送聊天消息
     */
    private void sendChatMessage() {
        if (!networkGame.isConnected()) {
            JOptionPane.showMessageDialog(this,
                    "请先连接到网络！",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String message = JOptionPane.showInputDialog(this,
                "输入要发送的消息：",
                "聊天",
                JOptionPane.PLAIN_MESSAGE);

        if (message != null && !message.trim().isEmpty()) {
            networkGame.sendChatMessage(message.trim());
        }
    }

    private void showSettings() {
        JPanel settingsPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        settingsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel player1Label = new JLabel("黑方玩家:");
        JTextField player1Field = new JTextField(gameLogic.getBlackPlayer().getName());

        JLabel player2Label = new JLabel("白方玩家:");
        JTextField player2Field = new JTextField(gameLogic.getWhitePlayer().getName());

        JLabel aiDelayLabel = new JLabel("AI思考时间(ms):");
        JTextField aiDelayField = new JTextField("500");

        JLabel boardColorLabel = new JLabel("棋盘颜色:");
        JComboBox<String> boardColorCombo = new JComboBox<>(new String[]{"原木色", "浅黄色", "灰色"});

        JLabel soundLabel = new JLabel("音效:");
        JCheckBox soundCheckBox = new JCheckBox("开启落子音效");
        soundCheckBox.setSelected(false);

        settingsPanel.add(player1Label);
        settingsPanel.add(player1Field);
        settingsPanel.add(player2Label);
        settingsPanel.add(player2Field);
        settingsPanel.add(aiDelayLabel);
        settingsPanel.add(aiDelayField);
        settingsPanel.add(boardColorLabel);
        settingsPanel.add(boardColorCombo);
        settingsPanel.add(soundLabel);
        settingsPanel.add(soundCheckBox);

        int option = JOptionPane.showConfirmDialog(this,
                settingsPanel,
                "游戏设置",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            gameLogic.getBlackPlayer().setName(player1Field.getText().trim());
            gameLogic.getWhitePlayer().setName(player2Field.getText().trim());
            updateStatus();

            JOptionPane.showMessageDialog(this,
                    "设置已保存！部分设置需要重启游戏生效。",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showAboutDialog() {
        String aboutText =
                "<html><div style='width:400px;text-align:center;'>" +
                        "<h2 style='color:#4682B4;'>五子棋游戏 v4.0</h2>" +
                        "<p><b>支持人机对战和网络对战版</b></p>" +
                        "<hr>" +
                        "<p>📅 开发时间：2024年</p>" +
                        "<p>🎯 主要功能：</p>" +
                        "<ul style='text-align:left;'>" +
                        "<li><b>🤖 人机对战</b>：三种难度可选</li>" +
                        "<li><b>👥 人人对战</b>：本地双人对弈</li>" +
                        "<li><b>🌐 网络对战</b>：局域网联机（已修复）</li>" +
                        "<li><b>💬 实时聊天</b>：支持对战聊天</li>" +
                        "</ul>" +
                        "<p>💡 AI特性：</p>" +
                        "<ul style='text-align:left;'>" +
                        "<li><b>简单</b>：随机落子，适合新手</li>" +
                        "<li><b>中等</b>：规则策略，攻防兼备</li>" +
                        "<li><b>困难</b>：智能算法，极具挑战</li>" +
                        "</ul>" +
                        "<p>🌐 网络对战使用说明：</p>" +
                        "<ol style='text-align:left;'>" +
                        "<li>创建房间：选择端口号（默认8888）</li>" +
                        "<li>加入房间：输入对方IP和端口号</li>" +
                        "<li>确保两台电脑在同一局域网</li>" +
                        "<li>可能需要关闭防火墙</li>" +
                        "</ol>" +
                        "</div></html>";

        JOptionPane.showMessageDialog(this, aboutText, "关于",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRulesDialog() {
        String rulesText =
                "<html><div style='width:450px;'>" +
                        "<h3 style='color:#4682B4;'>五子棋游戏规则</h3>" +
                        "<hr>" +
                        "<p><b>🎮 游戏目标：</b></p>" +
                        "<p>在棋盘上先形成五个同色棋子的连线</p>" +
                        "<p><b>⚫ 基本规则：</b></p>" +
                        "<ol>" +
                        "<li>棋盘：15×15标准棋盘</li>" +
                        "<li>先手：黑棋先行</li>" +
                        "<li>落子：点击棋盘交叉点</li>" +
                        "<li>轮流：双方轮流落子</li>" +
                        "</ol>" +
                        "<p><b>🎯 获胜条件：</b></p>" +
                        "<ul>" +
                        "<li>横向五子连线</li>" +
                        "<li>纵向五子连线</li>" +
                        "<li>45°斜向五子连线</li>" +
                        "<li>135°斜向五子连线</li>" +
                        "</ul>" +
                        "<p><b>🤖 人机对战模式：</b></p>" +
                        "<ul>" +
                        "<li><b>简单难度</b>：AI随机落子</li>" +
                        "<li><b>中等难度</b>：AI采用基本策略</li>" +
                        "<li><b>困难难度</b>：AI使用智能算法</li>" +
                        "<li>AI棋子标记有 <font color='red'>A</font> 字符</li>" +
                        "</ul>" +
                        "<p><b>🌐 网络对战模式：</b></p>" +
                        "<ul>" +
                        "<li>创建房间：作为主机，等待对方连接</li>" +
                        "<li>加入房间：输入主机IP地址和端口号</li>" +
                        "<li>远程玩家棋子标记有 <font color='cyan'>B</font>/<font color='magenta'>W</font> 字符</li>" +
                        "<li>支持聊天、悔棋、重新开始等功能</li>" +
                        "</ul>" +
                        "</div></html>";

        JOptionPane.showMessageDialog(this, rulesText, "游戏规则",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 主程序入口
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // 尝试设置Nimbus外观
                boolean nimbusSet = false;
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        nimbusSet = true;
                        break;
                    }
                }
                if (!nimbusSet) {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            new ChessGame();
        });
    }
}