import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.Random;
import java.util.ArrayList;

public class GamePanel extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 1550;
    static final int SCREEN_HEIGHT = 900;
    static final int UNIT_SIZE = 100;
    static final int DELAY = 100;

    static final int WORLD_WIDTH = SCREEN_WIDTH * 5;
    static final int WORLD_HEIGHT = SCREEN_HEIGHT;

    final KeyHandler keyHandler = new KeyHandler();
    Timer timer;
    Random random = new Random();
    Sound sound = new Sound();

    boolean running = true;
    String gameOverMessage = "";

    // === Player ===
    int x = SCREEN_WIDTH / 2, y = SCREEN_HEIGHT / 2;
    int player1Health = 100;
    String player1Direction = "DOWN";
    boolean playerAttacking = false;
    int playerAttackCooldown = 0;

    // === Enemies ===
    int shadowX = 300, shadowY = 200, shadowHealth = 100;
    int enemy1X = 2200, enemy1Y = 200, enemy1Health = 100;
    int enemy3X = 3400, enemy3Y = 600, enemy3Health = 100;

    int shadowCooldown = 0;
    int enemy1Cooldown = 0;
    int enemy3Cooldown = 0;

    // === Camera offset ===
    int cameraX = 0;
    int cameraY = 0;

    // === Images ===
    Image mapImage, mapSnakePrairieImage, zigzagMapImage, snakeMapImage, normalMapsiImage;
    Image player1Up, player1Down, player1Left, player1Right;
    Image shadowImage, enemy1Image, enemy3Image;
    Image objectImage1, objectImage2, objectImage3, objectImage4;

    // === Objects ===
    int objectX1 = 1600, objectY1 = 150;
    int objectX2 = 1700, objectY2 = 550;
    int objectX3 = 2500, objectY3 = 200;
    int objectX4 = 2700, objectY4 = 550;

    Rectangle[] obstacles;

    // === Attack Settings ===
    int attackRange = 150;
    int attackDamage = 25;
    int attackCooldownTime = 30;
    boolean showAttackIndicator = false;

    // === Attack Messages ===
    ArrayList<String> attackMessages = new ArrayList<>();
    int messageTimer = 0;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setFocusable(true);
        this.addKeyListener(keyHandler);

        try {
            mapImage = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\mapa.png"));
            mapSnakePrairieImage = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\maps snake prairie.png"));
            zigzagMapImage = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\zigzag map.png"));
            snakeMapImage = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\snake map.png"));
            normalMapsiImage = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\NORMAL MAPS.png"));

            player1Up = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\snake.png"));
            player1Down = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\likod.png"));
            player1Left = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\left side.png"));
            player1Right = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\right side.png"));
            shadowImage = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\shadow.png"));
            enemy1Image = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\enemy 1.png"));
            enemy3Image = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\enemy 3.png"));
            objectImage1 = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\tree.png"));
            objectImage2 = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\snake tree.png"));
            objectImage3 = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\rock.png"));
            objectImage4 = ImageIO.read(new File("C:\\Users\\rowen\\OneDrive\\Desktop\\yours\\rock down.png"));
        } catch (IOException e) {
            System.out.println("⚠️ Some image files not found. Check file paths!");
        }

        obstacles = new Rectangle[]{
                new Rectangle(objectX1, objectY1, 500, 200),
                new Rectangle(objectX2, objectY2, 500, 200),
                new Rectangle(objectX3, objectY3, 400, 200),
                new Rectangle(objectX4, objectY4, 400, 200)
        };

        startGame();
        playMusic(0); // 🎵 Play background music
    }

    public void startGame() {
        running = true;
        player1Health = shadowHealth = enemy1Health = enemy3Health = 100;
        attackMessages.clear();
        messageTimer = 0;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            movePlayer();
            moveEnemies();
            handlePlayerAttack();
            handleEnemyAttacks();
            checkCollisions();
            updateCamera();

            if (messageTimer > 0) messageTimer--;
            else attackMessages.clear();
        }
        repaint();
    }

    private void movePlayer() {
        int speed = 15;
        int nextX = x, nextY = y;

        // WASD
        if (keyHandler.wPressed) { nextY -= speed; player1Direction = "UP"; }
        if (keyHandler.sPressed) { nextY += speed; player1Direction = "DOWN"; }
        if (keyHandler.aPressed) { nextX -= speed; player1Direction = "LEFT"; }
        if (keyHandler.dPressed) { nextX += speed; player1Direction = "RIGHT"; }

        // IJKL
        if (keyHandler.iPressed) { nextY -= speed; player1Direction = "UP"; }
        if (keyHandler.kPressed) { nextY += speed; player1Direction = "DOWN"; }
        if (keyHandler.jPressed) { nextX -= speed; player1Direction = "LEFT"; }
        if (keyHandler.lPressed) { nextX += speed; player1Direction = "RIGHT"; }

        Rectangle nextPos = new Rectangle(nextX, nextY, UNIT_SIZE, UNIT_SIZE);
        boolean collision = false;
        for (Rectangle obstacle : obstacles) {
            if (nextPos.intersects(obstacle)) {
                collision = true;
                break;
            }
        }

        if (!collision) {
            x = Math.max(0, Math.min(nextX, WORLD_WIDTH - UNIT_SIZE));
            y = Math.max(0, Math.min(nextY, WORLD_HEIGHT - UNIT_SIZE));
        }
    }

    private void moveEnemies() {
        moveEnemyAI("shadow", 7);
        moveEnemyAI("enemy1", 1);
        moveEnemyAI("enemy3", 1);
    }

    private void moveEnemyAI(String name, int speed) {
        int ex = 0, ey = 0;
        if (name.equals("shadow")) { ex = shadowX; ey = shadowY; }
        else if (name.equals("enemy1")) { ex = enemy1X; ey = enemy1Y; }
        else if (name.equals("enemy3")) { ex = enemy3X; ey = enemy3Y; }

        if (x > ex) ex += speed;
        if (x < ex) ex -= speed;
        if (y > ey) ey += speed;
        if (y < ey) ey -= speed;

        if (name.equals("shadow")) { shadowX = ex; shadowY = ey; }
        else if (name.equals("enemy1")) { enemy1X = ex; enemy1Y = ey; }
        else if (name.equals("enemy3")) { enemy3X = ex; enemy3Y = ey; }
    }

    private void updateCamera() {
        cameraX = x - SCREEN_WIDTH / 2;
        cameraY = y - SCREEN_HEIGHT / 2;

        cameraX = Math.max(0, Math.min(cameraX, WORLD_WIDTH - SCREEN_WIDTH));
        cameraY = Math.max(0, Math.min(cameraY, WORLD_HEIGHT - SCREEN_HEIGHT));
    }

    private void handlePlayerAttack() {
        if (!playerAttacking) return;
        if (playerAttackCooldown > 0) {
            playerAttackCooldown--;
            return;
        }

        Rectangle attackArea = getAttackArea(x, y, player1Direction);
        showAttackIndicator = true;

        boolean hit = false;
        if (attackArea.intersects(new Rectangle(shadowX, shadowY, UNIT_SIZE, UNIT_SIZE))) { shadowHealth -= attackDamage; hit = true; }
        if (attackArea.intersects(new Rectangle(enemy1X, enemy1Y, UNIT_SIZE, UNIT_SIZE))) { enemy1Health -= attackDamage; hit = true; }
        if (attackArea.intersects(new Rectangle(enemy3X, enemy3Y, UNIT_SIZE, UNIT_SIZE))) { enemy3Health -= attackDamage; hit = true; }

        if (hit) {
            addAttackMessage("🐍 Snake attacked!");
            playSE(3);
        }
        playerAttackCooldown = attackCooldownTime;
    }

    private void handleEnemyAttacks() {
        attackIfClose("shadow");
        attackIfClose("enemy1");
        attackIfClose("enemy3");
    }

    private void attackIfClose(String name) {
        int ex = 0, ey = 0, cooldown = 0;
        if (name.equals("shadow")) { ex = shadowX; ey = shadowY; cooldown = shadowCooldown; }
        else if (name.equals("enemy1")) { ex = enemy1X; ey = enemy1Y; cooldown = enemy1Cooldown; }
        else if (name.equals("enemy3")) { ex = enemy3X; ey = enemy3Y; cooldown = enemy3Cooldown; }

        if (cooldown > 0) {
            if (name.equals("shadow")) shadowCooldown--;
            if (name.equals("enemy1")) enemy1Cooldown--;
            if (name.equals("enemy3")) enemy3Cooldown--;
            return;
        }

        double dist = Math.sqrt(Math.pow(x - ex, 2) + Math.pow(y - ey, 2));
        if (dist < attackRange) {
            player1Health -= 10;
            addAttackMessage(name.toUpperCase() + " attacked the Snake!");
            playSE(4);

            if (name.equals("shadow")) shadowCooldown = attackCooldownTime;
            if (name.equals("enemy1")) enemy1Cooldown = attackCooldownTime;
            if (name.equals("enemy3")) enemy3Cooldown = attackCooldownTime;
        }
    }

    private void addAttackMessage(String msg) {
        attackMessages.add(msg);
        if (attackMessages.size() > 5) attackMessages.remove(0);
        messageTimer = 50;
    }

    private Rectangle getAttackArea(int px, int py, String direction) {
        int ax = px, ay = py;
        switch (direction) {
            case "UP" -> ay -= attackRange;
            case "DOWN" -> ay += UNIT_SIZE;
            case "LEFT" -> ax -= attackRange;
            case "RIGHT" -> ax += UNIT_SIZE;
        }
        return new Rectangle(ax, ay, attackRange, attackRange);
    }

    private void checkCollisions() {
        if (player1Health <= 0) {
            running = false;
            gameOverMessage = "Snake Died! Game Over!";
            stopMusic();
            playSE(1);
        }
        if (shadowHealth <= 0 && enemy1Health <= 0 && enemy3Health <= 0) {
            running = false;
            gameOverMessage = "You Win!";
            stopMusic();
            playSE(2);
        }
    }

    // === SOUND METHODS ===
    public void playMusic(int i) {
        sound.setFile(i);
        sound.play();
        sound.loop();
    }

    public void stopMusic() {
        sound.stop();
    }

    public void playSE(int i) {
        sound.setFile(i);
        sound.play();
    }

    // === DRAWING ===
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    private void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.translate(-cameraX, -cameraY);

        if (zigzagMapImage != null)
            g2.drawImage(zigzagMapImage, 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT, this);
        if (mapImage != null)
            g2.drawImage(mapImage, SCREEN_WIDTH, 0, SCREEN_WIDTH, SCREEN_HEIGHT, this);
        if (mapSnakePrairieImage != null)
            g2.drawImage(mapSnakePrairieImage, SCREEN_WIDTH * 2, 0, SCREEN_WIDTH, SCREEN_HEIGHT, this);
        if (snakeMapImage != null)
            g2.drawImage(snakeMapImage, SCREEN_WIDTH * 3, 0, SCREEN_WIDTH, SCREEN_HEIGHT, this);
        if (normalMapsiImage != null)
            g2.drawImage(normalMapsiImage, SCREEN_WIDTH * 4, 0, SCREEN_WIDTH, SCREEN_HEIGHT, this);

        g2.drawImage(objectImage1, objectX1, objectY1, 500, 200, this);
        g2.drawImage(objectImage2, objectX2, objectY2, 500, 200, this);
        g2.drawImage(objectImage3, objectX3, objectY3, 400, 200, this);
        g2.drawImage(objectImage4, objectX4, objectY4, 400, 200, this);

        drawCharacter(g2, getPlayer1Image(), x, y, player1Health, Color.GREEN);
        drawCharacter(g2, shadowImage, shadowX, shadowY, shadowHealth, Color.RED);
        drawCharacter(g2, enemy1Image, enemy1X, enemy1Y, enemy1Health, Color.ORANGE);
        drawCharacter(g2, enemy3Image, enemy3X, enemy3Y, enemy3Health, Color.MAGENTA);

        if (showAttackIndicator) {
            Rectangle attackArea = getAttackArea(x, y, player1Direction);
            g2.setColor(new Color(255, 0, 0, 100));
            g2.fillRect(attackArea.x, attackArea.y, attackArea.width, attackArea.height);
            showAttackIndicator = false;
        }

        g2.translate(cameraX, cameraY);

        if (!attackMessages.isEmpty()) {
            g2.setFont(new Font("Arial", Font.BOLD, 30));
            g2.setColor(Color.YELLOW);
            int yOffset = 50;
            for (String msg : attackMessages) {
                g2.drawString(msg, 50, yOffset);
                yOffset += 40;
            }
        }

        if (!running) drawGameOver(g2);
    }

    private void drawCharacter(Graphics g, Image img, int cx, int cy, int health, Color fallback) {
        if (img != null) g.drawImage(img, cx, cy, UNIT_SIZE, UNIT_SIZE, this);
        else {
            g.setColor(fallback);
            g.fillRect(cx, cy, UNIT_SIZE, UNIT_SIZE);
        }

        int barWidth = UNIT_SIZE;
        int barHeight = 10;
        int barX = cx;
        int barY = cy - 15;
        g.setColor(Color.GRAY);
        g.fillRect(barX, barY, barWidth, barHeight);
        g.setColor(health > 50 ? Color.GREEN : health > 20 ? Color.ORANGE : Color.RED);
        g.fillRect(barX, barY, (int) (barWidth * (health / 100.0)), barHeight);
        g.setColor(Color.BLACK);
        g.drawRect(barX, barY, barWidth, barHeight);
    }

    private void drawGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 80));
        FontMetrics metrics = getFontMetrics(g.getFont());
        g.drawString(gameOverMessage, (SCREEN_WIDTH - metrics.stringWidth(gameOverMessage)) / 2, SCREEN_HEIGHT / 2);
        g.setFont(new Font("Arial", Font.PLAIN, 40));
        g.setColor(Color.WHITE);
        String restart = "Press ENTER to Restart";
        metrics = getFontMetrics(g.getFont());
        g.drawString(restart, (SCREEN_WIDTH - metrics.stringWidth(restart)) / 2, SCREEN_HEIGHT / 2 + 100);
    }

    private Image getPlayer1Image() {
        return switch (player1Direction) {
            case "UP" -> player1Up;
            case "DOWN" -> player1Down;
            case "LEFT" -> player1Left;
            case "RIGHT" -> player1Right;
            default -> player1Down;
        };
    }

    private class KeyHandler extends KeyAdapter {
        boolean wPressed, aPressed, sPressed, dPressed;
        boolean iPressed, jPressed, kPressed, lPressed;

               @Override
        public void keyPressed(KeyEvent e) {
            if (!running && e.getKeyCode() == KeyEvent.VK_ENTER) {
                startGame();
                playMusic(0);
            }

            switch (e.getKeyCode()) {
                case KeyEvent.VK_W -> wPressed = true;
                case KeyEvent.VK_A -> aPressed = true;
                case KeyEvent.VK_S -> sPressed = true;
                case KeyEvent.VK_D -> dPressed = true;

                case KeyEvent.VK_I -> iPressed = true;
                case KeyEvent.VK_J -> jPressed = true;
                case KeyEvent.VK_K -> kPressed = true;
                case KeyEvent.VK_L -> lPressed = true;

                case KeyEvent.VK_SPACE -> playerAttacking = true; // Attack key
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_W -> wPressed = false;
                case KeyEvent.VK_A -> aPressed = false;
                case KeyEvent.VK_S -> sPressed = false;
                case KeyEvent.VK_D -> dPressed = false;

                case KeyEvent.VK_I -> iPressed = false;
                case KeyEvent.VK_J -> jPressed = false;
                case KeyEvent.VK_K -> kPressed = false;
                case KeyEvent.VK_L -> lPressed = false;

                case KeyEvent.VK_SPACE -> playerAttacking = false;
            }
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("🐍 The Nature of Snake Shadow ");
        GamePanel panel = new GamePanel();
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
