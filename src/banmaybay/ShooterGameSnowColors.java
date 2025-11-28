/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package banmaybay;

/**
 *
 * @author ASUS
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class ShooterGameSnowColors extends JPanel implements ActionListener, KeyListener {

    private Timer timer;
    private int playerX = 300, playerY = 700, playerDx = 0;
    private int playerHealth = 3;
    private ArrayList<Rectangle> bullets = new ArrayList<>();
    private ArrayList<Rectangle> enemies = new ArrayList<>();
    private ArrayList<Rectangle> enemyBullets = new ArrayList<>();
    private ArrayList<Explosion> explosions = new ArrayList<>();
    private ArrayList<Snow> snowflakes = new ArrayList<>();
    private int score = 0;
    private boolean gameOver = false;
    private Random rand = new Random();
    private int enemySpeed = 1;

    public ShooterGameSnowColors() {
        setPreferredSize(new Dimension(600, 800));
        setFocusable(true);
        addKeyListener(this);

        spawnEnemies();
        for(int i=0;i<100;i++) snowflakes.add(new Snow(rand.nextInt(600), rand.nextInt(800)));

        timer = new Timer(15, this);
        timer.start();
    }

    private void spawnEnemies() {
        enemies.clear();
        for(int i = 0; i < 5; i++){
            enemies.add(new Rectangle(50 + i*100, 50, 40, 40));
        }
    }

    private void resetGame() {
        playerX = 300;
        playerY = 700;
        playerDx = 0;
        playerHealth = 3;
        bullets.clear();
        enemyBullets.clear();
        explosions.clear();
        score = 0;
        enemySpeed = 1;
        gameOver = false;
        spawnEnemies();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Background gradient
        GradientPaint gp = new GradientPaint(0, 0, Color.BLACK, 0, getHeight(), Color.DARK_GRAY);
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Snowflakes
        g2.setColor(Color.WHITE);
        for(Snow s : snowflakes){
            g2.fillOval(s.x, s.y, s.size, s.size);
        }

        if(!gameOver){
            // Player
            g2.setColor(Color.CYAN);
            g2.fillRoundRect(playerX, playerY, 40, 40, 10, 10);

            // Player health
            for(int i=0;i<playerHealth;i++){
                g2.setColor(Color.GREEN);
                g2.fillRect(10+i*20,30,15,15);
                g2.setColor(Color.BLACK);
                g2.drawRect(10+i*20,30,15,15);
            }

            // Bullets
            g2.setColor(Color.YELLOW);
            for(Rectangle b : bullets) g2.fillOval(b.x, b.y, b.width, b.height);

            // Enemy bullets
            g2.setColor(Color.ORANGE);
            for(Rectangle eb : enemyBullets) g2.fillOval(eb.x, eb.y, eb.width, eb.height);

            // Enemies
            for(Rectangle e : enemies){
                Color enemyColor = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
                g2.setColor(enemyColor);
                g2.fillRoundRect(e.x, e.y, e.width, e.height, 10, 10);
            }

            // Explosions
            for(Explosion ex : explosions){
                g2.setColor(ex.color);
                g2.fillOval(ex.x-ex.size/2, ex.y-ex.size/2, ex.size, ex.size);
                ex.update();
            }
            explosions.removeIf(ex -> ex.size <= 0);

            // Score
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.drawString("Score: "+score, 500, 20);

        } else {
            g2.setColor(Color.RED);
            g2.setFont(new Font("Arial", Font.BOLD, 36));
            g2.drawString("GAME OVER", 180, 400);
            g2.drawString("Score: "+score, 230, 450);
            g2.setFont(new Font("Arial", Font.PLAIN, 20));
            g2.drawString("Press W to play again", 200, 500);
            g2.drawString("Press R to shoot", 220, 530);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e){
        // Snow animation
        for(Snow s : snowflakes) s.update();

        // Player movement
        playerX += playerDx;
        if(playerX < 0) playerX = 0;
        if(playerX > 560) playerX = 560;

        // Update bullets
        Iterator<Rectangle> itB = bullets.iterator();
        while(itB.hasNext()){
            Rectangle b = itB.next();
            b.y -= 10;
            if(b.y < 0) itB.remove();
        }

        // Enemy behavior
        Iterator<Rectangle> itE = enemies.iterator();
        while(itE.hasNext()){
            Rectangle en = itE.next();
            en.y += enemySpeed;

            if(rand.nextInt(100) < 2) enemyBullets.add(new Rectangle(en.x+18, en.y+40, 5, 10));

            if(en.y > 800){
                en.y = 0;
                en.x = rand.nextInt(560);
            }
        }

        // Enemy bullets
        Iterator<Rectangle> itEB = enemyBullets.iterator();
        while(itEB.hasNext()){
            Rectangle eb = itEB.next();
            eb.y += 5;
            if(eb.y > 800) itEB.remove();
            else if(eb.intersects(new Rectangle(playerX, playerY, 40, 40))){
                itEB.remove();
                playerHealth--;
                if(playerHealth <= 0) gameOver = true;
            }
        }

        // Bullet hits enemy
        itB = bullets.iterator();
        while(itB.hasNext()){
            Rectangle b = itB.next();
            itE = enemies.iterator();
            while(itE.hasNext()){
                Rectangle en = itE.next();
                if(b.intersects(en)){
                    explosions.add(new Explosion(en.x+20, en.y+20));
                    itB.remove();
                    itE.remove();
                    score += 10;
                    break;
                }
            }
        }

        if(enemies.isEmpty()){
            enemySpeed++;
            spawnEnemies();
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e){
        int key = e.getKeyCode();
        if(key == KeyEvent.VK_LEFT) playerDx = -5;
        if(key == KeyEvent.VK_RIGHT) playerDx = 5;
        if(key == KeyEvent.VK_R && !gameOver) bullets.add(new Rectangle(playerX+18, playerY, 5, 10));
        if(key == KeyEvent.VK_W && gameOver) resetGame();
    }

    @Override
    public void keyReleased(KeyEvent e){
        int key = e.getKeyCode();
        if(key == KeyEvent.VK_LEFT || key == KeyEvent.VK_RIGHT) playerDx = 0;
    }

    @Override
    public void keyTyped(KeyEvent e){}

    // Explosion class
    class Explosion{
        int x, y, size=20;
        Color color;
        public Explosion(int x,int y){
            this.x=x; this.y=y;
            this.color = new Color(rand.nextInt(256),rand.nextInt(256),rand.nextInt(256));
        }
        public void update(){ size--; }
    }

    // Snowflake class
    class Snow{
        int x, y, size, speed;
        public Snow(int x,int y){
            this.x=x; this.y=y;
            this.size = rand.nextInt(3)+2;
            this.speed = rand.nextInt(3)+1;
        }
        public void update(){
            y+=speed;
            if(y>800){
                y=0;
                x=rand.nextInt(600);
            }
        }
    }

    public static void main(String[] args){
        JFrame frame = new JFrame("Shooter Game Snow Colors");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(new ShooterGameSnowColors());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}

