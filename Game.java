import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;

public class Game extends JPanel implements ActionListener {
    private static final int GRID_SIZE = 35;
    private static final int TILE_SIZE = 25;
    private static final int WIDTH = GRID_SIZE * TILE_SIZE;
    private static final int HEIGHT = GRID_SIZE * TILE_SIZE;

    private final int[] xSnake = new int[GRID_SIZE * GRID_SIZE];
    private final int[] ySnake = new int[GRID_SIZE * GRID_SIZE];

    private int snakeLength = 5;
    private int foodEaten;
    private int foodX;
    private int foodY;
    private final int MAX_ROCKS = 6;
    private int[] rockX = new int[MAX_ROCKS];
    private int[] rockY = new int[MAX_ROCKS];
    private int foodType; // 0 = normal, 1 = speed, 2 = slow, 3 = shrink
    private char snakeDirection = 'D';
    private boolean isInvincible = false;
    private int invincibleTimer = 0;
    private boolean isGameRunning = false;
    private boolean isPaused = false;
    private Random random;
    private Timer gameTimer;
    private enum GameState { START, RUNNING, GAMEOVER }
    private GameState gameState = GameState.START;

    Game() {
        random = new Random();
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new SnakeKeyListener());
        initializeGame();
    }

    private void initializeGame() {
        resetGame();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        switch (gameState) {
            case START:
                drawStartScreen(g);
                break;
            case RUNNING:
                drawGame(g); // your existing neon drawGame code
                break;
            case GAMEOVER:
                displayGameOver(g); // updated neon style
                break;
        }
    }

    private void moveSnake() {
        for (int i = snakeLength; i > 0; i--) {
            xSnake[i] = xSnake[i - 1];
            ySnake[i] = ySnake[i - 1];
        }

        if (snakeDirection == 'L') {
            xSnake[0] -= TILE_SIZE;
        }
        else if (snakeDirection == 'R') {
            xSnake[0] += TILE_SIZE;
        }
        else if (snakeDirection == 'U') {
            ySnake[0] -= TILE_SIZE;
        }
        else {
            ySnake[0] += TILE_SIZE;
        }
    }

    private void checkFoodCollision() {
        if (xSnake[0] == foodX && ySnake[0] == foodY) {
            switch(foodType) {
                case 0: // normal food
                    snakeLength++;
                    foodEaten++;
                    playSound("eat.wav");
                    break;
                case 1: // speed up
                    snakeLength++;
                    foodEaten++;
                    gameTimer.setDelay(Math.max(10, gameTimer.getDelay() - 10)); // speed up
                    playSound("speed.wav");
                    break;
                case 2: // slow down
                    snakeLength++;
                    foodEaten++;
                    gameTimer.setDelay(gameTimer.getDelay() + 20); // slow down
                    playSound("slow.wav");
                    break;
                case 3: // shrink
                    if(snakeLength > 2) snakeLength--; // remove tail
                    foodEaten++;
                    playSound("shrink.wav");
                    break;
                case 4: // invincibility
                    snakeLength++;
                    foodEaten++;
                    isInvincible = true;
                    invincibleTimer = 35;
                    playSound("invincible.wav");
                    break;
            }
            placeFood();
        }
    }

    private void drawGame(Graphics g) {
        if (isGameRunning) {

            g.setColor(new Color(255, 165, 0, 100)); // orange glow
            for (int i = 0; i < MAX_ROCKS; i++) {
                g.fillRect(rockX[i] - 2, rockY[i] - 2, TILE_SIZE + 4, TILE_SIZE + 4);
            }

            g.setColor(new Color(255, 140, 0)); // main rock color
            for (int i = 0; i < MAX_ROCKS; i++) {
                g.fillRect(rockX[i], rockY[i], TILE_SIZE, TILE_SIZE);
            }

            g.setColor(new Color(50, 50, 255, 50)); // translucent blue grid lines

            for (int i = 0; i <= WIDTH; i += TILE_SIZE) {
                g.drawLine(i, 0, i, HEIGHT);
            }
            for (int i = 0; i <= HEIGHT; i += TILE_SIZE) {
                g.drawLine(0, i, WIDTH, i);
            }

            // Glow for food
            // Glow for food
            switch(foodType) {
                case 0: g.setColor(new Color(0, 255, 0, 150));       // normal: neon green glow
                    break;
                case 1: g.setColor(new Color(0, 255, 255, 150));     // speed: neon cyan glow
                    break;
                case 2: g.setColor(new Color(255, 0, 255, 150));     // slow: neon magenta glow
                    break;
                case 3: g.setColor(new Color(255, 0, 0, 150));       // shrink: neon red glow
                    break;
                case 4: g.setColor(new Color(255, 255, 0, 150));     // invincible: neon yellow glow
                    break;
            }
            g.fillOval(foodX - 2, foodY - 2, TILE_SIZE + 4, TILE_SIZE + 4);

// Main food
            switch(foodType) {
                case 0: g.setColor(Color.GREEN);     // normal: green
                    break;
                case 1: g.setColor(Color.CYAN);      // speed: cyan
                    break;
                case 2: g.setColor(Color.MAGENTA);   // slow: magenta
                    break;
                case 3: g.setColor(Color.RED);       // shrink: red
                    break;
                case 4: g.setColor(Color.YELLOW);    // invincible: yellow
                    break;
            }
            g.fillOval(foodX, foodY, TILE_SIZE, TILE_SIZE);

            for (int i = 0; i < snakeLength; i++) {
                // Glow behind each segment
                g.setColor(new Color(255, 0, 255, 100)); // translucent neon glow
                g.fillRect(xSnake[i] - 2, ySnake[i] - 2, TILE_SIZE + 4, TILE_SIZE + 4);

                // Main snake segment
                g.setColor(new Color(192, 192, 192)); // bright neon
                g.fillRect(xSnake[i], ySnake[i], TILE_SIZE, TILE_SIZE);
            }

            g.setColor(Color.white);
            g.setFont(new Font("", Font.ITALIC, 25));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("[SPACE = Pause/Play] Score: " + foodEaten, (WIDTH - metrics.stringWidth("[SPACE = Pause/Play] Score: " + foodEaten)) / 2, g.getFont().getSize());
        }
        else {
            displayGameOver(g);
        }
    }

    private void drawStartScreen(Graphics g) {
        g.setColor(Color.CYAN);
        g.setFont(new Font("Consolas", Font.BOLD, 50));
        FontMetrics metrics = getFontMetrics(g.getFont());
        g.drawString("CYBERSNAKE", (WIDTH - metrics.stringWidth("CYBERSNAKE")) / 2, HEIGHT / 2 - 50);
        g.setFont(new Font("Consolas", Font.PLAIN, 30));
        metrics = getFontMetrics(g.getFont());
        g.drawString("Press ENTER to Start", (WIDTH - metrics.stringWidth("Press ENTER to Start")) / 2, HEIGHT / 2 + 50);
    }

    private void placeFood() {
        foodX = random.nextInt(GRID_SIZE) * TILE_SIZE;
        foodY = random.nextInt(GRID_SIZE) * TILE_SIZE;
        foodType = random.nextInt(5);
    }

    private void checkCollision() {
        for (int i = snakeLength; i > 0; i--) {
            if (xSnake[0] == xSnake[i] && ySnake[0] == ySnake[i]) {
                isGameRunning = false;
            }
        }

        if (xSnake[0] < 0 || xSnake[0] >= WIDTH || ySnake[0] < 0 || ySnake[0] >= HEIGHT) {
            isGameRunning = false;
        }

        if (!isGameRunning) {
            gameTimer.stop();
        }
        for (int i = 0; i < MAX_ROCKS; i++) {
            if (xSnake[0] == rockX[i] && ySnake[0] == rockY[i]) {
                isGameRunning = false;
                gameState = GameState.GAMEOVER;
                gameTimer.stop();
            }
        }

        if (!isInvincible) {
            // wall collision
            if (xSnake[0] < 0 || xSnake[0] >= WIDTH || ySnake[0] < 0 || ySnake[0] >= HEIGHT) {
                isGameRunning = false;
                gameState = GameState.GAMEOVER;
                gameTimer.stop();
                playSound("gameover.wav");
            }

            // rock collision
            for (int i = 0; i < MAX_ROCKS; i++) {
                if (xSnake[0] == rockX[i] && ySnake[0] == rockY[i]) {
                    isGameRunning = false;
                    gameState = GameState.GAMEOVER;
                    gameTimer.stop();
                    playSound("gameover.wav");
                }
            }
        }
    }

    private void displayGameOver(Graphics g) {
        // Glowing “GAME OVER” text
        g.setFont(new Font("Consolas", Font.BOLD, 60));
        String gameOverText = "GAME OVER";
        FontMetrics metrics = getFontMetrics(g.getFont());

        // Draw glow by drawing multiple semi-transparent layers
        for (int i = 5; i > 0; i--) {
            g.setColor(new Color(255, 0, 0, 50 / i)); // red glow
            g.drawString(gameOverText, (WIDTH - metrics.stringWidth(gameOverText)) / 2 - i, HEIGHT / 2 - 50 - i);
        }

        // Main bright text
        g.setColor(Color.RED);
        g.drawString(gameOverText, (WIDTH - metrics.stringWidth(gameOverText)) / 2, HEIGHT / 2 - 50);

        // Score text with glow
        g.setFont(new Font("Consolas", Font.PLAIN, 35));
        String scoreText = "Score: " + foodEaten;
        metrics = getFontMetrics(g.getFont());

        for (int i = 3; i > 0; i--) {
            g.setColor(new Color(255, 255, 0, 50 / i)); // yellow glow
            g.drawString(scoreText, (WIDTH - metrics.stringWidth(scoreText)) / 2 - i, HEIGHT / 2 + 20 - i);
        }

        g.setColor(Color.YELLOW); // main score
        g.drawString(scoreText, (WIDTH - metrics.stringWidth(scoreText)) / 2, HEIGHT / 2 + 20);

        // Instructions to restart
        g.setFont(new Font("Consolas", Font.PLAIN, 25));
        String restartText = "Press R to Restart";
        metrics = getFontMetrics(g.getFont());
        g.setColor(Color.CYAN);
        g.drawString(restartText, (WIDTH - metrics.stringWidth(restartText)) / 2, HEIGHT / 2 + 70);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (isInvincible && invincibleTimer > 0) {
            invincibleTimer--;
        } else {
            isInvincible = false;
        }

        if (isGameRunning && !isPaused) {
            moveSnake();
            checkFoodCollision();
            checkCollision();
        }
        repaint();
    }

    private class SnakeKeyListener extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if(snakeDirection != 'R') snakeDirection = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    if(snakeDirection != 'L') snakeDirection = 'R';
                    break;
                case KeyEvent.VK_UP:
                    if(snakeDirection != 'D') snakeDirection = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if(snakeDirection != 'U') snakeDirection = 'D';
                    break;
                case KeyEvent.VK_SPACE:
                    if(gameState == GameState.RUNNING) isPaused = !isPaused;
                    break;
                case KeyEvent.VK_ENTER:
                    if(gameState == GameState.START) {
                        resetGame();
                    }
                    break;
                case KeyEvent.VK_R:
                    if (gameState == GameState.GAMEOVER) {
                        resetGame();
                    }
                    break;
            }
        }
    }

    private void playSound(String filePath) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(filePath));
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void resetGame() {
        // Reset snake position and length - THIS WAS THE MAIN MISSING PART
        snakeLength = 5;
        for (int i = 0; i < snakeLength; i++) {
            xSnake[i] = (GRID_SIZE / 2 - i) * TILE_SIZE;   // starts horizontal, head on the right
            ySnake[i] = (GRID_SIZE / 2) * TILE_SIZE;
        }

        foodEaten = 0;
        snakeDirection = 'D';
        isPaused = false;
        isInvincible = false;
        invincibleTimer = 0;

        // Reset rocks (avoid spawning on snake)
        for (int i = 0; i < MAX_ROCKS; i++) {
            boolean validPosition;
            do {
                rockX[i] = random.nextInt(GRID_SIZE) * TILE_SIZE;
                rockY[i] = random.nextInt(GRID_SIZE) * TILE_SIZE;
                validPosition = true;

                // Check if rock spawns on current snake body
                for (int j = 0; j < snakeLength; j++) {
                    if (rockX[i] == xSnake[j] && rockY[i] == ySnake[j]) {
                        validPosition = false;
                        break;
                    }
                }
            } while (!validPosition);
        }

        placeFood();

        isGameRunning = true;
        gameState = GameState.RUNNING;

        // Restart timer at normal speed
        if (gameTimer != null) {
            gameTimer.stop();
        }
        gameTimer = new Timer(70, this);
        gameTimer.start();

        // Make sure keyboard input works after restart
        requestFocusInWindow();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("New Snake Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(new Game());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}

