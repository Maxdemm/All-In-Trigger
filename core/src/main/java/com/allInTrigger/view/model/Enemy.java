package com.allInTrigger.view.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;

public class Enemy {
    public float x, y;
    public float width = 32f;
    public float height = 32f;
    public float speed;
    public float hp = 20f;
    public String type;
    private final Rectangle bounds;
    public float fireTimer = 0f;
    public float fireCooldown = 1.5f;

    public Enemy(float x, float y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.speed = type.equals("melee") ? 110f : 80f;
        this.bounds = new Rectangle(x, y, width, height);
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void update(float delta, float playerX, float playerY) {
        Vector2 direction = new Vector2(playerX - this.x, playerY - this.y);
        float distance = direction.len();

        // Enemies will follow player only when relatively close
        if (distance < 450f && distance > 5f) {
            direction.nor();
            this.x += direction.x * speed * delta;
            this.y += direction.y * speed * delta;
            bounds.setPosition(this.x, this.y);
        }
    }

    public void updateInRoom(float delta, float playerX, float playerY, Rectangle roomBounds, List<Enemy> currentRoomEnemies) {
        Vector2 direction = new Vector2(playerX - this.x, playerY - this.y);
        float distance = direction.len();

        // Only chase if player is in room and reasonably close
        if (distance < 450f && distance > 5f) {
            direction.nor();

            float targetVX = 0f;
            float targetVY = 0f;

            if (type.equals("melee")) {
                targetVX = direction.x * speed;
                targetVY = direction.y * speed;
            } else {
                fireTimer += delta;
                float idealDistance = 200f;
                if (distance > idealDistance + 30f) {
                    targetVX = direction.x * speed;
                    targetVY = direction.y * speed;
                } else if (distance < idealDistance - 30f) {
                    targetVX = -direction.x * speed;
                    targetVY = -direction.y * speed;
                } else {
                    targetVX = -direction.y * (speed * 0.5f);
                    targetVY = direction.x * (speed * 0.5f);
                }
            }

            Vector2 separationForce = new Vector2();
            for (Enemy other : currentRoomEnemies) {
                if (other == this) continue;
                float distToOther = Vector2.dst(this.x, this.y, other.x, other.y);
                if (distToOther < 28f) {
                    separationForce.add(this.x - other.x, this.y - other.y).nor().scl(speed * 0.6f);
                }
            }

            float finalVX = targetVX + separationForce.x;
            float finalVY = targetVY + separationForce.y;

            float newX = this.x + finalVX * delta;
            float newY = this.y + finalVY * delta;

            // Keep enemy within room bounds
            if (roomBounds.contains(newX + width / 2f, newY + height / 2f)) {
                this.x = newX;
                this.y = newY;
                bounds.setPosition(this.x, this.y);
            }
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        // shadow
        shapeRenderer.setColor(0, 0, 0, 0.25f);
        shapeRenderer.ellipse(x + width/2f, y - 6, width * 0.9f, 10);
        // body base
        if (type.equals("melee")) {
            // beefy rounded melee enemy
            shapeRenderer.setColor(0.8f, 0.15f, 0.15f, 1f);
            shapeRenderer.ellipse(x + width/2f, y + height/2f, width * 0.9f, height * 0.9f);
            // armor plate
            shapeRenderer.setColor(0.5f, 0.1f, 0.1f, 1f);
            shapeRenderer.rect(x + width*0.15f, y + height*0.55f, width*0.7f, height*0.25f);
            // eyes
            float eyeY = y + height*0.62f;
            float eyeCX = x + width*0.5f;
            float eyeOffset = width * 0.12f;
            shapeRenderer.setColor(1f, 1f, 0.2f, 1f);
            shapeRenderer.circle(eyeCX - eyeOffset, eyeY, 3.5f);
            shapeRenderer.circle(eyeCX + eyeOffset, eyeY, 3.5f);
        } else {
            // ranged — sleeker
            shapeRenderer.setColor(1f, 0.55f, 0f, 1f);
            shapeRenderer.ellipse(x + width/2f, y + height/2f, width * 0.8f, height * 0.6f);
            // headlight
            shapeRenderer.setColor(1f, 1f, 1f, 1f);
            shapeRenderer.circle(x + width*0.5f, y + height*0.62f, 2.5f);
            // backpack or weapon mount
            shapeRenderer.setColor(0.85f, 0.45f, 0f, 1f);
            shapeRenderer.rect(x + width*0.65f, y + height*0.35f, width*0.2f, height*0.35f);
        }
    }
}
