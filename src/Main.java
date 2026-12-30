// Name: Rumeysa Çevik

import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.Color;


public class Main {

    static final int CANVAS_WIDTH = 400;
    static final int CANVAS_HEIGHT = 600;

    public static void main(String[] args) {

        StdDraw.setCanvasSize(CANVAS_WIDTH, CANVAS_HEIGHT);
        StdDraw.setXscale(0, CANVAS_WIDTH);
        StdDraw.setYscale(0, CANVAS_HEIGHT);
        StdDraw.setTitle("2042: Interceptor");
        StdDraw.enableDoubleBuffering();

        int gameState = 0;// 0:Main menu, 1:GamePlay, 2: EndGame, 3: Victory, 4: Pause
        int endMenuSelection = 0; //0:Restart, 1:End Game

        int pauseDuration = 50;
        double speed = 20.0;

        double playerX = CANVAS_WIDTH / 2.0;
        double playerY = 100.0;

        // Player bullet variable
        int MAX_BULLETS = 100;
        double[] bulletX = new double[MAX_BULLETS];
        double[] bulletY = new double[MAX_BULLETS];
        boolean[] bulletActive = new boolean[MAX_BULLETS]; // Starts as false, becomes true when fired

        // Shooting cooldown (prevents laser-like continuous shooting when space is held)
        int shootCooldown = 0;

        int score = 0;
        int lives = 3;

        // --------- Enemy Fleet Setup ----------
        // 8 enemies are stored in parallel arrays instead of individual objects
        int MAX_ENEMIES = 8;
        double[] enemyX = new double[MAX_ENEMIES];
        double[] enemyY = new double[MAX_ENEMIES];
        boolean[] enemyActive = new boolean[MAX_ENEMIES];

        // Common speed variable for the entire enemy fleet
        double fleetSpeedX = 2.0;


        // Arrange enemies at the top of the screen before the game starts
        int index = 0; // To keep track of the current enemy index
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 4; col++) {
                enemyActive[index] = true;

                // Arrange X coordinates side by side
                enemyX[index] = 65 + (col * 90);

                // Arrange Y coordinates in 2 rows at the top
                enemyY[index] = CANVAS_HEIGHT - 60 - (row * 75);

                index++;
            }
        }

        // Enemy bullet variables
        int MAX_ENEMY_BULLETS = 50;
        double[] enemyBulletX = new double[MAX_ENEMY_BULLETS];
        double[] enemyBulletY = new double[MAX_ENEMY_BULLETS];
        boolean[] enemyBulletActive = new boolean[MAX_ENEMY_BULLETS];

        // Explosion variables
        int MAX_EXPLOSIONS = 10;
        double[] explosionX = new double[MAX_EXPLOSIONS];
        double[] explosionY = new double[MAX_EXPLOSIONS];
        boolean[] explosionActive = new boolean[MAX_EXPLOSIONS];
        int[] explosionTimer = new int[MAX_EXPLOSIONS]; // Keeps track of how many frames the explosion stays on screen

        // Heart drop variables
        int MAX_DROPS = 7; // Maximum of 7 hearts can drop on the screen simultaneously
        double[] dropX = new double[MAX_DROPS];
        double[] dropY = new double[MAX_DROPS];
        boolean[] dropActive = new boolean[MAX_DROPS];

        while (true) {

            StdDraw.clear();

            if (gameState == 0) {
                // Background
                StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 2.0, "assets/background.png", 400, 600);

                // Decrease cooldown in every frame
                if (shootCooldown > 0) {
                    shootCooldown--;
                }

                // Shooting
                if (StdDraw.isKeyPressed(KeyEvent.VK_SPACE) && shootCooldown == 0) {
                    // Find the first available bullet slot and fire
                    for (int i = 0; i < MAX_BULLETS; i++) {
                        if (!bulletActive[i]) {
                            bulletActive[i] = true; // Activate the bullet
                            bulletX[i] = playerX; // Bullet spawns from the center of the ship
                            bulletY[i] = playerY + 20; // Bullet spawns from the nose of the ship

                            shootCooldown = 10; // Cooldown for the next bullet
                            break; // Fire only one bullet and exit the loop

                        }
                    }
                }

                // Move and draw player bullets
                for (int i = 0; i < MAX_BULLETS; i++) {
                    if (bulletActive[i]) {
                        // Bullet moves up (should be faster than the ship)
                        bulletY[i] += speed * 2;

                        // Deactivate bullet if it leaves the canvas to save memory
                        if (bulletY[i] > CANVAS_HEIGHT) {
                            bulletActive[i] = false;
                        } else {
                            // Draw the bullet
                            StdDraw.picture(bulletX[i], bulletY[i], "assets/bullet.png", 10, 30);
                        }
                    }
                }

                StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.75, "assets/title.png", 300, 75);

                StdDraw.setPenColor(StdDraw.WHITE);


                StdDraw.setPenColor(new Color(255, 255, 255, 220));
                StdDraw.setFont(new Font("SansSerif", Font.BOLD, 22));
                StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.50, "> Start Game <");

                StdDraw.setFont(new Font("SansSerif", Font.BOLD, 14));
                int currentFPS = 1000 / pauseDuration;
                StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.45, "FPS: ~" + currentFPS + " | Speed: " + speed);
                StdDraw.setPenColor(StdDraw.WHITE);

                // Control info at the bottom
                StdDraw.setPenColor(new Color(255, 255, 255, 150));
                StdDraw.setFont(new Font("SansSerif", Font.PLAIN, 10));
                StdDraw.text(CANVAS_WIDTH / 2.0, 55, "Move: [←][↑][→][↓]");
                StdDraw.text(CANVAS_WIDTH / 2.0, 40, "Shoot:[Space]");
                StdDraw.text(CANVAS_WIDTH / 2.0, 25, "Press [ENTER] to start");
                StdDraw.text(CANVAS_WIDTH / 2.0, 10, "FPS: A/D  Speed: Q/E");

                StdDraw.setPenColor(StdDraw.WHITE);

                // Draw spaceship
                StdDraw.picture(playerX, playerY, "assets/interceptor.png", 50, 55);

                //---------------KEYBOARD CONTROLS-----------------

                // Player movement
                if (StdDraw.isKeyPressed((KeyEvent.VK_UP))) playerY += speed;
                if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN)) playerY -= speed;
                if (StdDraw.isKeyPressed(KeyEvent.VK_LEFT)) playerX -= speed;
                if (StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)) playerX += speed;

                // Keep spaceship center coordinates within the canvas boundaries
                if (playerX < 25) playerX = 25;
                if (playerX > CANVAS_WIDTH - 25) playerX = CANVAS_WIDTH - 25;
                if (playerY < 25) playerY = 25;
                if (playerY > CANVAS_HEIGHT - 25) playerY = CANVAS_HEIGHT - 25;

                // Speed calibration
                if (StdDraw.isKeyPressed(KeyEvent.VK_Q)) speed += 0.5;
                if (StdDraw.isKeyPressed(KeyEvent.VK_E)) {
                    speed -= 0.5;
                    if (speed < 0) speed = 0;
                }

                // Press D to increase pause duration (lower FPS), A to decrease pause duration (higher FPS)
                if (StdDraw.isKeyPressed(KeyEvent.VK_D)) pauseDuration += 1;
                if (StdDraw.isKeyPressed(KeyEvent.VK_A)) {
                    pauseDuration -= 1;
                    if (pauseDuration < 1) pauseDuration = 1;
                }

                // Start game
                if (StdDraw.isKeyPressed(KeyEvent.VK_ENTER)) {
                    gameState = 1;
                }


            } else if (gameState == 1) {
                // Background
                StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 2.0, "assets/background.png", CANVAS_WIDTH, CANVAS_HEIGHT);

                // Draw score and lives
                StdDraw.setPenColor(StdDraw.WHITE);
                StdDraw.setFont(new Font("SansSerif", Font.BOLD, 16));

                // Write to top left corner
                StdDraw.textLeft(10, CANVAS_HEIGHT - 20, "Score: " + score);

                // Draw to top right corner
                for (int i = 0; i < lives; i++) {
                    // Place each heart 25 pixels apart to the left
                    double heartX = CANVAS_WIDTH - 20 - (i * 25);
                    double heartY = CANVAS_HEIGHT - 20;
                    StdDraw.picture(heartX, heartY, "assets/heart.png", 20, 20);
                }

                // Draw spaceship
                StdDraw.picture(playerX, playerY, "assets/interceptor.png", 50, 55);

                // Bullet cooldown reduction
                if (shootCooldown > 0) {
                    shootCooldown--;
                }

                // Shooting mechanism
                if (StdDraw.isKeyPressed(KeyEvent.VK_SPACE) && shootCooldown == 0) {
                    // Find the first available bullet slot and fire
                    for (int i = 0; i < MAX_BULLETS; i++) {
                        if (!bulletActive[i]) {
                            bulletActive[i] = true; // Activate the bullet
                            bulletX[i] = playerX; // Bullet spawns from the center of the ship
                            bulletY[i] = playerY + 20; // Bullet spawns from the nose of the ship

                            shootCooldown = 8; // Cooldown for the next bullet
                            break; // Fire only one bullet and exit the loop

                        }
                    }
                }

                // Move and draw player bullets
                for (int i = 0; i < MAX_BULLETS; i++) {
                    if (bulletActive[i]) {
                        // Bullet moves up (should be faster than the ship)
                        bulletY[i] += speed * 2;

                        // Deactivate bullet if it leaves the canvas to save memory
                        if (bulletY[i] > CANVAS_HEIGHT) {
                            bulletActive[i] = false;
                        } else {
                            // Draw the bullet
                            StdDraw.picture(bulletX[i], bulletY[i], "assets/bullet.png", 10, 30);
                        }
                    }
                }

                // Player movement and boundary checks
                if (StdDraw.isKeyPressed(KeyEvent.VK_UP)) playerY += speed;
                if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN)) playerY -= speed;
                if (StdDraw.isKeyPressed(KeyEvent.VK_LEFT)) playerX -= speed;
                if (StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)) playerX += speed;

                // Pause with P
                if (StdDraw.isKeyPressed(KeyEvent.VK_P)) {
                    gameState = 4;
                    StdDraw.pause(200); // Prevents continuous key press registration
                }

                // Keep spaceship center coordinates within the canvas boundaries
                if (playerX < 25) playerX = 25;
                if (playerX > CANVAS_WIDTH - 25) playerX = CANVAS_WIDTH - 25;
                if (playerY < 25) playerY = 25;
                if (playerY > CANVAS_HEIGHT - 25) playerY = CANVAS_HEIGHT - 25;

                // Enemy drawing and movement
                // A) Move all active ships in the same direction and at the same speed
                for (int i = 0; i < MAX_ENEMIES; i++) {
                    if (enemyActive[i]) {
                        enemyX[i] += fleetSpeedX;
                    }
                }

                // B) Did any active ship in the fleet hit the wall?
                boolean hitWall = false;
                for (int i = 0; i < MAX_ENEMIES; i++) {
                    if (enemyActive[i]) {
                        // Margin is 30 pixels since ship size is 60x60
                        if (enemyX[i] > CANVAS_WIDTH - 30 || enemyX[i] < 30) {
                            hitWall = true;
                            break; // One collision is enough to turn the whole fleet
                        }
                    }
                }

                // C) If a wall is hit, step back and reverse direction
                if (hitWall) {
                    fleetSpeedX *= -1;

                    // Shift the fleet one step inward in the new direction to prevent wall jittering
                    for (int i = 0; i < MAX_ENEMIES; i++) {
                        if (enemyActive[i]) {
                            enemyX[i] += fleetSpeedX;
                        }
                    }
                }

                // D) Enemy drawing
                for (int i = 0; i < MAX_ENEMIES; i++) {
                    if (enemyActive[i]) {
                        StdDraw.picture(enemyX[i], enemyY[i], "assets/enemyFighter.png", 60, 60);
                    }
                }

                // Collision detection (Player bullets vs. Enemies)
                for (int i = 0; i < MAX_BULLETS; i++) {
                    if (bulletActive[i]) { // If the bullet is on the screen
                        for (int j = 0; j < MAX_ENEMIES; j++) {
                            if (enemyActive[j]) { // If the enemy is still alive

                                // Bullet size is 10x30, distance from center is 5 for X, 15 for Y
                                // Enemy size is 60x60, distance from center is 30 for X, 30 for Y

                                // Has the bullet's right edge passed the enemy's left edge, and is its left edge inside the enemy's right edge?
                                 boolean xIntersects = (bulletX[i] + 5 >= enemyX[j] - 30) && (bulletX[i] - 5 <= enemyX[j] + 30);

                                // Has the bullet's top edge passed the enemy's bottom edge, and is its bottom edge inside the enemy's top edge?
                                boolean yIntersects = (bulletY[i] + 15 >= enemyY[j] - 30) && (bulletY[i] - 15 <= enemyY[j] + 30);

                                // If they overlap both horizontally and vertically, it's a hit
                                if (xIntersects && yIntersects) {
                                    bulletActive[i] = false; // Bullet disappears
                                    enemyActive[j] = false; // Enemy disappears
                                    score += 30;

                                    // Start explosion effect
                                    for (int k = 0; k < MAX_EXPLOSIONS; k++) {
                                        if (!explosionActive[k]) {
                                            explosionActive[k] = true;
                                            explosionX[k] = enemyX[j];
                                            explosionY[k] = enemyY[j];
                                            explosionTimer[k] = 10;
                                            break;
                                        }
                                    }

                                    // 40% chance to drop a heart
                                    if (Math.random() < 0.40) {
                                        for (int k = 0; k < MAX_DROPS; k++) {
                                            if (!dropActive[k]) {
                                                dropActive[k] = true;
                                                dropX[k] = enemyX[j];
                                                dropY[k] = enemyY[j];
                                                break;
                                            }
                                        }
                                    }

                                    break; // Since this bullet exploded, no need to check other enemies, break the inner loop
                                }
                            }
                        }

                    }
                }

                // Enemy shooting mechanics
                for (int i = 0; i < MAX_ENEMIES; i++) {
                    if (enemyActive[i]) {
                        // 5% chance to shoot in every frame
                        if (Math.random() < 0.05) {
                            for (int j = 0; j < MAX_ENEMY_BULLETS; j++) {
                                if (!enemyBulletActive[j]) {
                                    enemyBulletActive[j] = true;
                                    enemyBulletX[j] = enemyX[i];
                                    enemyBulletY[j] = enemyY[i] - 30; // Bullet spawns from the bottom of the enemy
                                    break; // Fire only one bullet and break
                                }
                            }
                        }
                    }
                }
                // Enemy bullet movement and hitting the player
                for (int i = 0; i < MAX_ENEMY_BULLETS; i++) {
                    if (enemyBulletActive[i]) {
                        enemyBulletY[i] -= speed; // Bullets move down

                        // Deactivate if bullet leaves the screen
                        if (enemyBulletY[i] < 0) {
                            enemyBulletActive[i] = false;
                        }
                        else{
                            StdDraw.picture(enemyBulletX[i], enemyBulletY[i], "assets/enemyBullet.png",10,30);

                            // Collision detection (Enemy bullet vs. Player ship)
                            // Bullet is 10x30 (half-dimensions 5, 15). Ship is 50x55 (half-dimensions 25, 27.5)
                            boolean xIntersects = (enemyBulletX[i] + 5 >= playerX - 25) && (enemyBulletX[i] -5 <= playerX + 25);
                            boolean yIntersects = (enemyBulletY[i] + 15 >= playerY - 27.5) && (enemyBulletY[i] - 15 <= playerY + 27.5);

                            if (xIntersects && yIntersects) {
                                enemyBulletActive[i] = false;
                                lives--;
                            }
                        }
                    }
                }

                // Enemy crashing into the player ship
                for (int i = 0; i < MAX_ENEMIES; i++) {
                    if (enemyActive[i]) {
                        boolean xIntersects = (enemyX[i] + 30 >= playerX - 25) && (enemyX[i] - 30 <= playerX + 25);
                        boolean yIntersects = (enemyY[i] + 30 >= playerY - 27.5) && (enemyY[i] - 30 <= playerY + 27.5);

                        if (xIntersects && yIntersects) {
                            enemyActive[i] = false;
                            lives--;

                            // Explosion effect
                            for (int k = 0; k < MAX_EXPLOSIONS; k++) {
                                if (!explosionActive[k]) {
                                    explosionActive[k] = true;
                                    explosionX[k] = enemyX[i];
                                    explosionY[k] = enemyY[i];
                                    explosionTimer[k] = 10;
                                    break;
                                }

                            }
                        }
                    }
                }

                // Draw explosions
                for (int i = 0; i < MAX_EXPLOSIONS; i++) {
                    if (explosionActive[i]) {
                        if (explosionTimer[i] > 5) {
                            StdDraw.picture(explosionX[i], explosionY[i],"assets/explosionSmall.png",40,40);
                        }
                        else {
                            StdDraw.picture(explosionX[i], explosionY[i], "assets/explosionBig.png",60,60);
                        }
                        explosionTimer[i]--;
                        if (explosionTimer[i] <= 0) {
                            explosionActive[i] = false;
                        }
                    }

                }

                // Dropped hearts movement and capture check
                for (int i = 0; i < MAX_DROPS; i++) {
                    if (dropActive[i]) {
                        dropY[i] -= 3.0;

                        if (dropY[i] < 0) {
                            dropActive[i] = false;
                        }
                        else {
                            StdDraw.picture(dropX[i], dropY[i], "assets/heart.png",20,20);

                            boolean xCapture = (dropX[i] + 10 >= playerX - 25) && (dropX[i] - 10 <= playerX + 25);
                            boolean yCapture = (dropY[i] + 10 >= playerY - 27.5) && (dropY[i] - 10 <= playerY + 27.5);

                            if (xCapture && yCapture) {
                                dropActive[i] = false;
                                lives++;
                            }

                        }
                    }
                }

                // Game Over Checks
                if (lives <=0) {
                    gameState = 2; // Game over screen
                }

                // Victory condition
                boolean allEnemiesDead = true;
                for (int i = 0; i < MAX_ENEMIES; i++) {
                    if (enemyActive[i]) {
                        allEnemiesDead = false;
                        break;
                    }
                }

                if (allEnemiesDead) {
                    gameState = 3; // Victory screen
                }

            }

            else if (gameState == 2 || gameState == 3) {
                // Game over and victory screens
                StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 2.0, "assets/background.png", CANVAS_WIDTH, CANVAS_HEIGHT);

                if (gameState == 2) {
                    StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.7, "assets/gameOver.png",280,80);
                }
                else{
                    StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.7, "assets/victory.png",280,80);
                }

                // Draw total score
                StdDraw.setPenColor(StdDraw.WHITE);
                StdDraw.setFont(new Font("SansSerif", Font.BOLD, 24));
                StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.55, "Score: " + score);

                // Menu navigation with arrow keys
                if (StdDraw.isKeyPressed(KeyEvent.VK_UP)) {
                    endMenuSelection = 0;
                    StdDraw.pause(150);
                }
                if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN)) {
                    endMenuSelection = 1;
                    StdDraw.pause(150);
                }

                if (endMenuSelection == 0) {
                    StdDraw.setFont(new Font("SansSerif", Font.BOLD, 22));
                    StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.45, "> Restart <");
                    StdDraw.setFont(new Font("SansSerif", Font.PLAIN, 20));
                    StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.38, "End Game");
                }
                else {
                    StdDraw.setFont(new Font("SansSerif", Font.PLAIN, 20));
                    StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.45, "Restart");
                    StdDraw.setFont(new Font("SansSerif", Font.BOLD, 22));
                    StdDraw.text(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT * 0.38, "> End Game <");
                }

                // Confirm with enter
                if (StdDraw.isKeyPressed(KeyEvent.VK_ENTER)) {
                    if (endMenuSelection == 0) {
                        // Reset the game while keeping fps and speed settings
                        lives = 3;
                        score = 0;
                        playerX = CANVAS_WIDTH / 2.0;
                        playerY = 100.0;

                        index = 0;
                        for (int row = 0; row < 2; row++) {
                            for (int col = 0; col < 4; col++) {
                                enemyActive[index] = true;
                                enemyX[index] = 65 + (col * 90);
                                enemyY[index] = CANVAS_HEIGHT - 60 - (row * 75);
                                index++;
                            }
                        }

                        // Clear remaining bullets and effects on screen
                        for (int i = 0; i < MAX_BULLETS; i++) bulletActive[i] = false;
                        for (int i = 0; i < MAX_ENEMY_BULLETS; i++) enemyBulletActive[i] = false;
                        for (int i = 0; i < MAX_EXPLOSIONS; i++) explosionActive[i] = false;
                        for (int i = 0; i < MAX_DROPS; i++) dropActive[i] = false;

                        gameState = 1; // Start the game directly without going to main menu
                        StdDraw.pause(200);
                    }
                    else {
                        // End game: completely close the game window
                        System.exit(0);
                    }
                }

            }

            else if(gameState == 4) {
                // Pause screen

                StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 2.0, "assets/background.png", CANVAS_WIDTH,CANVAS_HEIGHT);

                // Draw the current state of the game
                StdDraw.setPenColor(StdDraw.WHITE);
                StdDraw.setFont(new Font("SansSerif", Font.BOLD, 16));
                StdDraw.textLeft(10, CANVAS_HEIGHT - 20, "Score: " + score);
                for (int i = 0; i < lives; i++) {
                    StdDraw.picture(CANVAS_WIDTH - 20 - (i * 25), CANVAS_HEIGHT - 20, "assets/heart.png",20,20);
                }
                StdDraw.picture(playerX, playerY, "assets/interceptor.png",50,50);

                for(int i = 0; i < MAX_BULLETS; i++) {
                    if (bulletActive[i]) StdDraw.picture(bulletX[i], bulletY[i], "assets/bullet.png",10,30);
                }

                for (int i = 0; i < MAX_ENEMIES; i++) {
                    if (enemyActive[i]) StdDraw.picture(enemyX[i], enemyY[i], "assets/enemyFighter.png",60,60);
                }

                // Enemy Bullets
                for (int i = 0; i < MAX_ENEMY_BULLETS; i++) {
                    if (enemyBulletActive[i]) StdDraw.picture(enemyBulletX[i], enemyBulletY[i], "assets/enemyBullet.png", 10, 30);
                }

                // Dropped Hearts
                for (int i = 0; i < MAX_DROPS; i++) {
                    if (dropActive[i]) StdDraw.picture(dropX[i], dropY[i], "assets/heart.png", 20, 20);
                }

                // Explosions
                for (int i = 0; i < MAX_EXPLOSIONS; i++) {
                    if (explosionActive[i]) {
                        if (explosionTimer[i] > 5) {
                            StdDraw.picture(explosionX[i], explosionY[i], "assets/explosionSmall.png", 40, 40);
                        } else {
                            StdDraw.picture(explosionX[i], explosionY[i], "assets/explosionBig.png", 60, 60);
                        }
                    }
                }

                StdDraw.picture(CANVAS_WIDTH / 2.0, CANVAS_HEIGHT / 2.0, "assets/paused.png",280,80);

                // Return to game if P key is pressed again
                if (StdDraw.isKeyPressed(KeyEvent.VK_P)) {
                    gameState = 1;
                    StdDraw.pause(200);
                }
            }

            StdDraw.show();
            StdDraw.pause(pauseDuration);

        }
    }
}








        




