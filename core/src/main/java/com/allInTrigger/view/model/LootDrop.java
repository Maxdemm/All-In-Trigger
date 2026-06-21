package com.allInTrigger.view.model;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

public class LootDrop {
    public float x, y;
    public String type;
    public boolean collected = false;
    private float radius;

    private final Rectangle bounds;

    public LootDrop(float x, float y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;

        if (type.equals("coin_small")) radius = 4f;
        else if (type.equals("coin_medium")) radius = 6f;
        else if (type.equals("coin_large")) radius = 9f;
        else radius = 6f;

        this.bounds = new Rectangle(x - radius, y - radius, radius * 2, radius * 2);
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void render(ShapeRenderer shapeRenderer) {
        if (collected) return;

        shapeRenderer.setColor(0, 0, 0, 0.3f);
        shapeRenderer.ellipse(x - radius, y - radius * 1.2f, radius * 2, radius);

        if (type.equals("coin_small")) {
            shapeRenderer.setColor(0.9f, 0.6f, 0f, 1f);
            shapeRenderer.circle(x, y, radius);
            shapeRenderer.setColor(1f, 0.8f, 0.2f, 1f);
            shapeRenderer.circle(x, y, radius * 0.4f);
        } else if (type.equals("coin_medium")) {
            shapeRenderer.setColor(1f, 0.84f, 0f, 1f);
            shapeRenderer.circle(x, y, radius);
            shapeRenderer.setColor(1f, 1f, 0.5f, 1f);
            shapeRenderer.circle(x, y, radius * 0.5f);
        } else if (type.equals("coin_large")) {
            shapeRenderer.setColor(1f, 0.9f, 0.2f, 1f);
            shapeRenderer.circle(x, y, radius);
            shapeRenderer.setColor(1f, 0.6f, 0f, 1f);
            shapeRenderer.circle(x, y, radius * 0.7f);
            shapeRenderer.setColor(1f, 1f, 0.5f, 1f);
            shapeRenderer.circle(x, y, radius * 0.4f);
        }
    }
}
