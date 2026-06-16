package com.allInTrigger.view.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class PlayerView {
    private ShapeRenderer shapeRenderer;

    public PlayerView() {
        shapeRenderer = new ShapeRenderer();
    }

    public void render(SpriteBatch batch, float targetX, float targetY, float weaponAngle, float targetEnemyX, float targetEnemyY, float moveX, float moveY) {
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0, 0, 0, 0.3f);
        shapeRenderer.ellipse(targetX + 2, targetY - 4, 28, 10);

        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.rect(targetX, targetY, 32, 36);

        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(targetX, targetY + 16, 32, 14);

        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(targetX + 6, targetY + 22, 6, 4);
        shapeRenderer.rect(targetX + 20, targetY + 22, 6, 4);

        shapeRenderer.setColor(Color.GRAY);
        float centerX = targetX + 16;
        float centerY = targetY + 16;

        float finalAngle = 0f;

        if (targetEnemyX != 0 && targetEnemyY != 0) {
            float dx = targetEnemyX - centerX;
            float dy = targetEnemyY - centerY;
            finalAngle = (float) Math.toDegrees(Math.atan2(dy, dx));
        } else if (moveX != 0 || moveY != 0) {
            finalAngle = (float) Math.toDegrees(Math.atan2(moveY, moveX));
        } else {
            finalAngle = weaponAngle;
        }

        shapeRenderer.rect(centerX, centerY - 3, 0, 3, 22, 8, 1f, 1f, finalAngle);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void render(SpriteBatch batch, float targetX, float targetY, float weaponAngle) {
        render(batch, targetX, targetY, weaponAngle, 0, 0, 0, 0);
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
