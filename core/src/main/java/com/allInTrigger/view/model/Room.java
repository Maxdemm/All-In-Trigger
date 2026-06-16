package com.allInTrigger.view.model;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class Room {
    public int id;
    public Rectangle bounds;
    public List<Enemy> enemies;
    public boolean isCleared = false;
    public boolean isEntered = false;
    public int difficulty = 1;
    public Rectangle portalBounds;
    public boolean isExitPortal = false;

    public int gridX;
    public int gridY;
    public boolean isLarge = false;
    public boolean isEmptyZenRoom = false;
    public List<Vector2> trees;

    public int maxWaves = 1;
    public int currentWave = 1;
    public int baseEnemiesPerWave = 2;

    public boolean isWaitingForWave = false;
    public float waveDelayTimer = 0f;
    public float waveAnnouncementTimer = 0f;

    public Room(int id, float x, float y, float width, float height, int difficulty) {
        this.id = id;
        this.bounds = new Rectangle(x, y, width, height);
        this.difficulty = difficulty;
        this.enemies = new ArrayList<>();
        this.trees = new ArrayList<>();

        float centerX = x + width / 2 - 20;
        float centerY = y + height / 2 - 40;
        this.portalBounds = new Rectangle(centerX, centerY, 40, 80);
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public void removeEnemy(Enemy enemy) {
        enemies.remove(enemy);
    }

    public boolean allEnemiesDefeated() {
        return enemies.isEmpty();
    }

    public void enter() {
        isEntered = true;
    }

    public void clear() {
        isCleared = true;
        isEntered = false;
    }

    public boolean playerIsInRoom(float playerX, float playerY, float playerWidth, float playerHeight) {
        Rectangle playerBounds = new Rectangle(playerX, playerY, playerWidth, playerHeight);
        return bounds.overlaps(playerBounds);
    }
}
