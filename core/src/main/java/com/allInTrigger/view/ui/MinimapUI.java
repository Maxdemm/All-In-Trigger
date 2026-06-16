package com.allInTrigger.view.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.allInTrigger.view.model.Coin;
import com.allInTrigger.view.model.Enemy;
import com.allInTrigger.view.model.Room;
import java.util.List;

public class MinimapUI {
    private ShapeRenderer shapeRenderer;
    private final Color colorRoom = new Color(0.35f, 0.35f, 0.4f, 1f);
    private final Color colorLab = new Color(0.2f, 0.6f, 0.9f, 1f);
    private final Color colorTreasury = new Color(0.9f, 0.75f, 0.1f, 1f);
    private final Color colorForge = new Color(0.85f, 0.3f, 0.15f, 1f);

    public MinimapUI() {
        shapeRenderer = new ShapeRenderer();
    }

    public void render(SpriteBatch batch, float playerX, float playerY, List<Coin> coins, List<Enemy> enemies, List<Room> rooms) {
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float mapX = 1080;
        float mapY = 545;
        float mapW = 170;
        float mapH = 150;

        shapeRenderer.setColor(0, 0, 0, 0.75f);
        shapeRenderer.rect(mapX, mapY, mapW, mapH);

        float scale = 0.040f;
        float centerX = mapX + mapW / 2f;
        float centerY = mapY + mapH / 2f;

        for (Room room : rooms) {
            if (room.id == -1) {
                shapeRenderer.setColor(colorLab);
            } else if (room.isExitPortal) {
                shapeRenderer.setColor(colorForge);
            } else if (room.id == 99) {
                shapeRenderer.setColor(colorTreasury);
            } else {
                shapeRenderer.setColor(colorRoom);
            }

            float rx = centerX + (room.bounds.x - playerX) * scale;
            float ry = centerY + (room.bounds.y - playerY) * scale;
            float rw = room.bounds.width * scale;
            float rh = room.bounds.height * scale;

            float x1 = Math.max(rx, mapX);
            float y1 = Math.max(ry, mapY);
            float x2 = Math.min(rx + rw, mapX + mapW);
            float y2 = Math.min(ry + rh, mapY + mapH);

            if (x1 < x2 && y1 < y2) {
                shapeRenderer.rect(x1, y1, x2 - x1, y2 - y1);
            }
        }

        shapeRenderer.setColor(Color.YELLOW);
        for (Coin coin : coins) {
            if (!coin.isCollected) {
                float cx = centerX + (coin.x - playerX) * scale;
                float cy = centerY + (coin.y - playerY) * scale;
                if (cx >= mapX && cx <= mapX + mapW && cy >= mapY && cy <= mapY + mapH) {
                    shapeRenderer.circle(cx, cy, 2f);
                }
            }
        }

        shapeRenderer.setColor(Color.RED);
        for (Enemy enemy : enemies) {
            float ex = centerX + (enemy.x - playerX) * scale;
            float ey = centerY + (enemy.y - playerY) * scale;
            if (ex >= mapX && ex <= mapX + mapW && ey >= mapY && ey <= mapY + mapH) {
                shapeRenderer.circle(ex, ey, 2.5f);
            }
        }

        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.circle(centerX, centerY, 3.5f);

        shapeRenderer.setColor(0.25f, 0.25f, 0.3f, 1f);
        shapeRenderer.rect(mapX, mapY, mapW, 2);
        shapeRenderer.rect(mapX, mapY + mapH - 2, mapW, 2);
        shapeRenderer.rect(mapX, mapY, 2, mapH);
        shapeRenderer.rect(mapX + mapW - 2, mapY, 2, mapH);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
