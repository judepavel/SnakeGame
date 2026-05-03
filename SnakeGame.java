import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

public class SnakeGame extends JFrame {

    public SnakeGame() {
        setTitle("🐍 Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        GamePanel panel = new GamePanel();
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SnakeGame::new);
    }
}

class GamePanel extends JPanel implements ActionListener, KeyListener {

    private static final int WIDTH = 600;
    private static final int HEIGHT = 600;
    private static final int CELL_SIZE = 20;
    private static final int COLS = WIDTH / CELL_SIZE;
    private static final int ROWS = HEIGHT / CELL_SIZE;
    private static final int DELAY = 120;

    private LinkedList<Point> snake;
    private Point food;
    private int dx = 1, dy = 0;
    private int nextDx = 1, nextDy = 0;
    private boolean running = false;
    private boolean gameOver = false;
    private int score = 0;
    private int highScore = 0;
    private Timer timer;
    private Random random = new Random();

    // Colors
    private final Color BG_COLOR       = new Color(15, 20, 30);
    private final Color GRID_COLOR     = new Color(25, 35, 50);
    private final Color SNAKE_HEAD     = new Color(100, 220, 100);
    private final Color SNAKE_BODY     = new Color(60, 170, 60);
    private final Color SNAKE_OUTLINE  = new Color(30, 100, 30);
    private final Color FOOD_COLOR     = new Color(255, 80, 80);
    private final Color FOOD_SHINE     = new Color(255, 180, 180);
    private final Color TEXT_COLOR     = new Color(200, 220, 255);
    private final Color ACCENT_COLOR   = new Color(100, 180, 255);
    private final Color PANEL_COLOR    = new Color(20, 30, 50, 220);

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(BG_COLOR);
        setFocusable(true);
        addKeyListener(this);
        initGame();
    }

    private void initGame() {
        snake = new LinkedList<>();
        snake.add(new Point(COLS / 2, ROWS / 2));
        snake.add(new Point(COLS / 2 - 1, ROWS / 2));
        snake.add(new Point(COLS / 2 - 2, ROWS / 2));
        dx = 1; dy = 0;
        nextDx = 1; nextDy = 0;
        score = 0;
        gameOver = false;
        running = true;
        spawnFood();
        if (timer != null) timer.stop();
        timer = new Timer(DELAY, this);
        timer.start();
    }

    private void spawnFood() {
        Point p;
        do {
            p = new Point(random.nextInt(COLS), random.nextInt(ROWS));
        } while (snake.contains(p));
        food = p;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            dx = nextDx;
            dy = nextDy;
            move();
            repaint();
        }
    }

    private void move() {
        Point head = snake.getFirst();
        Point newHead = new Point(head.x + dx, head.y + dy);

        // Wall collision
        if (newHead.x < 0 || newHead.x >= COLS || newHead.y < 0 || newHead.y >= ROWS) {
            endGame();
            return;
        }
        // Self collision
        if (snake.contains(newHead)) {
            endGame();
            return;
        }

        snake.addFirst(newHead);

        if (newHead.equals(food)) {
            score += 10;
            if (score > highScore) highScore = score;
            spawnFood();
        } else {
            snake.removeLast();
        }
    }

    private void endGame() {
        running = false;
        gameOver = true;
        timer.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2);
        drawFood(g2);
        drawSnake(g2);
        drawHUD(g2);

        if (gameOver) drawGameOver(g2);
        if (!running && !gameOver) drawStartScreen(g2);
    }

    private void drawGrid(Graphics2D g2) {
        g2.setColor(GRID_COLOR);
        for (int x = 0; x <= WIDTH; x += CELL_SIZE)
            g2.drawLine(x, 0, x, HEIGHT);
        for (int y = 0; y <= HEIGHT; y += CELL_SIZE)
            g2.drawLine(0, y, WIDTH, y);
    }

    private void drawFood(Graphics2D g2) {
        int x = food.x * CELL_SIZE + 2;
        int y = food.y * CELL_SIZE + 2;
        int s = CELL_SIZE - 4;
        // Shadow
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillOval(x + 2, y + 2, s, s);
        // Body
        g2.setColor(FOOD_COLOR);
        g2.fillOval(x, y, s, s);
        // Shine
        g2.setColor(FOOD_SHINE);
        g2.fillOval(x + 3, y + 2, s / 3, s / 4);
    }

    private void drawSnake(Graphics2D g2) {
        int i = 0;
        for (Point p : snake) {
            int x = p.x * CELL_SIZE + 1;
            int y = p.y * CELL_SIZE + 1;
            int s = CELL_SIZE - 2;
            if (i == 0) {
                g2.setColor(SNAKE_HEAD);
            } else {
                // Gradient effect from head to tail
                float ratio = (float) i / snake.size();
                int r = (int) (SNAKE_BODY.getRed() * (1 - ratio * 0.4));
                int gr = (int) (SNAKE_BODY.getGreen() * (1 - ratio * 0.4));
                int b = (int) (SNAKE_BODY.getBlue() * (1 - ratio * 0.4));
                g2.setColor(new Color(r, gr, b));
            }
            g2.fillRoundRect(x, y, s, s, 8, 8);
            g2.setColor(SNAKE_OUTLINE);
            g2.drawRoundRect(x, y, s, s, 8, 8);

            // Eyes on head
            if (i == 0) {
                g2.setColor(Color.WHITE);
                if (dx == 1) {
                    g2.fillOval(x + s - 6, y + 3, 4, 4);
                    g2.fillOval(x + s - 6, y + s - 7, 4, 4);
                } else if (dx == -1) {
                    g2.fillOval(x + 2, y + 3, 4, 4);
                    g2.fillOval(x + 2, y + s - 7, 4, 4);
                } else if (dy == -1) {
                    g2.fillOval(x + 3, y + 2, 4, 4);
                    g2.fillOval(x + s - 7, y + 2, 4, 4);
                } else {
                    g2.fillOval(x + 3, y + s - 6, 4, 4);
                    g2.fillOval(x + s - 7, y + s - 6, 4, 4);
                }
                g2.setColor(Color.BLACK);
                if (dx == 1) {
                    g2.fillOval(x + s - 5, y + 4, 2, 2);
                    g2.fillOval(x + s - 5, y + s - 6, 2, 2);
                } else if (dx == -1) {
                    g2.fillOval(x + 3, y + 4, 2, 2);
                    g2.fillOval(x + 3, y + s - 6, 2, 2);
                } else if (dy == -1) {
                    g2.fillOval(x + 4, y + 3, 2, 2);
                    g2.fillOval(x + s - 6, y + 3, 2, 2);
                } else {
                    g2.fillOval(x + 4, y + s - 5, 2, 2);
                    g2.fillOval(x + s - 6, y + s - 5, 2, 2);
                }
            }
            i++;
        }
    }

    private void drawHUD(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRoundRect(8, 8, 180, 50, 12, 12);
        g2.setColor(ACCENT_COLOR);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("SCORE: " + score, 18, 28);
        g2.setColor(TEXT_COLOR);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString("BEST: " + highScore, 18, 48);
    }

    private void drawGameOver(Graphics2D g2) {
        // Overlay
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        int bx = WIDTH / 2 - 160, by = HEIGHT / 2 - 100;
        g2.setColor(PANEL_COLOR);
        g2.fillRoundRect(bx, by, 320, 200, 20, 20);
        g2.setColor(ACCENT_COLOR);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(bx, by, 320, 200, 20, 20);

        g2.setFont(new Font("SansSerif", Font.BOLD, 34));
        g2.setColor(FOOD_COLOR);
        drawCenteredString(g2, "GAME OVER", HEIGHT / 2 - 50);

        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.setColor(TEXT_COLOR);
        drawCenteredString(g2, "Score: " + score, HEIGHT / 2 - 10);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.setColor(ACCENT_COLOR);
        drawCenteredString(g2, "Best: " + highScore, HEIGHT / 2 + 20);

        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.setColor(new Color(150, 255, 150));
        drawCenteredString(g2, "[ ENTRÉE ] pour rejouer", HEIGHT / 2 + 60);
    }

    private void drawStartScreen(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 40));
        g2.setColor(SNAKE_HEAD);
        drawCenteredString(g2, "🐍 SNAKE", HEIGHT / 2 - 40);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.setColor(TEXT_COLOR);
        drawCenteredString(g2, "Appuie sur une touche directionnelle", HEIGHT / 2 + 10);
        drawCenteredString(g2, "pour commencer !", HEIGHT / 2 + 35);
    }

    private void drawCenteredString(Graphics2D g2, String s, int y) {
        FontMetrics fm = g2.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(s)) / 2;
        g2.drawString(s, x, y);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (gameOver) {
            if (key == KeyEvent.VK_ENTER) initGame();
            return;
        }
        if (!running) {
            if (key == KeyEvent.VK_UP    || key == KeyEvent.VK_Z) { nextDx = 0; nextDy = -1; running = true; timer.start(); }
            if (key == KeyEvent.VK_DOWN  || key == KeyEvent.VK_S) { nextDx = 0; nextDy =  1; running = true; timer.start(); }
            if (key == KeyEvent.VK_LEFT  || key == KeyEvent.VK_Q) { nextDx =-1; nextDy =  0; running = true; timer.start(); }
            if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) { nextDx = 1; nextDy =  0; running = true; timer.start(); }
            return;
        }
        if ((key == KeyEvent.VK_UP    || key == KeyEvent.VK_Z)    && dy != 1)  { nextDx = 0; nextDy = -1; }
        if ((key == KeyEvent.VK_DOWN  || key == KeyEvent.VK_S)    && dy != -1) { nextDx = 0; nextDy =  1; }
        if ((key == KeyEvent.VK_LEFT  || key == KeyEvent.VK_Q)    && dx != 1)  { nextDx =-1; nextDy =  0; }
        if ((key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D)    && dx != -1) { nextDx = 1; nextDy =  0; }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}
