# 五子棋游戏

一个用Java Swing写的五子棋游戏，支持人人对战、人机对战、局域网联机对战。

## 功能
- **人人对战**：两人同一台电脑轮流下棋
- **人机对战**：三种难度（简单随机、中等规则、困难Minimax算法）
- **联机对战**：局域网内两台电脑对弈
- **游戏控制**：悔棋、认输、重新开始
- **胜负判定**：五子连珠自动判胜，红色高亮显示

## 技术栈
- Java 21
- Swing GUI
- Socket网络编程
- 多线程
- Minimax算法 + Alpha-Beta剪枝

## 快速开始
1. 下载项目
2. 用IDEA或Eclipse打开
3. 运行 `ChessGame.java`

## 联机说明
- 创建房间：点击"联机对战"→"创建房间"
- 加入游戏：点击"联机对战"→"加入游戏"→输入对方IP
- 默认端口：8888

## 项目结构
src/fivechess/
- ChessGame.java # 主程序入口
- ChessBoard.java # 棋盘绘制
- GameLogic.java # 游戏逻辑
- AI.java # 人工智能
- NetworkGame.java # 网络通信
- Piece.java # 棋子类
- Player.java # 玩家类
## 截图
<img width="417" height="260" alt="image" src="https://github.com/user-attachments/assets/3f71522c-06b2-45bc-99a0-0572bc871da9" />
