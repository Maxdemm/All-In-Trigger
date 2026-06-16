package com.allInTrigger.view.room;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class DoorView {
    private Vector2 position;
    private float width;
    private float height;
    private ShapeRenderer shapeRenderer;
    private boolean isOpen = false;

    public DoorView(float x, float y, float width, float height) {
        this.position = new Vector2(x, y);
        this.width = width;
        this.height = height;
        this.shapeRenderer = new ShapeRenderer();
    }

    public void render(SpriteBatch batch, float time) {
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        if (isOpen) {
            // Відкриті двері — просто темна тінь/поріг на підлозі
            shapeRenderer.setColor(0.08f, 0.08f, 0.1f, 0.6f);
            shapeRenderer.rect(position.x, position.y, width, height);
        } else {
            // Зачинені двері — лазерний бар'єр
            // Основа бар'єру (темно-червона)
            shapeRenderer.setColor(0.2f, 0.05f, 0.05f, 0.9f);
            shapeRenderer.rect(position.x, position.y, width, height);

            // Пульсація
            float pulse = (float) Math.abs(Math.sin(time * 8f));

            // Зовнішнє червоне світіння
            shapeRenderer.setColor(1f, 0f, 0f, 0.3f + 0.3f * pulse);
            shapeRenderer.rect(position.x - 2, position.y - 2, width + 4, height + 4);

            // Яскраве ядро лазера
            shapeRenderer.setColor(1f, 0.3f, 0.3f, 0.9f);
            if (width > height) {
                // Горизонтальний прохід (верх/низ)
                shapeRenderer.rect(position.x, position.y + height / 2f - 2, width, 4);
                shapeRenderer.setColor(1f, 0.8f, 0.8f, 1f);
                shapeRenderer.rect(position.x, position.y + height / 2f - 1, width, 2);
            } else {
                // Вертикальний прохід (ліво/право)
                shapeRenderer.rect(position.x + width / 2f - 2, position.y, 4, height);
                shapeRenderer.setColor(1f, 0.8f, 0.8f, 1f);
                shapeRenderer.rect(position.x + width / 2f - 1, position.y, 2, height);
            }
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void setOpen(boolean open) { this.isOpen = open; }
    public boolean isOpen() { return isOpen; }
    public Rectangle getBounds() { return new Rectangle(position.x, position.y, width, height); }
    public void dispose() { shapeRenderer.dispose(); }
}
